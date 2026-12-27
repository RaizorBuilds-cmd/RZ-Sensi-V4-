package com.example.model

enum class FormFactor(val label: String) {
    PHONE("Phone"),
    GAMING_PHONE("Gaming Phone"),
    TABLET("Tablet"),
    FOLDABLE("Foldable"),
}

enum class ChipsetTier {
    ENTRY,
    MID,
    UPPER_MID,
    FLAGSHIP,
}

enum class SpecVerification(val label: String) {
    VERIFIED("Verified Baseline"),
    ESTIMATED("Estimated · Verify on Device"),
}

enum class LogBufferStatus(val label: String) {
    READ_OK("Readable"),
    RESTRICTED_BY_OEM("Restricted by Android/OEM"),
    NOT_AVAILABLE("Unavailable"),
}

enum class CalcMode(val title: String, val subtitle: String) {
    SENSITIVITY_TO_DPI_BUFFER("Sensi → DPI", "Sensi Engine"),
    DPI_TO_SENSITIVITY_BUFFER("DPI → Sensi", "DPI Engine"),
    COMBINED_TO_BUFFER("Master Config", "Playstyle Bundle"),
}

enum class PlaystylePreset(val label: String, val description: String) {
    BALANCED("Balanced", "All-round control & tracking"),
    ONE_TAP_DRAG("Average OneTap", "CS & BR · Controlled one-tap drag"),
    TABLET_PRECISION("Ranked", "CS & BR · Better aim control"),
    LOW_RAM_STABLE("PvP", "Custom Rooms · Ultimate smooth drag"),
}

// === 4-Question Player Playstyle Questionnaire ===

enum class DragStyle(val label: String, val hint: String) {
    STRAIGHT_DRAG("Straight Drag", "Up Drag · Clean vertical upward pull"),
    ROTATION_DRAG("Rotation Drag", "Curved arc from side straight up"),
    DOWN_UP_DRAG("Down-Up Drag", "Quick dip down, then fast snap up"),
    J_DRAG("J-Drag", "Dip slightly down-side and whip up"),
    V_SHAPE_DRAG("V-Shape Drag", "Tight V-sweep for fast close fights"),
    ONE_TAP_FLICK_DRAG("One-Tap Flick", "Sharp, instant flick to head level"),
    MOVING_STRAFE_DRAG("Moving (Strafe)", "Side-step tracking while dragging up"),
    JUMP_DRAG("Jump Drag", "Jump shot with crisp upward pull"),
    SIT_UP_DRAG("Sit-Up Drag", "Crouch-stand combo with steady control"),
}

enum class CombatStyle(val label: String, val hint: String) {
    RANKED("Ranked", "CS & BR · Better aim control"),
    AVERAGE_ONETAP("Average OneTap", "CS & BR · Controlled aim + one-tap drag"),
    PVP("PvP", "Custom Rooms · Ultimate controlled drag"),
}

enum class DpiPreference(val label: String, val hint: String) {
    STOCK("Stock", "Keep close to normal"),
    MODERATED("Moderated", "Balanced headshot drag boost"),
}

data class PlayerQuestionnaire(
    val dragStyle: DragStyle = DragStyle.STRAIGHT_DRAG,
    val combatStyle: CombatStyle = CombatStyle.AVERAGE_ONETAP,
    val dpiPreference: DpiPreference = DpiPreference.MODERATED,
) {
    val profileTitle: String
        get() = "${dragStyle.label} · ${combatStyle.label}"

    fun toPlaystylePreset(): PlaystylePreset = when (combatStyle) {
        CombatStyle.RANKED -> PlaystylePreset.TABLET_PRECISION
        CombatStyle.AVERAGE_ONETAP -> PlaystylePreset.ONE_TAP_DRAG
        CombatStyle.PVP -> PlaystylePreset.LOW_RAM_STABLE
    }
}

enum class HudLayout(val label: String, val shortLabel: String) {
    THUMB("Thumb (2-Finger)", "Thumb"),
    THREE_FINGER("3-Finger Claw", "3-Finger"),
    FOUR_FINGER("4-Finger Claw", "4-Finger"),
    TABLET_LANDSCAPE("Tablet Landscape", "Tablet"),
}

