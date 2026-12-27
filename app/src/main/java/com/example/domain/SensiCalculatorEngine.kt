package com.example.domain

import com.example.data.DeviceScanner
import com.example.model.CalcMode
import com.example.model.ChipsetTier
import com.example.model.CombatStyle
import com.example.model.DeviceProfile
import com.example.model.DpiPreference
import com.example.model.DpiRiskLevel
import com.example.model.DragStyle
import com.example.model.FireButtonAdvice
import com.example.model.FormFactor
import com.example.model.HudLayout
import com.example.model.LogBufferAdvice
import com.example.model.LogBufferStatus
import com.example.model.PlayerQuestionnaire
import com.example.model.PlaystylePreset
import com.example.model.ScannedDeviceInfo
import com.example.model.SensitivityValues
import com.example.model.TuningReport
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

object SensiCalculatorEngine {

    const val DEFAULT_DISCLAIMER =
        "All DPI, sensitivity, touch multiplier, fire-button, log-buffer, and crosshair outputs are legitimate control and feel tuning guides—no cheats, hacks, aimbots, or game-file edits."

    const val FIRE_BUTTON_LEGITIMATE_NOTE =
        "Headshot consistency comes from legitimate control tuning: balanced drag speed, comfortable DPI or touch feel, clean glass, and steady muscle memory—never cheats, aimbots, or game-file modifications."

    val ALLOWED_LOG_BUFFERS = listOf("OFF", "64K", "256K", "1M", "4M", "8M")

    // Broad numerical range for Android developer width input (no conservative caps)
    const val MIN_DPI_INPUT = 240
    const val MAX_DPI_INPUT = 1440

    /**
     * Kept for visual reference bar markers only—calculation engines NEVER clamp outputs to these bounds.
     */
    fun computePhysicsSafeBounds(scan: ScannedDeviceInfo): Pair<Int, Int> {
        val current = scan.currentSmallestWidthDp.coerceAtLeast(320)
        return if (scan.inferredFormFactor == FormFactor.TABLET || current >= 600) {
            (current * 0.86f).roundToInt().coerceAtLeast(520) to
                (current * 1.16f).roundToInt().coerceAtMost(940)
        } else {
            (current * 0.90f).roundToInt().coerceAtLeast(320) to
                (current * 1.28f).roundToInt().coerceAtMost(560)
        }
    }

    fun getEffectiveSafeBounds(
        device: DeviceProfile?,
        scan: ScannedDeviceInfo,
        confirmedBaselineDp: Int?,
    ): Pair<Int, Int> {
        if (device != null) {
            if (device.isAppleIos) return device.safeDpiMin to device.safeDpiMax
            val base = confirmedBaselineDp
            if (base != null && base > 0) {
                val delta = abs(base - (device.referenceDpiDp ?: base))
                if (delta >= 60) {
                    return if (base >= 600) {
                        (base * 0.86f).roundToInt().coerceAtLeast(520) to
                            (base * 1.16f).roundToInt().coerceAtMost(940)
                    } else {
                        (base * 0.90f).roundToInt().coerceAtLeast(320) to
                            (base * 1.28f).roundToInt().coerceAtMost(560)
                    }
                }
            }
            return device.safeDpiMin to device.safeDpiMax
        }
        return computePhysicsSafeBounds(scan)
    }

    /**
     * Non-blocking intensity tier badge (never clamps or stops responsive outputs).
     */
    fun evaluateRisk(
        targetDpi: Int,
        safeMin: Int,
        safeMax: Int,
        isAppleIos: Boolean,
    ): Pair<DpiRiskLevel, String?> {
        if (isAppleIos) return DpiRiskLevel.SAFE to null
        return when {
            targetDpi > safeMax + 120 || targetDpi >= 900 -> DpiRiskLevel.EXTREME_RISK to null
            targetDpi > safeMax || targetDpi < safeMin -> DpiRiskLevel.CAUTION_HIGH to null
            else -> DpiRiskLevel.SAFE to null
        }
    }

    private fun isTabletLike(device: DeviceProfile?, scan: ScannedDeviceInfo): Boolean {
        val form = device?.formFactor ?: scan.inferredFormFactor
        return form == FormFactor.TABLET || form == FormFactor.FOLDABLE || scan.currentSmallestWidthDp >= 600
    }

    private fun effectiveRefreshHz(device: DeviceProfile?, scan: ScannedDeviceInfo): Float {
        return device?.maxRefreshHz?.toFloat()
            ?: maxOf(scan.maxSupportedRefreshRateHz, scan.activeRefreshRateHz).coerceAtLeast(60f)
    }

    private fun effectiveDiagonalInches(device: DeviceProfile?, scan: ScannedDeviceInfo): Float {
        if (device == null) return scan.diagonalInches.coerceIn(4.7f, 15.0f)
        return when (device.formFactor) {
            FormFactor.TABLET -> if (device.model.contains("mini", ignoreCase = true) || device.model.contains("a9", ignoreCase = true) && !device.model.contains("+", ignoreCase = true)) 8.7f else 10.9f
            FormFactor.FOLDABLE -> 7.6f
            FormFactor.GAMING_PHONE -> 6.78f
            FormFactor.PHONE -> if (device.isAppleIos && device.model.contains("mini", ignoreCase = true)) 5.4f else 6.55f
        }
    }

    private fun effectiveChipsetTier(device: DeviceProfile?, scan: ScannedDeviceInfo): ChipsetTier {
        if (device == null) return scan.chipsetTier
        val id = device.chipset.lowercase()
        val maxRam = device.ramTiersGb.maxOrNull()?.toFloat() ?: 6f
        return DeviceScanner.classifyChipsetTier(
            socModel = id,
            hardware = "",
            board = "",
            totalRamGb = maxRam,
            maxHz = device.maxRefreshHz.toFloat(),
        )
    }

