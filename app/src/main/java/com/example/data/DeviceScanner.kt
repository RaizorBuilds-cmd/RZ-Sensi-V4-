package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.res.Configuration
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.Display
import android.view.ViewConfiguration
import android.view.WindowManager
import com.example.model.ChipsetTier
import com.example.model.FormFactor
import com.example.model.LogBufferStatus
import com.example.model.ScannedDeviceInfo
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Silent internal hardware analyzer.
 * Collects safe, read-only OS display, touch-slop, memory, thermal, and chipset signals
 * solely to improve internal device matching and tuning calculations.
 * Never exposed directly in UI screens.
 */
class DeviceScanner(private val context: Context) {

    fun scanNow(): ScannedDeviceInfo {
        val config = context.resources.configuration
        val dm: DisplayMetrics = context.resources.displayMetrics
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)

        val displayInfo = readDisplayMetricsAndRates(display, dm)
        val shortSide = min(displayInfo.width, displayInfo.height).coerceAtLeast(1)
        val longSide = max(displayInfo.width, displayInfo.height).coerceAtLeast(1)
        val ratioNumeric = longSide.toFloat() / shortSide.toFloat()
        val aspectRatioLabel = formatAspectRatio(longSide, shortSide)
        val isLandscape = config.orientation == Configuration.ORIENTATION_LANDSCAPE ||
            displayInfo.width > displayInfo.height

        // Runtime smallestScreenWidthDp from Android Configuration with multi-window fallback
        val currentSwDp = when {
            config.smallestScreenWidthDp > 0 -> config.smallestScreenWidthDp
            else -> {
                val density = dm.density.takeIf { it > 0f } ?: 1f
                (shortSide / density).roundToInt()
            }
        }

        // Physical screen size & PPI with OEM glitch + aspect-ratio consistency filtering
        val rawPixelRatio = longSide.toFloat() / shortSide.toFloat()
        val xdpiCandidate = dm.xdpi.takeIf { it in 80f..900f }
        val ydpiCandidate = dm.ydpi.takeIf { it in 80f..900f }
        val xdpiConsistent = if (xdpiCandidate != null && ydpiCandidate != null) {
            val physicalRatio = max(
                displayInfo.width / xdpiCandidate,
                displayInfo.height / ydpiCandidate,
            ) / min(
                displayInfo.width / xdpiCandidate,
                displayInfo.height / ydpiCandidate,
            ).coerceAtLeast(0.01f)
            kotlin.math.abs(physicalRatio - rawPixelRatio) / rawPixelRatio <= 0.16f
        } else false

        val fallbackDpi = dm.densityDpi.toFloat().coerceIn(160f, 640f)
        val safeXdpi = if (xdpiConsistent && xdpiCandidate != null) xdpiCandidate else fallbackDpi
        val safeYdpi = if (xdpiConsistent && ydpiCandidate != null) ydpiCandidate else fallbackDpi
        val widthInches = displayInfo.width.toFloat() / safeXdpi
        val heightInches = displayInfo.height.toFloat() / safeYdpi
        val diagonalInches = hypot(widthInches.toDouble(), heightInches.toDouble())
            .toFloat()
            .coerceIn(3.8f, 16.5f)
        val physicalPpi = ((safeXdpi + safeYdpi) / 2f).coerceIn(120f, 700f)

        // Touch slop breakaway threshold in dp (real Android input gesture threshold)
        val density = dm.density.takeIf { it > 0f } ?: 1f
        val scaledTouchSlopPx = try {
            ViewConfiguration.get(context).scaledTouchSlop
        } catch (_: Throwable) {
            (8f * density).roundToInt()
        }
        val touchSlopDp = (scaledTouchSlopPx / density).coerceIn(4f, 24f)

