package com.example

import com.example.data.DeviceDatabaseIntegrity
import com.example.data.DeviceRepository
import com.example.domain.SensiCalculatorEngine
import com.example.model.CalcMode
import com.example.model.FormFactor
import com.example.model.HudLayout
import com.example.model.LogBufferStatus
import com.example.model.PlaystylePreset
import com.example.model.ScannedDeviceInfo
import com.example.model.SensitivityValues
import com.example.model.SpecVerification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceDatabaseIntegrityTest {

    private val repo = DeviceRepository()

    private fun samplePhoneScan() = ScannedDeviceInfo(
        manufacturer = "Samsung",
        brand = "samsung",
        model = "SM-S928B",
        deviceCode = "e3q",
        hardware = "qcom",
        board = "pineapple",
        socModel = "Snapdragon 8 Gen 3",
        androidVersion = "15",
        sdkInt = 35,
        currentSmallestWidthDp = 411,
        screenWidthPx = 1440,
        screenHeightPx = 3120,
        density = 3.5f,
        densityDpi = 560,
        xdpi = 505f,
        ydpi = 505f,
        aspectRatioLabel = "19.5:9",
        aspectRatioNumeric = 2.16f,
        isLandscape = false,
        activeRefreshRateHz = 120f,
        supportedRefreshRatesHz = listOf(60f, 120f),
        totalRamBytes = 12L * 1024L * 1024L * 1024L,
        availRamBytes = 6L * 1024L * 1024L * 1024L,
        lowMemory = false,
        logBufferCurrentRaw = null,
        logBufferStatus = LogBufferStatus.RESTRICTED_BY_OEM,
        logBufferSourceNote = "OEM restricted",
        inferredFormFactor = FormFactor.PHONE,
        scannedAtEpochMs = 0L,
    )

    @Test
    fun databaseHasZeroIntegrityViolations() {
        val issues = DeviceDatabaseIntegrity.validate(repo.allDevices)
        assertTrue(
            "Found ${issues.size} database integrity issues:\n${issues.joinToString("\n")}",
            issues.isEmpty(),
        )
    }

    @Test
    fun databasePreservesKeyAnchorsAndAllBrandGroups() {
        val tabA9Plus = repo.allDevices.find { it.id == "sam_tab_a9p_5g" }
        assertNotNull("Samsung Galaxy Tab A9+ 5G must exist", tabA9Plus)
        assertEquals(742, tabA9Plus?.referenceDpiDp)
        assertEquals(SpecVerification.VERIFIED, tabA9Plus?.dpiVerification)
        assertEquals("Samsung Galaxy Tab A9+ 5G", tabA9Plus?.displayName)

        val spark30 = repo.allDevices.find { it.brand == "Tecno" && it.model == "Spark 30" }
        assertNotNull("Tecno Spark 30 must exist standalone", spark30)

        val honorX5b = repo.allDevices.find { it.brand == "Honor" && it.model == "X5b" }
        assertNotNull("Honor X5b must exist standalone with no duplicate brand prefix", honorX5b)
        assertEquals("Honor X5b", honorX5b?.displayName)

        val requiredBrands = listOf(
            "Samsung", "Xiaomi", "Poco", "Realme", "OnePlus", "Asus",
            "Red Magic", "Nubia", "ZTE", "Motorola", "Black Shark", "Lenovo",
            "iQOO", "Vivo", "Oppo", "Infinix", "Tecno", "iTel", "Apple",
            "Google", "Sony", "Huawei", "Honor", "Nothing",
            "Meizu", "Lava", "Micromax", "HMD", "Nokia", "Sharp", "TCL",
            "Coolpad", "Gionee", "Smartisan", "BLU", "UMiDIGI", "Elephone",
            "LeEco", "CAT", "Sonim", "Kyocera", "Vestel", "Oukitel",
        )
        val present = repo.allBrands.toSet()
        val missing = requiredBrands.filterNot { it in present }
        assertTrue("Missing brands: $missing", missing.isEmpty())
    }

    @Test
    fun combinedPlaystyleEngineRecalculatesDpiSensiAndBuffer() {
        val scan = samplePhoneScan()
        val baseSensi = SensitivityValues(148, 132, 116, 98, 72, 108)
        val reports = PlaystylePreset.entries.associateWith { style ->
            SensiCalculatorEngine.buildReport(
                mode = CalcMode.COMBINED_TO_BUFFER,
                playstyle = style,
                device = null,
                scan = scan,
                isLiveTargetDevice = true,
                confirmedBaselineDp = null,
                inputTargetDpi = 411,
                inputSensitivities = baseSensi,
            )
        }

        val pvpModerated = SensiCalculatorEngine.buildReport(
            mode = CalcMode.COMBINED_TO_BUFFER,
            playstyle = PlaystylePreset.LOW_RAM_STABLE,
            device = null,
            scan = scan,
            isLiveTargetDevice = true,
            confirmedBaselineDp = null,
            inputTargetDpi = 411,
            inputSensitivities = baseSensi,
            questionnaire = com.example.model.PlayerQuestionnaire(
                dragStyle = com.example.model.DragStyle.ONE_TAP_FLICK_DRAG,
                combatStyle = com.example.model.CombatStyle.PVP,
                dpiPreference = com.example.model.DpiPreference.MODERATED,
            ),
        )
        val rankedStock = SensiCalculatorEngine.buildReport(
            mode = CalcMode.COMBINED_TO_BUFFER,
            playstyle = PlaystylePreset.TABLET_PRECISION,
            device = null,
            scan = scan,
            isLiveTargetDevice = true,
            confirmedBaselineDp = null,
            inputTargetDpi = 411,
            inputSensitivities = baseSensi,
            questionnaire = com.example.model.PlayerQuestionnaire(
                dragStyle = com.example.model.DragStyle.SIT_UP_DRAG,
                combatStyle = com.example.model.CombatStyle.RANKED,
                dpiPreference = com.example.model.DpiPreference.STOCK,
            ),
        )
        val avgOneTapLowRam = SensiCalculatorEngine.buildReport(
            mode = CalcMode.COMBINED_TO_BUFFER,
            playstyle = PlaystylePreset.ONE_TAP_DRAG,
            device = null,
            scan = scan.copy(totalRamBytes = 4L * 1024L * 1024L * 1024L),
            isLiveTargetDevice = true,
            confirmedBaselineDp = null,
            inputTargetDpi = 411,
            inputSensitivities = baseSensi,
            questionnaire = com.example.model.PlayerQuestionnaire(
                dragStyle = com.example.model.DragStyle.ROTATION_DRAG,
                combatStyle = com.example.model.CombatStyle.AVERAGE_ONETAP,
                dpiPreference = com.example.model.DpiPreference.MODERATED,
            ),
        )
        val allowedBuffers = setOf("OFF", "64K", "256K", "1M", "4M", "8M")
        assertTrue("PvP buffer must be in allowed set", pvpModerated.logBufferAdvice.recommendedSize in allowedBuffers)
        assertTrue("Ranked buffer must be in allowed set", rankedStock.logBufferAdvice.recommendedSize in allowedBuffers)
        assertTrue("Avg OneTap buffer must be in allowed set", avgOneTapLowRam.logBufferAdvice.recommendedSize in allowedBuffers)
        assertTrue("Moderated PvP must bypass old 560 dp cap", pvpModerated.recommendedDpiDp > 800)
        assertNotEquals("PvP and Ranked DPI must differ", pvpModerated.recommendedDpiDp, rankedStock.recommendedDpiDp)
        assertNotEquals("PvP and Ranked General sensi must differ", pvpModerated.sensitivities.general, rankedStock.sensitivities.general)
        assertEquals("PvP on 12 GB RAM should pick 8M buffer", "8M", pvpModerated.logBufferAdvice.recommendedSize)
        assertEquals("Avg OneTap on 4 GB RAM should pick 1M buffer", "1M", avgOneTapLowRam.logBufferAdvice.recommendedSize)
    }

    @Test
    fun fireButtonAdvisorStaysWithinSafeBoundsAcrossLayouts() {
        val scan = samplePhoneScan()
        val sensi = SensitivityValues(152, 138, 118, 96, 70, 110)
        HudLayout.entries.forEach { layout ->
            val advice = SensiCalculatorEngine.computeFireButtonAdvice(
                hudLayout = layout,
                device = null,
                scan = scan,
                playstyle = PlaystylePreset.ONE_TAP_DRAG,
                targetDpi = 440,
                sensitivities = sensi,
            )
            assertTrue("Size % out of bounds for $layout: ${advice.recommendedSizePercent}", advice.recommendedSizePercent in 38..72)
            assertTrue("Size dp out of bounds for $layout: ${advice.recommendedSizeDp}", advice.recommendedSizeDp in 36..92)
            assertTrue("Must frame guidance as non-hack tuning", advice.legitimateNote.contains("never cheats"))
        }
    }

    @Test
    fun tabA9PlusAndIphoneProducePlatformDistinctOutputs() {
        val tabA9Plus = repo.allDevices.first { it.id == "sam_tab_a9p_5g" }
        val iphone = repo.allDevices.first { it.brand == "Apple" && it.formFactor == FormFactor.PHONE }
        val tabScan = samplePhoneScan().copy(
            currentSmallestWidthDp = 742,
            isLandscape = true,
            inferredFormFactor = FormFactor.TABLET,
            totalRamBytes = 8L * 1024L * 1024L * 1024L,
            activeRefreshRateHz = 90f,
        )
        val stockTab = SensiCalculatorEngine.buildReport(
            mode = CalcMode.COMBINED_TO_BUFFER,
            playstyle = PlaystylePreset.BALANCED,
            device = tabA9Plus,
            scan = tabScan,
            isLiveTargetDevice = true,
            confirmedBaselineDp = null,
            inputTargetDpi = 400,
            inputSensitivities = SensitivityValues(10, 10, 10, 10, 10, 10),
            hudLayout = HudLayout.TABLET_LANDSCAPE,
            isCombinedOverride = false,
            questionnaire = com.example.model.PlayerQuestionnaire(
                dragStyle = com.example.model.DragStyle.STRAIGHT_DRAG,
                combatStyle = com.example.model.CombatStyle.RANKED,
                dpiPreference = com.example.model.DpiPreference.STOCK,
            ),
        )
        val highTab = SensiCalculatorEngine.buildReport(
            mode = CalcMode.COMBINED_TO_BUFFER,
            playstyle = PlaystylePreset.LOW_RAM_STABLE,
            device = tabA9Plus,
            scan = tabScan,
            isLiveTargetDevice = true,
            confirmedBaselineDp = null,
            inputTargetDpi = 400,
            inputSensitivities = SensitivityValues(10, 10, 10, 10, 10, 10),
            hudLayout = HudLayout.TABLET_LANDSCAPE,
            isCombinedOverride = false,
            questionnaire = com.example.model.PlayerQuestionnaire(
                dragStyle = com.example.model.DragStyle.V_SHAPE_DRAG,
                combatStyle = com.example.model.CombatStyle.PVP,
                dpiPreference = com.example.model.DpiPreference.MODERATED,
            ),
        )
        val iosReport = SensiCalculatorEngine.buildReport(
            mode = CalcMode.COMBINED_TO_BUFFER,
            playstyle = PlaystylePreset.LOW_RAM_STABLE,
            device = iphone,
            scan = samplePhoneScan(),
            isLiveTargetDevice = false,
            confirmedBaselineDp = null,
            inputTargetDpi = 393,
            inputSensitivities = SensitivityValues(150, 140, 120, 100, 70, 110),
            questionnaire = com.example.model.PlayerQuestionnaire(
                combatStyle = com.example.model.CombatStyle.PVP,
                dpiPreference = com.example.model.DpiPreference.MODERATED,
            ),
        )

        assertEquals("Stock Balanced Tab A9+ must anchor to 742 dp baseline", 742, stockTab.recommendedDpiDp)
        assertTrue("Moderated PvP Tab A9+ must bypass old 860 dp cap", highTab.recommendedDpiDp > 1000)
        assertNotNull("iPhone must return a touch multiplier", iosReport.iosTouchMultiplier)
        assertTrue("iPhone PvP touch multiplier must be > 1.2x", (iosReport.iosTouchMultiplier ?: 0f) > 1.2f)
        assertEquals("iOS log buffer must be Auto (iOS)", "Auto (iOS)", iosReport.logBufferAdvice.recommendedSize)
    }
}