    private fun computePhysicalDragFactor(diagonalInches: Float): Float {
        return when {
            diagonalInches <= 5.8f -> 1.05f
            diagonalInches <= 6.25f -> 1.02f
            diagonalInches <= 6.68f -> 1.00f
            diagonalInches <= 7.05f -> 0.98f
            diagonalInches <= 8.2f -> 0.95f
            diagonalInches <= 9.6f -> 0.92f
            else -> 0.89f
        }
    }

    private fun computeRefreshDamping(refreshHz: Float): Float {
        return when {
            refreshHz >= 165f -> 0.93f
            refreshHz >= 144f -> 0.95f
            refreshHz >= 120f -> 0.97f
            refreshHz >= 90f -> 1.01f
            else -> 1.05f
        }
    }

    private fun computeTouchSamplingDamping(device: DeviceProfile?): Float {
        val touchHz = device?.touchSamplingHz?.toFloat() ?: 0f
        return when {
            touchHz >= 600f -> 0.93f
            touchHz >= 480f -> 0.95f
            touchHz >= 300f -> 0.97f
            touchHz >= 240f -> 0.99f
            else -> 1.00f
        }
    }

    private fun computeTouchSlopBreakaway(scan: ScannedDeviceInfo, isLive: Boolean): Float {
        if (!isLive) return 1.00f
        // Neutral at Android standard ~8 dp; gentle upward lift when OEM raises gesture slop
        val extraDp = (scan.touchSlopDp - 8f).coerceIn(-2f, 8f)
        return (1f + extraDp * 0.008f).coerceIn(0.98f, 1.06f)
    }

    /**
     * Computes an iOS/iPadOS touch-feel multiplier when logical width is locked by Apple.
     */
    fun computeIosTouchMultiplier(
        isTablet: Boolean,
        sensi: SensitivityValues,
        questionnaire: PlayerQuestionnaire,
        refreshHz: Float = 60f,
    ): Float {
        val base = if (isTablet) 1.08f else 1.16f
        val dragShift = when (questionnaire.dragStyle) {
            DragStyle.STRAIGHT_DRAG -> 0.05f
            DragStyle.ROTATION_DRAG -> 0.11f
            DragStyle.DOWN_UP_DRAG -> 0.13f
            DragStyle.J_DRAG -> 0.10f
            DragStyle.V_SHAPE_DRAG -> 0.14f
            DragStyle.ONE_TAP_FLICK_DRAG -> 0.18f
            DragStyle.MOVING_STRAFE_DRAG -> 0.08f
            DragStyle.JUMP_DRAG -> 0.12f
            DragStyle.SIT_UP_DRAG -> 0.02f
        }
        val combatShift = when (questionnaire.combatStyle) {
            CombatStyle.RANKED -> 0.04f
            CombatStyle.AVERAGE_ONETAP -> 0.14f
            CombatStyle.PVP -> 0.24f
        }
        val prefShift = when (questionnaire.dpiPreference) {
            DpiPreference.STOCK -> 0.0f
            DpiPreference.MODERATED -> 0.18f
        }
        val promotionShift = if (refreshHz >= 120f) -0.06f else 0.03f
        val sensiShift = ((sensi.general + sensi.redDot) / 2f - 145f) / 420f
        val raw = base + dragShift + combatShift + prefShift + promotionShift + sensiShift
        return ((raw * 100f).roundToInt() / 100f).coerceIn(0.95f, 1.95f)
    }