        // Memory telemetry & pressure ratio via ActivityManager
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)
        val totalRam = memInfo.totalMem.coerceAtLeast(0L)
        val availRam = memInfo.availMem.coerceAtLeast(0L)
        val ramPressure = if (totalRam > 0L) {
            (1f - (availRam.toFloat() / totalRam.toFloat())).coerceIn(0f, 1f)
        } else 0.5f
        val memoryClassMb = activityManager?.memoryClass?.coerceAtLeast(64) ?: 256

        // Safe thermal status read (API 29+)
        val thermalElevated = readThermalElevated()

        // Safe read-only attempt for logger buffer size
        val (logRaw, logStatus, logNote) = probeLogBufferSize()

        val hardware = Build.HARDWARE.orEmpty().ifBlank { "unknown" }
        val board = Build.BOARD.orEmpty().ifBlank { "unknown" }
        val socModel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Build.SOC_MODEL.takeIf { it.isNotBlank() && it != Build.UNKNOWN } ?: hardware
        } else {
            hardware
        }

        val totalRamGb = totalRam / (1024f * 1024f * 1024f)
        val chipsetTier = classifyChipsetTier(
            socModel = socModel,
            hardware = hardware,
            board = board,
            totalRamGb = totalRamGb,
            maxHz = displayInfo.maxHz,
        )

        val inferredForm = inferFormFactor(
            smallestWidthDp = currentSwDp,
            diagonalInches = diagonalInches,
            aspectRatio = ratioNumeric,
        )

        return ScannedDeviceInfo(
            manufacturer = Build.MANUFACTURER.orEmpty().ifBlank { "Unknown" },
            brand = Build.BRAND.orEmpty().ifBlank { "Unknown" },
            model = Build.MODEL.orEmpty().ifBlank { "Unknown Device" },
            deviceCode = Build.DEVICE.orEmpty().ifBlank { "unknown" },
            hardware = hardware,
            board = board,
            socModel = socModel.ifBlank { "Unknown SoC" },
            androidVersion = Build.VERSION.RELEASE.orEmpty().ifBlank { "Unknown" },
            sdkInt = Build.VERSION.SDK_INT,
            currentSmallestWidthDp = currentSwDp,
            screenWidthPx = displayInfo.width,
            screenHeightPx = displayInfo.height,
            density = density,
            densityDpi = dm.densityDpi,
            xdpi = safeXdpi,
            ydpi = safeYdpi,
            aspectRatioLabel = aspectRatioLabel,
            aspectRatioNumeric = ratioNumeric,
            isLandscape = isLandscape,
            activeRefreshRateHz = displayInfo.activeHz,
            supportedRefreshRatesHz = displayInfo.supportedHz,
            totalRamBytes = totalRam,
            availRamBytes = availRam,
            lowMemory = memInfo.lowMemory,
            logBufferCurrentRaw = logRaw,
            logBufferStatus = logStatus,
            logBufferSourceNote = logNote,
            inferredFormFactor = inferredForm,
            scannedAtEpochMs = System.currentTimeMillis(),
            productCode = Build.PRODUCT.orEmpty(),
            diagonalInches = (diagonalInches * 100f).roundToInt() / 100f,
            physicalPpi = physicalPpi,
            touchSlopDp = (touchSlopDp * 10f).roundToInt() / 10f,
            maxSupportedRefreshRateHz = displayInfo.maxHz,
            isVariableRefresh = displayInfo.supportedHz.size >= 2 &&
                (displayInfo.maxHz - (displayInfo.supportedHz.minOrNull() ?: displayInfo.maxHz)) >= 20f,
            ramPressureRatio = ramPressure,
            memoryClassMb = memoryClassMb,
            thermalElevated = thermalElevated,
            chipsetTier = chipsetTier,
            pointerSpeed = readPointerSpeedSafe(),
            animatorScale = readGlobalScaleSafe(Settings.Global.ANIMATOR_DURATION_SCALE),
            windowAnimationScale = readGlobalScaleSafe(Settings.Global.WINDOW_ANIMATION_SCALE),
            transitionAnimationScale = readGlobalScaleSafe(Settings.Global.TRANSITION_ANIMATION_SCALE),
            isPowerSaveMode = readPowerSaveModeSafe(),
        )
    }

    private fun readPowerSaveModeSafe(): Boolean {
        return try {
            val pm = context.getSystemService(PowerManager::class.java)
            pm?.isPowerSaveMode == true
        } catch (_: Throwable) {
            false
        }
    }

    private fun readPointerSpeedSafe(): Int {
        return try {
            Settings.System.getInt(context.contentResolver, "pointer_speed", 0).coerceIn(-7, 7)
        } catch (_: Throwable) {
            0
        }
    }

    private fun readGlobalScaleSafe(key: String): Float {
        return try {
            Settings.Global.getFloat(context.contentResolver, key, 1.0f).coerceIn(0f, 3f)
        } catch (_: Throwable) {
            1.0f
        }
    }

    private data class DisplayTuple(
        val width: Int,
        val height: Int,
        val activeHz: Float,
        val maxHz: Float,
        val supportedHz: List<Float>,
    )

    private fun readDisplayMetricsAndRates(display: Display?, dm: DisplayMetrics): DisplayTuple {
        val activeMode = display?.mode
        var width = activeMode?.physicalWidth?.takeIf { it > 0 } ?: dm.widthPixels.coerceAtLeast(1)
        var height = activeMode?.physicalHeight?.takeIf { it > 0 } ?: dm.heightPixels.coerceAtLeast(1)

        if (activeMode == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val wm = context.getSystemService(WindowManager::class.java)
                val bounds = wm?.maximumWindowMetrics?.bounds
                if (bounds != null && bounds.width() > 0 && bounds.height() > 0) {
                    width = bounds.width()
                    height = bounds.height()
                }
            } catch (_: Throwable) {
            }
        }

        val activeHz = display?.refreshRate?.takeIf { it > 0f } ?: 60f
        val supported = display?.supportedModes
            ?.map { (it.refreshRate * 10f).roundToInt() / 10f }
            ?.filter { it > 0f }
            ?.distinct()
            ?.sorted()
            .orEmpty()
            .ifEmpty { listOf((activeHz * 10f).roundToInt() / 10f) }

        val maxHz = max(activeHz, supported.maxOrNull() ?: activeHz)
        return DisplayTuple(width, height, activeHz, maxHz, supported)
    }

    private fun readThermalElevated(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        return try {
            val pm = context.getSystemService(PowerManager::class.java)
            val status = pm?.currentThermalStatus ?: PowerManager.THERMAL_STATUS_NONE
            status >= PowerManager.THERMAL_STATUS_MODERATE
        } catch (_: Throwable) {
            false
        }
    }

    private fun probeLogBufferSize(): Triple<String?, LogBufferStatus, String> {
        val keys = listOf(
            "persist.logd.size",
            "persist.logd.size.main",
            "ro.logd.size",
            "ro.logd.size.main",
        )
        for (key in keys) {
            val value = readSystemPropertySafe(key)
            if (!value.isNullOrBlank()) {
                val normalized = normalizeLogBufferValue(value)
                return Triple(
                    normalized,
                    LogBufferStatus.READ_OK,
                    "Read-only value from $key. Modifying requires Developer Options or ADB.",
                )
            }
        }
        return Triple(
            null,
            LogBufferStatus.RESTRICTED_BY_OEM,
            "Android/OEM restricts reading persist.logd.size from regular apps without ADB or root.",
        )
    }

    private fun readSystemPropertySafe(key: String): String? {
        return try {
            val cls = Class.forName("android.os.SystemProperties")
            val method = cls.getMethod("get", String::class.java, String::class.java)
            val result = method.invoke(null, key, "") as? String
            result?.takeIf { it.isNotBlank() }
        } catch (_: Throwable) {
            null
        }
    }

    private fun inferFormFactor(
        smallestWidthDp: Int,
        diagonalInches: Float,
        aspectRatio: Float,
    ): FormFactor {
        return when {
            smallestWidthDp >= 600 && aspectRatio <= 1.38f && diagonalInches in 6.8f..8.7f -> FormFactor.FOLDABLE
            smallestWidthDp >= 600 || diagonalInches >= 8.5f -> FormFactor.TABLET
            else -> FormFactor.PHONE
        }
    }

    private fun formatAspectRatio(longSide: Int, shortSide: Int): String {
        val ratio = longSide.toFloat() / shortSide.toFloat()
        return when {
            ratio in 1.28f..1.38f -> "4:3"
            ratio in 1.39f..1.47f -> "7:5"
            ratio in 1.56f..1.64f -> "16:10"
            ratio in 1.72f..1.83f -> "16:9"
            ratio in 1.93f..2.05f -> "18:9"
            ratio in 2.06f..2.18f -> "19.5:9"
            ratio in 2.19f..2.29f -> "20:9"
            ratio in 2.30f..2.42f -> "21:9"
            else -> String.format("%.2f:1", ratio)
        }
    }

    companion object {
        /**
         * Normalizes raw Android persist.logd.size strings (bytes or K/M suffixes)
         * into canonical Logger buffer labels: OFF, 64K, 256K, 1M, 4M, 8M.
         */
        fun normalizeLogBufferValue(raw: String): String {
            val clean = raw.trim().uppercase()
            if (clean == "OFF" || clean == "0" || clean == "NONE") return "OFF"
            if (clean in setOf("64K", "256K", "1M", "4M", "8M")) return clean
            val numericBytes = clean.toLongOrNull()
            if (numericBytes != null) {
                return when {
                    numericBytes <= 0L -> "OFF"
                    numericBytes <= 98_304L -> "64K"
                    numericBytes <= 524_288L -> "256K"
                    numericBytes <= 2_097_152L -> "1M"
                    numericBytes <= 6_291_456L -> "4M"
                    else -> "8M"
                }
            }
            return when {
                clean.startsWith("64K") -> "64K"
                clean.startsWith("256K") -> "256K"
                clean.startsWith("1M") -> "1M"
                clean.startsWith("4M") -> "4M"
                clean.startsWith("8M") || clean.startsWith("16M") -> "8M"
                else -> clean
            }
        }

        /**
         * Silently classifies the device chipset tier from SoC/hardware/board strings,
         * RAM, and peak refresh rate so physics tuning adapts accurately per device class.
         */
        fun classifyChipsetTier(
            socModel: String,
            hardware: String,
            board: String,
            totalRamGb: Float,
            maxHz: Float,
        ): ChipsetTier {
            val id = "$socModel $hardware $board".lowercase()
            val flagshipHints = listOf(
                "sm8650", "sm8750", "sm8550", "sm8475", "sm8450", "sm8350",
                "8 elite", "8 gen 3", "8 gen 2", "8 gen 1", "8+ gen 1", "8s gen 3",
                "dimensity 9400", "dimensity 9300", "dimensity 9200", "dimensity 9000",
                "mt6991", "mt6989", "mt6985", "mt6983",
                "exynos 2400", "exynos 2200", "exynos 2500", "tensor g4", "tensor g3",
                "kirin 9010", "kirin 9000", "apple a18", "apple a17", "apple a16", "m2", "m3", "m4",
            )
            if (flagshipHints.any { id.contains(it) }) return ChipsetTier.FLAGSHIP

            val upperMidHints = listOf(
                "sm7675", "sm7635", "sm7550", "sm7475", "sm7450", "sm7325", "sm8250", "sm870",
                "7+ gen 3", "7+ gen 2", "7 gen 3", "7s gen 2", "7s gen 3", "778g", "870", "865",
                "dimensity 8400", "dimensity 8300", "dimensity 8200", "dimensity 8100", "dimensity 8050",
                "dimensity 7300", "dimensity 7200", "dimensity 7050", "mt6897", "mt6896", "mt6895", "mt6886",
                "exynos 1480", "exynos 1380", "tensor g2", "tensor",
            )
            if (upperMidHints.any { id.contains(it) }) return ChipsetTier.UPPER_MID

            val entryHints = listOf(
                "mt6761", "mt6762", "mt6765", "mt6768", "mt6769", "mt6739", "mt6737",
                "helio a", "helio g25", "helio g35", "helio g36", "helio g37", "helio p",
                "sc9863", "ums9230", "t606", "t612", "t616", "t618", "t700", "unisoc",
                "sm4250", "sm4350", "sm6115", "sm6225", "snapdragon 4", "snapdragon 662", "snapdragon 680",
                "exynos 850",
            )
            if (entryHints.any { id.contains(it) }) return ChipsetTier.ENTRY

            // Fallback heuristic from RAM + display refresh tier
            return when {
                totalRamGb >= 10.5f && maxHz >= 120f -> ChipsetTier.FLAGSHIP
                totalRamGb >= 7.5f && maxHz >= 90f -> ChipsetTier.UPPER_MID
                totalRamGb in 0.5f..4.2f && maxHz <= 65f -> ChipsetTier.ENTRY
                else -> ChipsetTier.MID
            }
        }
    }
}