data class FireButtonAdvice(
    val hudLayout: HudLayout,
    val recommendedSizePercent: Int,
    val recommendedSizeDp: Int,
    val sizeRangePercent: String,
    val dragFeelLabel: String,
    val dragFeelNote: String,
    val placementTip: String,
    val touchResponseNote: String,
    val legitimateNote: String,
)

enum class DpiRiskLevel(val label: String) {
    SAFE("Standard"),
    CAUTION_HIGH("Boosted"),
    EXTREME_RISK("High-Impact"),
}

enum class CrosshairPreset(val label: String) {
    DOT("Dot"),
    CROSS("Cross"),
    CIRCLE_DOT("Circle + Dot"),
    T_SHAPE("T-Shape"),
}

data class CrosshairConfig(
    val enabled: Boolean = false,
    val hidden: Boolean = false,
    val locked: Boolean = false,
    val preset: CrosshairPreset = CrosshairPreset.CIRCLE_DOT,
    val sizeDp: Float = 26f,
    val strokeWidthDp: Float = 2.2f,
    val colorArgb: Long = 0xFF63D2FFL,
    val opacity: Float = 0.90f,
    val offsetXDp: Float = 0f,
    val offsetYDp: Float = 0f,
)

data class GameProfileEntry(
    val packageName: String,
    val displayName: String,
    val isBuiltIn: Boolean = false,
    val boundPresetId: String? = null,
    val boundPresetName: String = "Master Config",
    val boundTargetDpi: Int = 520,
    val boundSensitivities: SensitivityValues = SensitivityValues(168, 152, 134, 114, 82, 128),
    val boundBuffer: String = "4M",
    val boundCrosshairPreset: CrosshairPreset = CrosshairPreset.CIRCLE_DOT,
    val autoShowCrosshair: Boolean = false,
    val landscapeChecked: Boolean = true,
    val lastPlayedEpochMs: Long = 0L,
)

data class DeviceProfile(
    val id: String,
    val brand: String,
    val model: String,
    val aliases: List<String> = emptyList(),
    val formFactor: FormFactor,
    val chipset: String,
    val refreshRatesHz: List<Int>,
    val touchSamplingHz: Int? = null,
    val touchSamplingVerified: Boolean = false,
    val referenceDpiDp: Int? = null,
    val safeDpiMin: Int,
    val safeDpiMax: Int,
    val dpiNote: String,
    val dpiVerification: SpecVerification = SpecVerification.ESTIMATED,
    val ramTiersGb: List<Int>,
    val defaultLogBuffer: String,
    val logBufferBehavior: String,
) {
    val maxRefreshHz: Int get() = refreshRatesHz.maxOrNull() ?: 60
    val displayName: String get() = "$brand $model"
    val isAppleIos: Boolean get() = brand.equals("Apple", ignoreCase = true)
}