    /**
     * Computes proportional DPI boost relative to the device's true baseline width.
     * Respects STOCK strictly (tight near baseline) vs MODERATED (calibrated responsive lift).
     */
    private fun computeCalibratedDpiDelta(
        anchorBase: Int,
        device: DeviceProfile?,
        scan: ScannedDeviceInfo,
        playstyle: PlaystylePreset,
        questionnaire: PlayerQuestionnaire,
    ): Int {
        val tablet = isTabletLike(device, scan)
        val form = device?.formFactor ?: scan.inferredFormFactor
        val refreshHz = effectiveRefreshHz(device, scan)
        val diag = effectiveDiagonalInches(device, scan)
        val tier = effectiveChipsetTier(device, scan)

        // Stock keeps DPI tightly anchored around factory smallest width.
        if (questionnaire.dpiPreference == DpiPreference.STOCK) {
            val fineCombat = when (questionnaire.combatStyle) {
                CombatStyle.RANKED -> 0
                CombatStyle.AVERAGE_ONETAP -> if (tablet) 18 else 14
                CombatStyle.PVP -> if (tablet) 34 else 28
            }
            val fineDrag = when (questionnaire.dragStyle) {
                DragStyle.STRAIGHT_DRAG -> 0
                DragStyle.ROTATION_DRAG -> if (tablet) 10 else 8
                DragStyle.DOWN_UP_DRAG -> if (tablet) 12 else 10
                DragStyle.J_DRAG -> if (tablet) 8 else 6
                DragStyle.V_SHAPE_DRAG -> if (tablet) 12 else 10
                DragStyle.ONE_TAP_FLICK_DRAG -> if (tablet) 16 else 14
                DragStyle.MOVING_STRAFE_DRAG -> if (tablet) 6 else 4
                DragStyle.JUMP_DRAG -> if (tablet) 10 else 8
                DragStyle.SIT_UP_DRAG -> if (tablet) -4 else -2
            }
            return (fineCombat + fineDrag).coerceIn(-12, if (tablet) 52 else 42)
        }

        // Moderated applies a smooth proportional lift tailored to every device's geometry & panel speed.
        val baseFraction = when (questionnaire.combatStyle) {
            CombatStyle.RANKED -> if (tablet) 0.14f else 0.24f
            CombatStyle.AVERAGE_ONETAP -> if (tablet) 0.26f else 0.48f
            CombatStyle.PVP -> if (tablet) 0.40f else 0.80f
        }
        val dragFraction = when (questionnaire.dragStyle) {
            DragStyle.STRAIGHT_DRAG -> 0.04f
            DragStyle.ROTATION_DRAG -> 0.10f
            DragStyle.DOWN_UP_DRAG -> 0.12f
            DragStyle.J_DRAG -> 0.09f
            DragStyle.V_SHAPE_DRAG -> 0.13f
            DragStyle.ONE_TAP_FLICK_DRAG -> 0.16f
            DragStyle.MOVING_STRAFE_DRAG -> 0.06f
            DragStyle.JUMP_DRAG -> 0.11f
            DragStyle.SIT_UP_DRAG -> 0.02f
        }
        val styleFraction = when (playstyle) {
            PlaystylePreset.BALANCED -> 0.00f
            PlaystylePreset.ONE_TAP_DRAG -> 0.05f
            PlaystylePreset.TABLET_PRECISION -> -0.04f
            PlaystylePreset.LOW_RAM_STABLE -> 0.04f
        }
        val refreshFraction = when {
            refreshHz >= 165f -> -0.06f
            refreshHz >= 144f -> -0.04f
            refreshHz >= 120f -> -0.01f
            refreshHz >= 90f -> 0.03f
            else -> 0.07f // Extra crispness for 60 Hz budget screens
        }
        val formFraction = when (form) {
            FormFactor.GAMING_PHONE -> -0.05f
            FormFactor.FOLDABLE -> 0.02f
            FormFactor.TABLET -> 0.00f
            FormFactor.PHONE -> 0.00f
        }
        val tierFraction = when (tier) {
            ChipsetTier.ENTRY -> 0.04f // Compensates slightly slower frame response on budget SoCs
            ChipsetTier.MID -> 0.01f
            ChipsetTier.UPPER_MID -> 0.00f
            ChipsetTier.FLAGSHIP -> -0.02f
        }
        val diagFraction = when {
            diag <= 6.1f -> 0.03f
            diag >= 10.5f -> -0.03f
            else -> 0.00f
        }

        val totalFraction = (baseFraction + dragFraction + styleFraction + refreshFraction + formFraction + tierFraction + diagFraction)
            .coerceIn(0.06f, 1.35f)
        return (anchorBase * totalFraction).roundToInt()
    }

    /**
     * Core Engine 1 (Sensi -> DPI): Input General & Red Dot -> Matching DPI for that device.
     */
    fun computeDpiFromSensitivity(
        sensi: SensitivityValues,
        device: DeviceProfile?,
        scan: ScannedDeviceInfo,
        confirmedBaselineDp: Int?,
        playstyle: PlaystylePreset,
        questionnaire: PlayerQuestionnaire = PlayerQuestionnaire(),
    ): Int {
        if (device?.isAppleIos == true) return device.referenceDpiDp ?: 393

        val tablet = isTabletLike(device, scan)
        val anchorBase = confirmedBaselineDp
            ?: device?.referenceDpiDp
            ?: scan.currentSmallestWidthDp.coerceAtLeast(320)

        val clamped = sensi.clamped()
        val primaryAim = clamped.general * 0.62f + clamped.redDot * 0.38f

        // Lower in-game sensitivity inversely calls for a higher DPI scale ratio.
        val sensiScaleSlope = if (questionnaire.dpiPreference == DpiPreference.STOCK) {
            if (tablet) 0.55f else 0.45f
        } else {
            if (tablet) 2.1f else 2.5f
        }
        val sensiLift = ((172f - primaryAim) * sensiScaleSlope).roundToInt()
        val baseDelta = computeCalibratedDpiDelta(anchorBase, device, scan, playstyle, questionnaire)

        val rawTarget = anchorBase + baseDelta + sensiLift
        return rawTarget.coerceIn(MIN_DPI_INPUT, MAX_DPI_INPUT)
    }

