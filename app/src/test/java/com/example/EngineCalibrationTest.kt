package com.example

import com.example.data.DeviceRepository
import com.example.data.DeviceScanner
import com.example.domain.SensiCalculatorEngine
import com.example.model.CalcMode
import com.example.model.ChipsetTier
import com.example.model.CombatStyle
import com.example.model.DpiPreference
import com.example.model.DragStyle
import com.example.model.FormFactor
import com.example.model.HudLayout
import com.example.model.LogBufferStatus
import com.example.model.PlayerQuestionnaire
import com.example.model.PlaystylePreset
import com.example.model.ScannedDeviceInfo
import com.example.model.SensitivityValues
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EngineCalibrationTest {

    private fun fakeScan(
        brand: String = "Generic",
        manufacturer: String = "Generic",
        model: String = "Test Phone",
        deviceCode: String = "test_phone",
        productCode: String = "",
        swDp: Int = 392,
        refreshHz: Float = 60f,
        maxHz: Float = refreshHz,
        totalRamGb: Float = 6f,
        availRamGb: Float = 3f,
        lowMemory: Boolean = false,
        thermalElevated: Boolean = false,
        diagonalInches: Float = 6.55f,
        touchSlopDp: Float = 8f,
        formFactor: FormFactor = FormFactor.PHONE,
        chipsetTier: ChipsetTier = ChipsetTier.MID,
    ): ScannedDeviceInfo {
        val totalBytes = (totalRamGb * 1024f * 1024f * 1024f).toLong()
        val availBytes = (availRamGb * 1024f * 1024f * 1024f).toLong()
        return ScannedDeviceInfo(
            manufacturer = manufacturer,
            brand = brand,
            model = model,
            deviceCode = deviceCode,
            hardware = "qcom",
            board = "test",
            socModel = "test_soc",
            androidVersion = "14",
            sdkInt = 34,
            currentSmallestWidthDp = swDp,
            screenWidthPx = if (formFactor == FormFactor.TABLET) 1920 else 1080,
            screenHeightPx = if (formFactor == FormFactor.TABLET) 1200 else 2400,
            density = 2.75f,
            densityDpi = 440,
            xdpi = 400f,
            ydpi = 400f,
            aspectRatioLabel = if (formFactor == FormFactor.TABLET) "16:10" else "20:9",
            aspectRatioNumeric = if (formFactor == FormFactor.TABLET) 1.6f else 2.22f,
            isLandscape = formFactor == FormFactor.TABLET,
            activeRefreshRateHz = refreshHz,
            supportedRefreshRatesHz = listOf(60f, maxHz).distinct(),
            totalRamBytes = totalBytes,
            availRamBytes = availBytes,
            lowMemory = lowMemory,
            logBufferCurrentRaw = null,
            logBufferStatus = LogBufferStatus.RESTRICTED_BY_OEM,
            logBufferSourceNote = "restricted",
            inferredFormFactor = formFactor,
            scannedAtEpochMs = 0L,
            productCode = productCode,
            diagonalInches = diagonalInches,
            physicalPpi = 400f,
            touchSlopDp = touchSlopDp,
            maxSupportedRefreshRateHz = maxHz,
            isVariableRefresh = maxHz > 60f,
            ramPressureRatio = (1f - (availRamGb / totalRamGb)).coerceIn(0f, 1f),
            memoryClassMb = 256,
            thermalElevated = thermalElevated,
            chipsetTier = chipsetTier,
        )
    }

    @Test
    fun logBufferNormalizationReturnsAllowedLabelsOnly() {
        assertEquals("OFF", DeviceScanner.normalizeLogBufferValue("0"))
        assertEquals("OFF", DeviceScanner.normalizeLogBufferValue("off"))
        assertEquals("64K", DeviceScanner.normalizeLogBufferValue("65536"))
        assertEquals("256K", DeviceScanner.normalizeLogBufferValue("262144"))
        assertEquals("1M", DeviceScanner.normalizeLogBufferValue("1048576"))
        assertEquals("4M", DeviceScanner.normalizeLogBufferValue("4194304"))
        assertEquals("8M", DeviceScanner.normalizeLogBufferValue("8388608"))
        assertEquals("8M", DeviceScanner.normalizeLogBufferValue("16M"))
    }

    @Test
    fun scoredMatcherRejectsUnknownDeviceAndDistinguishesVariants() {
        val repo = DeviceRepository()
        val unknown = fakeScan(brand = "ObscureOEM", manufacturer = "ObscureOEM", model = "HyperPhone Z999")
        assertNull(repo.findMatch(unknown))

        val tabA9Plus = repo.allDevices.firstOrNull { it.id == "sam_tab_a9p_5g" }
        assertNotNull(tabA9Plus)
        val tabScan = fakeScan(
            brand = "samsung",
            manufacturer = "samsung",
            model = "SM-X216B",
            deviceCode = "gta9pwifi",
            swDp = 742,
            diagonalInches = 11.0f,
            formFactor = FormFactor.TABLET,
        )
        val matched = repo.findMatch(tabScan)
        assertNotNull(matched)
        assertEquals("Samsung", matched?.brand)
        assertTrue(matched?.model?.contains("A9", ignoreCase = true) == true)
    }

    @Test
    fun stockPreferenceStaysCloseToBaselineWhileModeratedLifts() {
        val scan = fakeScan(swDp = 392, refreshHz = 90f, totalRamGb = 8f, availRamGb = 4f)
        val stockQ = PlayerQuestionnaire(DragStyle.STRAIGHT_DRAG, CombatStyle.AVERAGE_ONETAP, DpiPreference.STOCK)
        val modQ = PlayerQuestionnaire(DragStyle.STRAIGHT_DRAG, CombatStyle.AVERAGE_ONETAP, DpiPreference.MODERATED)

        val (stockDpi, stockSensi) = SensiCalculatorEngine.generatePlaystyleBundle(
            device = null,
            scan = scan,
            confirmedBaselineDp = null,
            playstyle = stockQ.toPlaystylePreset(),
            questionnaire = stockQ,
            isLiveTargetDevice = true,
        )
        val (modDpi, _) = SensiCalculatorEngine.generatePlaystyleBundle(
            device = null,
            scan = scan,
            confirmedBaselineDp = null,
            playstyle = modQ.toPlaystylePreset(),
            questionnaire = modQ,
            isLiveTargetDevice = true,
        )

        assertTrue("Expected Stock DPI ($stockDpi) close to baseline 392", stockDpi in 380..440)
        assertTrue("Expected Moderated DPI ($modDpi) > Stock DPI ($stockDpi)", modDpi > stockDpi + 100)
        assertTrue(stockSensi.general in 150..200)
    }

    @Test
    fun combatStyleProgressionRankedToAverageToPvP() {
        val scan = fakeScan(swDp = 392, refreshHz = 60f, totalRamGb = 8f, availRamGb = 5f)
        val ranked = PlayerQuestionnaire(DragStyle.STRAIGHT_DRAG, CombatStyle.RANKED, DpiPreference.MODERATED)
        val oneTap = PlayerQuestionnaire(DragStyle.STRAIGHT_DRAG, CombatStyle.AVERAGE_ONETAP, DpiPreference.MODERATED)
        val pvp = PlayerQuestionnaire(DragStyle.STRAIGHT_DRAG, CombatStyle.PVP, DpiPreference.MODERATED)

        val (rDpi, rSensi) = SensiCalculatorEngine.generatePlaystyleBundle(null, scan, null, ranked.toPlaystylePreset(), ranked)
        val (oDpi, oSensi) = SensiCalculatorEngine.generatePlaystyleBundle(null, scan, null, oneTap.toPlaystylePreset(), oneTap)
        val (pDpi, pSensi) = SensiCalculatorEngine.generatePlaystyleBundle(null, scan, null, pvp.toPlaystylePreset(), pvp)

        assertTrue("DPI should scale Ranked ($rDpi) < OneTap ($oDpi) < PvP ($pDpi)", rDpi < oDpi && oDpi < pDpi)
        assertTrue("General should scale Ranked (${rSensi.general}) <= OneTap (${oSensi.general}) <= PvP (${pSensi.general})", rSensi.general <= oSensi.general && oSensi.general <= pSensi.general)
    }

    @Test
    fun loggerBufferAlwaysAllowedAndAdaptsToThermalAndRamPressure() {
        val allowed = SensiCalculatorEngine.ALLOWED_LOG_BUFFERS.toSet()
        val coolPvpScan = fakeScan(totalRamGb = 12f, availRamGb = 8f, thermalElevated = false, chipsetTier = ChipsetTier.FLAGSHIP)
        val hotMidScan = fakeScan(totalRamGb = 6f, availRamGb = 2f, thermalElevated = true, chipsetTier = ChipsetTier.MID)
        val lowMemScan = fakeScan(totalRamGb = 3f, availRamGb = 0.3f, lowMemory = true, chipsetTier = ChipsetTier.ENTRY)

        val pvpQ = PlayerQuestionnaire(DragStyle.ONE_TAP_FLICK_DRAG, CombatStyle.PVP, DpiPreference.MODERATED)
        val coolAdvice = SensiCalculatorEngine.computeLogBufferAdvice(SensitivityValues(), 560, null, coolPvpScan, true, PlaystylePreset.LOW_RAM_STABLE, pvpQ)
        val hotAdvice = SensiCalculatorEngine.computeLogBufferAdvice(SensitivityValues(), 560, null, hotMidScan, true, PlaystylePreset.LOW_RAM_STABLE, pvpQ)
        val lowAdvice = SensiCalculatorEngine.computeLogBufferAdvice(SensitivityValues(), 420, null, lowMemScan, true, PlaystylePreset.BALANCED, pvpQ)

        assertTrue(coolAdvice.recommendedSize in allowed)
        assertTrue(hotAdvice.recommendedSize in allowed)
        assertTrue(lowAdvice.recommendedSize in allowed)
        assertEquals("8M", coolAdvice.recommendedSize)
        assertEquals("256K", hotAdvice.recommendedSize)
        assertEquals("OFF", lowAdvice.recommendedSize)
    }

    @Test
    fun appleAndTabletReportsStayTelemetryFree() {
        val repo = DeviceRepository()
        val iphone = repo.allDevices.first { it.isAppleIos && it.formFactor == FormFactor.PHONE }
        val tablet = repo.allDevices.first { it.id == "sam_tab_a9p_5g" }
        val liveSecretScan = fakeScan(model = "SECRET_MODEL_XYZ99", swDp = 411)

        val liveReport = SensiCalculatorEngine.buildReport(
            mode = CalcMode.COMBINED_TO_BUFFER,
            playstyle = PlaystylePreset.ONE_TAP_DRAG,
            device = null,
            scan = liveSecretScan,
            isLiveTargetDevice = true,
            confirmedBaselineDp = null,
            inputTargetDpi = 411,
            inputSensitivities = SensitivityValues(),
            hudLayout = HudLayout.THUMB,
        )
        val text = SensiCalculatorEngine.formatReportAsPlainText(liveReport)
        assertTrue("Live device name must be shown truthfully", text.contains("Generic SECRET_MODEL_XYZ99"))
        assertFalse("Raw hardware must not appear in report", text.contains("qcom"))
        assertFalse("Raw SoC must not appear in report", text.contains("test_soc"))
        assertFalse("Raw resolution must not appear in report", text.contains("1080×2400"))

        val iosReport = SensiCalculatorEngine.buildReport(
            mode = CalcMode.COMBINED_TO_BUFFER,
            playstyle = PlaystylePreset.ONE_TAP_DRAG,
            device = iphone,
            scan = liveSecretScan,
            isLiveTargetDevice = false,
            confirmedBaselineDp = null,
            inputTargetDpi = 393,
            inputSensitivities = SensitivityValues(),
            hudLayout = HudLayout.THUMB,
        )
        assertNotNull(iosReport.iosTouchMultiplier)
        assertEquals("Auto (iOS)", iosReport.logBufferAdvice.recommendedSize)

        val tabReport = SensiCalculatorEngine.buildReport(
            mode = CalcMode.COMBINED_TO_BUFFER,
            playstyle = PlaystylePreset.TABLET_PRECISION,
            device = tablet,
            scan = fakeScan(swDp = 742, formFactor = FormFactor.TABLET, diagonalInches = 11.0f),
            isLiveTargetDevice = false,
            confirmedBaselineDp = null,
            inputTargetDpi = 742,
            inputSensitivities = SensitivityValues(),
            hudLayout = HudLayout.TABLET_LANDSCAPE,
            questionnaire = PlayerQuestionnaire(DragStyle.SIT_UP_DRAG, CombatStyle.RANKED, DpiPreference.STOCK),
        )
        assertEquals("742 dp (Tablet landscape)", tabReport.referenceDpiDisplay)
        assertTrue(tabReport.fireButtonAdvice.recommendedSizePercent in 46..72)
    }

    @Test
    fun allNineDragStylesGenerateDistinctValidProfiles() {
        assertEquals(9, DragStyle.entries.size)
        val scan = fakeScan(swDp = 392, refreshHz = 120f, totalRamGb = 8f, availRamGb = 4f)
        val signatures = DragStyle.entries.map { style ->
            val q = PlayerQuestionnaire(style, CombatStyle.AVERAGE_ONETAP, DpiPreference.MODERATED)
            val report = SensiCalculatorEngine.buildReport(
                mode = CalcMode.COMBINED_TO_BUFFER,
                playstyle = q.toPlaystylePreset(),
                device = null,
                scan = scan,
                isLiveTargetDevice = true,
                confirmedBaselineDp = null,
                inputTargetDpi = 392,
                inputSensitivities = SensitivityValues(),
                questionnaire = q,
            )
            assertTrue(report.sensitivities.general in 1..200)
            assertTrue(report.sensitivities.redDot in 1..200)
            assertTrue(report.recommendedDpiDp in SensiCalculatorEngine.MIN_DPI_INPUT..SensiCalculatorEngine.MAX_DPI_INPUT)
            assertTrue(report.logBufferAdvice.recommendedSize in SensiCalculatorEngine.ALLOWED_LOG_BUFFERS)
            assertTrue(report.fireButtonAdvice.recommendedSizePercent in 38..72)
            "${report.recommendedDpiDp}_${report.sensitivities.general}_${report.sensitivities.redDot}_${report.sensitivities.scope2x}_${report.fireButtonAdvice.recommendedSizePercent}"
        }.toSet()
        assertTrue("Expected distinct tuning profiles across all 9 drag styles, got ${signatures.size}", signatures.size >= 8)
    }

    @Test
    fun powerSaveModeKeepsLoggerBufferLean() {
        val scanPowerSave = fakeScan(
            totalRamGb = 12f,
            availRamGb = 8f,
            thermalElevated = false,
            chipsetTier = ChipsetTier.FLAGSHIP,
        ).copy(isPowerSaveMode = true)
        val pvpQ = PlayerQuestionnaire(DragStyle.ONE_TAP_FLICK_DRAG, CombatStyle.PVP, DpiPreference.MODERATED)
        val advice = SensiCalculatorEngine.computeLogBufferAdvice(
            SensitivityValues(),
            560,
            null,
            scanPowerSave,
            true,
            PlaystylePreset.LOW_RAM_STABLE,
            pvpQ,
        )
        assertEquals("1M", advice.recommendedSize)
    }
}