data class ScannedDeviceInfo(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val deviceCode: String,
    val hardware: String,
    val board: String,
    val socModel: String,
    val androidVersion: String,
    val sdkInt: Int,
    val currentSmallestWidthDp: Int,
    val screenWidthPx: Int,
    val screenHeightPx: Int,
    val density: Float,
    val densityDpi: Int,
    val xdpi: Float,
    val ydpi: Float,
    val aspectRatioLabel: String,
    val aspectRatioNumeric: Float,
    val isLandscape: Boolean,
    val activeRefreshRateHz: Float,
    val supportedRefreshRatesHz: List<Float>,
    val totalRamBytes: Long,
    val availRamBytes: Long,
    val lowMemory: Boolean,
    val logBufferCurrentRaw: String?,
    val logBufferStatus: LogBufferStatus,
    val logBufferSourceNote: String,
    val inferredFormFactor: FormFactor,
    val scannedAtEpochMs: Long,
    // Silent internal calibration signals (never displayed in UI)
    val productCode: String = "",
    val diagonalInches: Float = 6.5f,
    val physicalPpi: Float = 400f,
    val touchSlopDp: Float = 8f,
    val maxSupportedRefreshRateHz: Float = activeRefreshRateHz,
    val isVariableRefresh: Boolean = false,
    val ramPressureRatio: Float = 0.5f,
    val memoryClassMb: Int = 256,
    val thermalElevated: Boolean = false,
    val chipsetTier: ChipsetTier = ChipsetTier.MID,
    val pointerSpeed: Int = 0,
    val animatorScale: Float = 1.0f,
    val windowAnimationScale: Float = 1.0f,
    val transitionAnimationScale: Float = 1.0f,
    val isPowerSaveMode: Boolean = false,
) {
    val totalRamGbApprox: Float get() = totalRamBytes / (1024f * 1024f * 1024f)
    val availRamGbApprox: Float get() = availRamBytes / (1024f * 1024f * 1024f)
    val resolutionLabel: String get() = "${screenWidthPx}×${screenHeightPx}"
    val orientationLabel: String get() = if (isLandscape) "Landscape" else "Portrait"
    val resolvedDeviceName: String
        get() {
            val cleanMfr = manufacturer.trim()
            val cleanModel = model.trim()
            val formattedMfr = cleanMfr.replaceFirstChar {
                if (it.isLowerCase()) it.titlecase() else it.toString()
            }
            return when {
                cleanModel.isBlank() || cleanModel.equals("Unknown Device", ignoreCase = true) ->
                    formattedMfr.takeIf { it.isNotBlank() && !it.equals("Unknown", ignoreCase = true) } ?: "Android Device"
                cleanMfr.isBlank() || cleanMfr.equals("Unknown", ignoreCase = true) ->
                    cleanModel
                cleanModel.startsWith(cleanMfr, ignoreCase = true) ->
                    cleanModel
                else -> "$formattedMfr $cleanModel"
            }
        }
}

data class SensitivityValues(
    val general: Int = 168,
    val redDot: Int = 152,
    val scope2x: Int = 134,
    val scope4x: Int = 114,
    val sniper: Int = 82,
    val freeLook: Int = 128,
) {
    fun clamped(): SensitivityValues = copy(
        general = general.coerceIn(0, 200),
        redDot = redDot.coerceIn(0, 200),
        scope2x = scope2x.coerceIn(0, 200),
        scope4x = scope4x.coerceIn(0, 200),
        sniper = sniper.coerceIn(0, 200),
        freeLook = freeLook.coerceIn(0, 200),
    )

    val averageAimSensi: Float
        get() = (general + redDot + scope2x + scope4x) / 4f
}

data class LogBufferAdvice(
    val recommendedSize: String,
    val defaultSize: String,
    val currentSize: String,
    val reason: String,
    val stabilityNote: String,
    val adbCaveat: String,
    val adbReadCommand: String = "adb shell getprop persist.logd.size",
    val adbSetCommand: String,
)

data class TuningReport(
    val mode: CalcMode,
    val playstyle: PlaystylePreset,
    val playstyleProfileLabel: String,
    val sourceLabel: String,
    val matchedDevice: DeviceProfile?,
    val isPhysicsFallback: Boolean,
    val deviceSummaryModel: String,
    val refreshRateSummary: String,
    val currentDpiDp: Int,
    val currentDpiLabel: String,
    val referenceDpiDp: Int?,
    val referenceDpiDisplay: String,
    val referenceDpiConfirmedByUser: Boolean,
    val recommendedDpiDp: Int,
    val iosTouchMultiplier: Float?,
    val safeDpiMin: Int,
    val safeDpiMax: Int,
    val dpiRiskLevel: DpiRiskLevel,
    val riskWarningMessage: String?,
    val sensitivities: SensitivityValues,
    val logBufferAdvice: LogBufferAdvice,
    val fireButtonAdvice: FireButtonAdvice,
    val stabilityNote: String,
    val isCustomOverride: Boolean = false,
    val setupSteps: List<String>,
    val disclaimer: String,
)

data class SavedProfile(
    val id: String,
    val name: String,
    val deviceName: String,
    val targetDpiDp: Int,
    val referenceDpiDp: Int?,
    val recommendedBuffer: String,
    val sensitivities: SensitivityValues,
    val modeName: String,
    val savedAtEpochMs: Long,
)