    /**
     * Core Engine 2 (DPI -> Sensi): Input current DPI -> Responsive 0–200 Sensitivity Suite
     * with device-specific physical diagonal, refresh rate, touch-sampling, touch-slop, and scope harmonics.
     */
    fun computeSensitivityFromDpi(
        targetDpi: Int,
        device: DeviceProfile?,
        scan: ScannedDeviceInfo,
        confirmedBaselineDp: Int?,
        playstyle: PlaystylePreset,
        questionnaire: PlayerQuestionnaire = PlayerQuestionnaire(),
        isLiveTargetDevice: Boolean = device == null,
    ): SensitivityValues {
        val form = device?.formFactor ?: scan.inferredFormFactor
        val refreshHz = effectiveRefreshHz(device, scan)
        val diagInches = effectiveDiagonalInches(device, scan)
        val tier = effectiveChipsetTier(device, scan)
        val baseDpi = (confirmedBaselineDp ?: device?.referenceDpiDp ?: scan.currentSmallestWidthDp)
            .coerceAtLeast(320)

        val dpiRatio = (targetDpi.toFloat() / baseDpi.toFloat()).coerceIn(0.65f, 2.50f)

        val platformScale = when (form) {
            FormFactor.TABLET -> 0.89f
            FormFactor.FOLDABLE -> 0.94f
            FormFactor.GAMING_PHONE -> 0.98f
            FormFactor.PHONE -> 1.00f
        }
        val physicalDragFactor = computePhysicalDragFactor(diagInches)
        val aspectBoost = when {
            scan.aspectRatioNumeric >= 2.22f -> 1.03f
            scan.aspectRatioNumeric >= 2.12f -> 1.015f
            else -> 1.0f
        }
        val refreshDamping = computeRefreshDamping(refreshHz) *
            if (isLiveTargetDevice && scan.isVariableRefresh && refreshHz >= 120f) 0.99f else 1.0f
        val touchDamping = computeTouchSamplingDamping(device)
        val touchSlopLift = computeTouchSlopBreakaway(scan, isLiveTargetDevice)

        // Gentle inverse power curve preserves crisp upward drag snap as DPI increases.
        val dpiCompensation = Math.pow(dpiRatio.toDouble(), -0.18).toFloat().coerceIn(0.84f, 1.18f)

        val dragMult = when (questionnaire.dragStyle) {
            DragStyle.STRAIGHT_DRAG -> 1.015f
            DragStyle.ROTATION_DRAG -> 1.05f
            DragStyle.DOWN_UP_DRAG -> 1.06f
            DragStyle.J_DRAG -> 1.045f
            DragStyle.V_SHAPE_DRAG -> 1.068f
            DragStyle.ONE_TAP_FLICK_DRAG -> 1.082f
            DragStyle.MOVING_STRAFE_DRAG -> 1.032f
            DragStyle.JUMP_DRAG -> 1.055f
            DragStyle.SIT_UP_DRAG -> 0.992f
        }
        val prefBoost = when (questionnaire.dpiPreference) {
            DpiPreference.STOCK -> 1.04f // Slightly higher in-game sensi compensates stock DPI
            DpiPreference.MODERATED -> 1.00f
        }
        val tierCompensation = when (tier) {
            ChipsetTier.ENTRY -> 1.03f
            ChipsetTier.MID -> 1.005f
            ChipsetTier.UPPER_MID -> 0.995f
            ChipsetTier.FLAGSHIP -> 0.985f
        }
        val thermalStability = if (isLiveTargetDevice && scan.thermalElevated) 0.985f else 1.0f
        val powerSaveCompensation = if (isLiveTargetDevice && scan.isPowerSaveMode) 1.015f else 1.0f
        val pointerFactor = if (isLiveTargetDevice && scan.pointerSpeed != 0) {
            (1f - scan.pointerSpeed * 0.008f).coerceIn(0.94f, 1.06f)
        } else 1.0f
        val iosBoost = if (device?.isAppleIos == true) 1.06f else 1.0f

        val finalMult = (
            platformScale *
                physicalDragFactor *
                aspectBoost *
                refreshDamping *
                touchDamping *
                touchSlopLift *
                dpiCompensation *
                dragMult *
                prefBoost *
                tierCompensation *
                thermalStability *
                powerSaveCompensation *
                pointerFactor *
                iosBoost
            ).coerceIn(0.72f, 1.32f)

        // Optical harmonic scope curves per combat style
        val baseSensi = when (questionnaire.combatStyle) {
            // CS & BR Ranked: rock-steady recoil control & consistent mid/long-range tracking
            CombatStyle.RANKED -> SensitivityValues(
                general = (178f * finalMult).roundToInt(),
                redDot = (162f * finalMult).roundToInt(),
                scope2x = (144f * finalMult).roundToInt(),
                scope4x = (128f * finalMult).roundToInt(),
                sniper = (92f * finalMult).roundToInt(),
                freeLook = (132f * finalMult).roundToInt(),
            )
            // CS & BR Average OneTap: controlled aim + clean upward drag breakaway
            CombatStyle.AVERAGE_ONETAP -> SensitivityValues(
                general = (189f * finalMult).roundToInt(),
                redDot = (175f * finalMult).roundToInt(),
                scope2x = (152f * finalMult).roundToInt(),
                scope4x = (130f * finalMult).roundToInt(),
                sniper = (88f * finalMult).roundToInt(),
                freeLook = (144f * finalMult).roundToInt(),
            )
            // Custom Room PvP: crisp high-speed flick & one-tap drag tuning
            CombatStyle.PVP -> SensitivityValues(
                general = (199f * finalMult).roundToInt(),
                redDot = (187f * finalMult).roundToInt(),
                scope2x = (162f * finalMult).roundToInt(),
                scope4x = (136f * finalMult).roundToInt(),
                sniper = (82f * finalMult).roundToInt(),
                freeLook = (158f * finalMult).roundToInt(),
            )
        }

        // Per-drag-style optical channel micro-tuning tailored to each drag trajectory
        val shaped = when (questionnaire.dragStyle) {
            DragStyle.STRAIGHT_DRAG -> baseSensi.copy(
                redDot = baseSensi.redDot + 2,
            )
            DragStyle.ROTATION_DRAG -> baseSensi.copy(
                general = baseSensi.general + 2,
                redDot = baseSensi.redDot + 4,
            )
            DragStyle.DOWN_UP_DRAG -> baseSensi.copy(
                redDot = baseSensi.redDot + 5,
                scope2x = baseSensi.scope2x + 2,
            )
            DragStyle.J_DRAG -> baseSensi.copy(
                redDot = baseSensi.redDot + 3,
                freeLook = baseSensi.freeLook + 2,
            )
            DragStyle.V_SHAPE_DRAG -> baseSensi.copy(
                general = baseSensi.general + 4,
                redDot = baseSensi.redDot + 3,
            )
            DragStyle.ONE_TAP_FLICK_DRAG -> baseSensi.copy(
                general = baseSensi.general + 5,
                redDot = baseSensi.redDot + 6,
                freeLook = baseSensi.freeLook + 4,
            )
            DragStyle.MOVING_STRAFE_DRAG -> baseSensi.copy(
                general = baseSensi.general + 3,
                scope2x = baseSensi.scope2x + 3,
                freeLook = baseSensi.freeLook + 4,
            )
            DragStyle.JUMP_DRAG -> baseSensi.copy(
                general = baseSensi.general + 4,
                redDot = baseSensi.redDot + 4,
            )
            DragStyle.SIT_UP_DRAG -> baseSensi.copy(
                redDot = baseSensi.redDot + 3,
                scope2x = baseSensi.scope2x + 4,
                scope4x = baseSensi.scope4x + 3,
            )
        }
        return shaped.clamped()
    }

    /**
     * Core Engine 3 (Master Config / Playstyle Bundle):
     * Derives calibrated DPI + 6-channel Sensitivity directly from the 3-question profile
     * and silent background hardware analysis.
     */
    fun generatePlaystyleBundle(
        device: DeviceProfile?,
        scan: ScannedDeviceInfo,
        confirmedBaselineDp: Int?,
        playstyle: PlaystylePreset,
        questionnaire: PlayerQuestionnaire = PlayerQuestionnaire(),
        isLiveTargetDevice: Boolean = device == null,
    ): Pair<Int, SensitivityValues> {
        if (device?.isAppleIos == true) {
            val fixedDpi = device.referenceDpiDp ?: 393
            val sensi = computeSensitivityFromDpi(
                targetDpi = fixedDpi,
                device = device,
                scan = scan,
                confirmedBaselineDp = confirmedBaselineDp,
                playstyle = playstyle,
                questionnaire = questionnaire,
                isLiveTargetDevice = false,
            )
            return fixedDpi to sensi
        }

        val anchorBase = confirmedBaselineDp
            ?: device?.referenceDpiDp
            ?: scan.currentSmallestWidthDp.coerceAtLeast(320)

        val dpiDelta = computeCalibratedDpiDelta(anchorBase, device, scan, playstyle, questionnaire)
        val targetDpi = (anchorBase + dpiDelta).coerceIn(MIN_DPI_INPUT, MAX_DPI_INPUT)

        val sensi = computeSensitivityFromDpi(
            targetDpi = targetDpi,
            device = device,
            scan = scan,
            confirmedBaselineDp = confirmedBaselineDp,
            playstyle = playstyle,
            questionnaire = questionnaire,
            isLiveTargetDevice = isLiveTargetDevice,
        )
        return targetDpi to sensi
    }

    /**
     * Legacy helper delegating directly to the Master Config generator.
     */
    fun computeCombinedOutputs(
        inputTargetDpi: Int,
        inputSensitivities: SensitivityValues,
        device: DeviceProfile?,
        scan: ScannedDeviceInfo,
        confirmedBaselineDp: Int?,
        playstyle: PlaystylePreset,
        questionnaire: PlayerQuestionnaire = PlayerQuestionnaire(),
    ): Pair<Int, SensitivityValues> = generatePlaystyleBundle(
        device = device,
        scan = scan,
        confirmedBaselineDp = confirmedBaselineDp,
        playstyle = playstyle,
        questionnaire = questionnaire,
    )

    /**
     * Fire Button & Drag Comfort Advisor calibrated to screen diagonal, touch slop,
     * HUD grip style, combat style, and resolved General sensitivity.
     */
    fun computeFireButtonAdvice(
        hudLayout: HudLayout,
        device: DeviceProfile?,
        scan: ScannedDeviceInfo,
        playstyle: PlaystylePreset,
        targetDpi: Int,
        sensitivities: SensitivityValues,
        questionnaire: PlayerQuestionnaire = PlayerQuestionnaire(),
        isLiveTargetDevice: Boolean = device == null,
    ): FireButtonAdvice {
        val tablet = hudLayout == HudLayout.TABLET_LANDSCAPE || isTabletLike(device, scan)
        val diagInches = effectiveDiagonalInches(device, scan)

        val basePercent = when (hudLayout) {
            HudLayout.THUMB -> 50
            HudLayout.THREE_FINGER -> 46
            HudLayout.FOUR_FINGER -> 42
            HudLayout.TABLET_LANDSCAPE -> 56
        }
        val combatDelta = when (questionnaire.combatStyle) {
            CombatStyle.RANKED -> 3
            CombatStyle.AVERAGE_ONETAP -> -4
            CombatStyle.PVP -> -8
        }
        val dragDelta = when (questionnaire.dragStyle) {
            DragStyle.STRAIGHT_DRAG -> -1
            DragStyle.ROTATION_DRAG -> -3
            DragStyle.DOWN_UP_DRAG -> -2
            DragStyle.J_DRAG -> -3
            DragStyle.V_SHAPE_DRAG -> -4
            DragStyle.ONE_TAP_FLICK_DRAG -> -5
            DragStyle.MOVING_STRAFE_DRAG -> 1
            DragStyle.JUMP_DRAG -> -2
            DragStyle.SIT_UP_DRAG -> 2
        }
        val sensiDelta = when {
            sensitivities.general >= 180 -> -2
            sensitivities.general <= 135 -> 2
            else -> 0
        }
        val screenSizeDelta = when {
            tablet && diagInches >= 11.5f -> 2
            !tablet && diagInches <= 6.1f -> -2
            !tablet && diagInches >= 6.8f -> 2
            else -> 0
        }
        val slopDelta = if (isLiveTargetDevice && scan.touchSlopDp >= 10f) -1 else 0

        val minAllowed = if (tablet) 46 else 38
        val maxAllowed = if (tablet) 72 else 66
        val recommendedPct = (basePercent + combatDelta + dragDelta + sensiDelta + screenSizeDelta + slopDelta)
            .coerceIn(minAllowed, maxAllowed)
        val rangeLow = (recommendedPct - 4).coerceAtLeast(minAllowed)
        val rangeHigh = (recommendedPct + 4).coerceAtMost(maxAllowed)
        val rangeLabel = "${rangeLow}%–${rangeHigh}%"

        val scaleBase = if (tablet) 118f else 92f
        val approxDp = (scaleBase * (recommendedPct / 100f)).roundToInt().coerceIn(36, 92)

        val (dragFeelLabel, dragFeelNote) = when (questionnaire.dragStyle) {
            DragStyle.STRAIGHT_DRAG -> "Straight Pull" to "Clean vertical lane above the button for steady upward drags."
            DragStyle.ROTATION_DRAG -> "Rotation Arc" to "Compact button clears extra side space for curved upward drags."
            DragStyle.DOWN_UP_DRAG -> "Down-Up Reversal" to "Keep open room below and above for quick dip-and-snap pulls."
            DragStyle.J_DRAG -> "J-Hook Whip" to "Tight size gives smooth side-dip to vertical hook control."
            DragStyle.V_SHAPE_DRAG -> "V-Sweep" to "Small target keeps close-range V-sweeps crisp and fast."
            DragStyle.ONE_TAP_FLICK_DRAG -> "Instant Flick" to "Compact button supports snappy flick timing and fast resets."
            DragStyle.MOVING_STRAFE_DRAG -> "Strafe Tracking" to "Balanced size stays reliable while strafing left or right."
            DragStyle.JUMP_DRAG -> "Jump Shot" to "Snappy size helps catch upward pitch cleanly on jump shots."
            DragStyle.SIT_UP_DRAG -> "Sit-Up Combo" to "Slightly firmer target anchors quick crouch-stand-fire rhythms."
        }

        val placementTip = when (hudLayout) {
            HudLayout.THUMB -> "Keep the fire button low-right with open vertical lane above for smooth upward drag."
            HudLayout.THREE_FINGER -> "Place slightly lower so your claw finger clears the pull lane."
            HudLayout.FOUR_FINGER -> "Keep gloo/grenade icons clear of your upward thumb path."
            HudLayout.TABLET_LANDSCAPE -> "Place 20–30 dp in from the right edge for relaxed landscape drags."
        }

        val touchNote = when {
            device?.touchSamplingHz != null && device.touchSamplingVerified ->
                "High-speed ${device.touchSamplingHz} Hz touch sampling supports crisp initial contact."
            device?.touchSamplingHz != null ->
                "Fast touch response class—keep screen clean for smooth glide."
            else ->
                "Clean dry glass and Game Mode help keep drag feel consistent."
        }

        return FireButtonAdvice(
            hudLayout = hudLayout,
            recommendedSizePercent = recommendedPct,
            recommendedSizeDp = approxDp,
            sizeRangePercent = rangeLabel,
            dragFeelLabel = dragFeelLabel,
            dragFeelNote = dragFeelNote,
            placementTip = placementTip,
            touchResponseNote = touchNote,
            legitimateNote = FIRE_BUTTON_LEGITIMATE_NOTE,
        )
    }

    /**
     * Logger Buffer Advisor strictly limited to: OFF, 64K, 256K, 1M, 4M, 8M (or Auto (iOS) on Apple).
     * Silently adapts to RAM capacity, RAM pressure, thermal headroom, chipset tier, and combat style.
     */
    fun computeLogBufferAdvice(
        sensi: SensitivityValues,
        targetDpi: Int,
        device: DeviceProfile?,
        scan: ScannedDeviceInfo,
        isLiveTargetDevice: Boolean,
        playstyle: PlaystylePreset,
        questionnaire: PlayerQuestionnaire = PlayerQuestionnaire(),
    ): LogBufferAdvice {
        val ramGb = when {
            isLiveTargetDevice && scan.totalRamGbApprox > 0.5f -> scan.totalRamGbApprox
            device != null -> device.ramTiersGb.firstOrNull()?.toFloat() ?: 6f
            else -> scan.totalRamGbApprox.takeIf { it > 0.5f } ?: 6f
        }
        val tier = effectiveChipsetTier(device, scan)
        val highRamPressure = isLiveTargetDevice && (scan.lowMemory || scan.ramPressureRatio >= 0.86f)
        val thermalTight = isLiveTargetDevice && scan.thermalElevated
        val powerSave = isLiveTargetDevice && scan.isPowerSaveMode

        val defaultSizeLabel = device?.defaultLogBuffer ?: "256K–1M"
        val currentSizeLabel = if (isLiveTargetDevice) {
            when (scan.logBufferStatus) {
                LogBufferStatus.READ_OK -> scan.logBufferCurrentRaw ?: "Unknown"
                LogBufferStatus.RESTRICTED_BY_OEM -> "Locked by OS"
                LogBufferStatus.NOT_AVAILABLE -> "Unavailable"
            }
        } else {
            "Profile preview"
        }

        if (device?.isAppleIos == true) {
            return LogBufferAdvice(
                recommendedSize = "Auto (iOS)",
                defaultSize = "iOS Managed",
                currentSize = "Auto",
                reason = "iPhone and iPad manage system buffers automatically.",
                stabilityNote = "Use Game Mode and the Touch Multiplier for smooth feel.",
                adbCaveat = "Android-only setting.",
                adbReadCommand = "# Not applicable on iOS / iPadOS",
                adbSetCommand = "# Not applicable on iOS / iPadOS",
            )
        }

        // Allowed Android logger buffer values strictly: OFF, 64K, 256K, 1M, 4M, 8M
        val recommended = when {
            scan.lowMemory || ramGb <= 2.5f -> "OFF"
            highRamPressure && ramGb <= 4.5f -> "64K"
            (thermalTight || powerSave) && ramGb <= 6.5f -> "256K"
            powerSave -> "1M"
            ramGb <= 3.5f && questionnaire.dpiPreference == DpiPreference.STOCK -> "64K"
            ramGb <= 4.5f && questionnaire.combatStyle == CombatStyle.RANKED -> "256K"
            ramGb <= 4.5f -> "1M"
            questionnaire.combatStyle == CombatStyle.PVP && ramGb >= 7.5f && tier != ChipsetTier.ENTRY && !thermalTight -> "8M"
            questionnaire.combatStyle == CombatStyle.PVP -> "4M"
            questionnaire.combatStyle == CombatStyle.AVERAGE_ONETAP && ramGb >= 11.5f && tier == ChipsetTier.FLAGSHIP && !thermalTight -> "8M"
            questionnaire.combatStyle == CombatStyle.AVERAGE_ONETAP && ramGb >= 5.5f -> "4M"
            questionnaire.dpiPreference == DpiPreference.MODERATED && ramGb >= 7.5f && !thermalTight -> "4M"
            else -> "1M"
        }

        val reason = when (recommended) {
            "OFF" -> "Lightest footprint with zero extra logging overhead."
            "64K" -> "Minimal 64K buffer for lean-memory stability."
            "256K" -> "Compact 256K buffer suited for steady Ranked sessions."
            "1M" -> "Balanced 1M buffer for smooth everyday matches."
            "8M" -> "High-capacity 8M buffer tuned for fast PvP/OneTap sessions."
            else -> "Balanced 4M buffer for steady drag sessions."
        }

        val stabilityNote = "Some phone brands lock Logger buffer size or reset it after reboot."
        val oemNote = device?.logBufferBehavior
            ?: "Android devices may lock Logger buffer size without ADB."

        return LogBufferAdvice(
            recommendedSize = recommended,
            defaultSize = defaultSizeLabel,
            currentSize = currentSizeLabel,
            reason = reason,
            stabilityNote = stabilityNote,
            adbCaveat = oemNote,
            adbReadCommand = "adb shell getprop persist.logd.size",
            adbSetCommand = if (recommended == "OFF") {
                "adb shell setprop persist.logd.size off"
            } else {
                "adb shell setprop persist.logd.size $recommended"
            },
        )
    }

    fun buildReport(
        mode: CalcMode,
        playstyle: PlaystylePreset,
        device: DeviceProfile?,
        scan: ScannedDeviceInfo,
        isLiveTargetDevice: Boolean,
        confirmedBaselineDp: Int?,
        inputTargetDpi: Int,
        inputSensitivities: SensitivityValues,
        hudLayout: HudLayout = defaultHudLayout(device, scan),
        isCombinedOverride: Boolean = false,
        questionnaire: PlayerQuestionnaire = PlayerQuestionnaire(),
    ): TuningReport {
        val (safeMin, safeMax) = getEffectiveSafeBounds(device, scan, confirmedBaselineDp)
        val isApple = device?.isAppleIos == true
        val tablet = isTabletLike(device, scan)
        val refreshHz = effectiveRefreshHz(device, scan)

        val resolvedDpi: Int
        val resolvedSensi: SensitivityValues
        val reportIsOverride = mode == CalcMode.COMBINED_TO_BUFFER && isCombinedOverride
        when (mode) {
            CalcMode.SENSITIVITY_TO_DPI_BUFFER -> {
                resolvedSensi = inputSensitivities.clamped()
                resolvedDpi = computeDpiFromSensitivity(resolvedSensi, device, scan, confirmedBaselineDp, playstyle, questionnaire)
            }
            CalcMode.DPI_TO_SENSITIVITY_BUFFER -> {
                resolvedDpi = inputTargetDpi.coerceIn(MIN_DPI_INPUT, MAX_DPI_INPUT)
                resolvedSensi = computeSensitivityFromDpi(
                    targetDpi = resolvedDpi,
                    device = device,
                    scan = scan,
                    confirmedBaselineDp = confirmedBaselineDp,
                    playstyle = playstyle,
                    questionnaire = questionnaire,
                    isLiveTargetDevice = isLiveTargetDevice,
                )
            }
            CalcMode.COMBINED_TO_BUFFER -> {
                if (isCombinedOverride) {
                    resolvedDpi = if (device != null && device.isAppleIos) {
                        device.referenceDpiDp ?: 393
                    } else {
                        inputTargetDpi.coerceIn(MIN_DPI_INPUT, MAX_DPI_INPUT)
                    }
                    resolvedSensi = inputSensitivities.clamped()
                } else {
                    val (bundleDpi, bundleSensi) = generatePlaystyleBundle(
                        device = device,
                        scan = scan,
                        confirmedBaselineDp = confirmedBaselineDp,
                        playstyle = playstyle,
                        questionnaire = questionnaire,
                        isLiveTargetDevice = isLiveTargetDevice,
                    )
                    resolvedDpi = bundleDpi
                    resolvedSensi = bundleSensi
                }
            }
        }

        val iosMult = if (isApple) {
            computeIosTouchMultiplier(tablet, resolvedSensi, questionnaire, refreshHz)
        } else null

        val (riskLevel, riskMsg) = evaluateRisk(resolvedDpi, safeMin, safeMax, isApple)
        val bufferAdvice = computeLogBufferAdvice(
            sensi = resolvedSensi,
            targetDpi = resolvedDpi,
            device = device,
            scan = scan,
            isLiveTargetDevice = isLiveTargetDevice,
            playstyle = playstyle,
            questionnaire = questionnaire,
        )
        val fireAdvice = computeFireButtonAdvice(
            hudLayout = hudLayout,
            device = device,
            scan = scan,
            playstyle = playstyle,
            targetDpi = resolvedDpi,
            sensitivities = resolvedSensi,
            questionnaire = questionnaire,
            isLiveTargetDevice = isLiveTargetDevice,
        )

        val platformLabel = when {
            isApple && tablet -> "iPad"
            isApple -> "iPhone"
            tablet -> "Android Tablet"
            else -> "Android Phone"
        }

        val refDpi = confirmedBaselineDp ?: device?.referenceDpiDp
        val refDisplay = when {
            isApple -> "Touch Multiplier ${String.format("%.2f", iosMult ?: 1.2f)}x"
            confirmedBaselineDp != null -> "${confirmedBaselineDp} dp"
            device?.id == "sam_tab_a9p_5g" -> "742 dp (Tablet landscape)"
            device?.referenceDpiDp != null -> "${device.referenceDpiDp} dp"
            else -> "Auto-calibrated"
        }

        val modelTitle = when {
            device != null && !isLiveTargetDevice -> device.displayName
            device != null -> device.displayName
            else -> scan.resolvedDeviceName
        }

        val currentDpiDisplay = if (isApple) {
            "Touch Multiplier ${String.format("%.2f", iosMult ?: 1.2f)}x"
        } else {
            "${resolvedDpi} dp (${questionnaire.dpiPreference.label})"
        }

        val steps = if (isApple) {
            listOf(
                "Enter General, Red Dot, 2x, and 4x values inside your game Settings > Sensitivity.",
                "Set Fire Button size to ${fireAdvice.recommendedSizePercent}% (${fireAdvice.sizeRangePercent}).",
                "Enable Game Mode and practice smooth upward drags in Training Ground.",
            )
        } else {
            listOf(
                "In Developer Options > Smallest width, enter ${resolvedDpi} dp (note your starting value first).",
                "Enter General, Red Dot, 2x, and 4x sensitivity inside your game settings.",
                "Set Fire Button to ${fireAdvice.recommendedSizePercent}% (${fireAdvice.sizeRangePercent}).",
                "Optional: Set Logger buffer size to ${bufferAdvice.recommendedSize} if your phone supports it.",
            )
        }

        return TuningReport(
            mode = mode,
            playstyle = playstyle,
            playstyleProfileLabel = questionnaire.profileTitle,
            sourceLabel = if (device != null && !isLiveTargetDevice) "Selected Profile" else "Auto-Tuned",
            matchedDevice = device,
            isPhysicsFallback = device == null,
            deviceSummaryModel = modelTitle,
            refreshRateSummary = platformLabel,
            currentDpiDp = if (isLiveTargetDevice) scan.currentSmallestWidthDp else (refDpi ?: scan.currentSmallestWidthDp),
            currentDpiLabel = currentDpiDisplay,
            referenceDpiDp = refDpi,
            referenceDpiDisplay = refDisplay,
            referenceDpiConfirmedByUser = confirmedBaselineDp != null,
            recommendedDpiDp = resolvedDpi,
            iosTouchMultiplier = iosMult,
            safeDpiMin = safeMin,
            safeDpiMax = safeMax,
            dpiRiskLevel = riskLevel,
            riskWarningMessage = riskMsg,
            sensitivities = resolvedSensi,
            logBufferAdvice = bufferAdvice,
            fireButtonAdvice = fireAdvice,
            stabilityNote = bufferAdvice.stabilityNote,
            isCustomOverride = reportIsOverride,
            setupSteps = steps,
            disclaimer = DEFAULT_DISCLAIMER,
        )
    }

    private fun defaultHudLayout(device: DeviceProfile?, scan: ScannedDeviceInfo): HudLayout {
        val form = device?.formFactor ?: scan.inferredFormFactor
        return if (form == FormFactor.TABLET || scan.currentSmallestWidthDp >= 600) {
            HudLayout.TABLET_LANDSCAPE
        } else {
            HudLayout.THUMB
        }
    }

    fun formatReportAsPlainText(report: TuningReport): String = buildString {
        appendLine("RZ SENSI V4 (v1.0.1) — MASTER CONFIG")
        appendLine("Profile: ${report.playstyleProfileLabel} | Mode: ${report.mode.title}")
        appendLine("======================================")
        appendLine("1. PROFILE")
        appendLine("• Device: ${report.deviceSummaryModel}")
        appendLine("• Platform: ${report.refreshRateSummary}")
        if (report.iosTouchMultiplier != null) {
            appendLine("• Touch Multiplier: ${String.format("%.2f", report.iosTouchMultiplier)}x")
        } else {
            appendLine("• Target DPI: ${report.recommendedDpiDp} dp (${report.dpiRiskLevel.label})")
        }
        appendLine("• Log Buffer: ${report.logBufferAdvice.recommendedSize}")
        appendLine()
        appendLine("2. SENSITIVITY SUITE (0–200)")
        appendLine("• General:   ${report.sensitivities.general}")
        appendLine("• Red Dot:   ${report.sensitivities.redDot}")
        appendLine("• 2x Scope:  ${report.sensitivities.scope2x}")
        appendLine("• 4x Scope:  ${report.sensitivities.scope4x}")
        appendLine("• Sniper:    ${report.sensitivities.sniper}")
        appendLine("• Free Look: ${report.sensitivities.freeLook}")
        appendLine()
        appendLine("3. FIRE BUTTON (${report.fireButtonAdvice.hudLayout.label})")
        appendLine("• Size: ${report.fireButtonAdvice.recommendedSizePercent}% (${report.fireButtonAdvice.sizeRangePercent})")
        appendLine("• Feel: ${report.fireButtonAdvice.dragFeelLabel} — ${report.fireButtonAdvice.dragFeelNote}")
        appendLine()
        appendLine("4. SETUP")
        report.setupSteps.forEachIndexed { idx, step ->
            appendLine("${idx + 1}. $step")
        }
        appendLine()
        appendLine("FAIR PLAY: ${report.disclaimer}")
    }
}
