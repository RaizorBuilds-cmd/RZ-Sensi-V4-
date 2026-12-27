package com.example.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.model.ChipsetTier
import com.example.model.ScannedDeviceInfo
import com.example.ui.theme.CryoCyan

/**
 * Silent device-capability motion profile.
 * Automatically shifts to lightweight GPU-only opacity/slide fallbacks on low-RAM,
 * entry-chipset, 60 Hz, Battery Saver, or reduced-motion devices.
 */
data class RzMotionProfile(
    val isLiteMode: Boolean = false,
    val animationsEnabled: Boolean = true,
    val supportsTransitionBlur: Boolean = false,
    val pressDurationMs: Int = 110,
    val switchDurationMs: Int = 190,
    val rollDurationMs: Int = 220,
    val pulseDurationMs: Int = 260,
    val allowDropGlow: Boolean = true,
)

val LocalRzMotionProfile = staticCompositionLocalOf { RzMotionProfile() }

fun computeMotionProfile(scan: ScannedDeviceInfo?): RzMotionProfile {
    if (scan == null) {
        return RzMotionProfile(
            isLiteMode = true,
            animationsEnabled = true,
            supportsTransitionBlur = false,
            pressDurationMs = 95,
            switchDurationMs = 150,
            rollDurationMs = 150,
            pulseDurationMs = 180,
            allowDropGlow = false,
        )
    }

    val reducedMotion = scan.animatorScale <= 0.01f
    val ramGb = scan.totalRamGbApprox
    val lowRam = scan.lowMemory || (ramGb in 0.5f..4.2f) || scan.ramPressureRatio >= 0.90f
    val lowRefresh = maxOf(scan.maxSupportedRefreshRateHz, scan.activeRefreshRateHz) <= 62f
    val isLite = reducedMotion || lowRam || scan.isPowerSaveMode || scan.chipsetTier == ChipsetTier.ENTRY || lowRefresh
    val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !isLite && !reducedMotion

    return RzMotionProfile(
        isLiteMode = isLite,
        animationsEnabled = !reducedMotion,
        supportsTransitionBlur = supportsBlur,
        pressDurationMs = if (reducedMotion) 0 else if (isLite) 90 else 110,
        switchDurationMs = if (reducedMotion) 0 else if (isLite) 140 else 190,
        rollDurationMs = if (reducedMotion) 0 else if (isLite) 120 else 220,
        pulseDurationMs = if (reducedMotion) 0 else if (isLite) 170 else 260,
        allowDropGlow = !isLite && !reducedMotion,
    )
}

@Composable
fun rememberAnimatedInt(targetValue: Int): Int {
    val profile = LocalRzMotionProfile.current
    if (!profile.animationsEnabled || profile.rollDurationMs <= 0) return targetValue
    val animated by animateIntAsState(
        targetValue = targetValue,
        animationSpec = tween(durationMillis = profile.rollDurationMs, easing = FastOutSlowInEasing),
        label = "rz_roll_int",
    )
    return animated
}

@Composable
fun rememberAnimatedFloat(targetValue: Float): Float {
    val profile = LocalRzMotionProfile.current
    if (!profile.animationsEnabled || profile.rollDurationMs <= 0) return targetValue
    val animated by animateFloatAsState(
        targetValue = targetValue,
        animationSpec = tween(durationMillis = profile.rollDurationMs, easing = FastOutSlowInEasing),
        label = "rz_roll_float",
    )
    return animated
}

/**
 * Crisp non-blocking press feedback: scales down slightly (~0.97) with a short neon border flash.
 * Uses pure GPU graphicsLayer and never swallows touch events.
 */
fun Modifier.rzPressFeedback(
    interactionSource: MutableInteractionSource,
    flashColor: Color = CryoCyan,
    shape: Shape = RoundedCornerShape(14.dp),
): Modifier = composed {
    val profile = LocalRzMotionProfile.current
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && profile.animationsEnabled) 0.97f else 1f,
        animationSpec = tween(durationMillis = profile.pressDurationMs.coerceAtLeast(1), easing = FastOutSlowInEasing),
        label = "rz_press_scale",
    )
    val flashAlpha by animateFloatAsState(
        targetValue = if (pressed && profile.animationsEnabled) 0.72f else 0f,
        animationSpec = tween(durationMillis = profile.pressDurationMs.coerceAtLeast(1), easing = FastOutSlowInEasing),
        label = "rz_press_flash",
    )
    val cornerRadius = if (shape == MaterialTheme.shapes.large) 20.dp else 14.dp

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .drawWithContent {
            drawContent()
            if (flashAlpha > 0.01f) {
                val r = cornerRadius.toPx()
                drawRoundRect(
                    color = flashColor.copy(alpha = flashAlpha),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }
        }
}

/**
 * Short subtle border shimmer pulse when output metrics recalculate.
 * Pure alpha animation—zero layout changes, zero particle bloat.
 */
fun Modifier.rzPulseBorder(
    triggerKey: Any?,
    accentColor: Color = CryoCyan,
    cornerRadiusDp: Float = 20f,
): Modifier = composed {
    val profile = LocalRzMotionProfile.current
    val pulse = remember { Animatable(0f) }

    LaunchedEffect(triggerKey) {
        if (triggerKey == null || !profile.animationsEnabled || profile.pulseDurationMs <= 0) return@LaunchedEffect
        pulse.snapTo(0.85f)
        pulse.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = profile.pulseDurationMs, easing = FastOutSlowInEasing),
        )
    }

    this.drawWithContent {
        drawContent()
        val alpha = pulse.value
        if (alpha > 0.01f) {
            val r = cornerRadiusDp.dp.toPx()
            drawRoundRect(
                color = accentColor.copy(alpha = alpha * 0.65f),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(width = (1.5f + alpha * 1.2f).dp.toPx()),
            )
        }
    }
}

/**
 * Directional section switcher with very subtle transient motion blur (API 31+ non-lite only),
 * settling cleanly to sharp 0px blur at rest. Automatically uses fast GPU fade+slide on low-end devices.
 */
@Composable
fun <T> RzSectionTransition(
    targetState: T,
    orderIndex: (T) -> Int,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    val profile = LocalRzMotionProfile.current
    val blurRadius = remember { Animatable(0f) }

    LaunchedEffect(targetState) {
        if (profile.supportsTransitionBlur) {
            blurRadius.snapTo(6f)
            blurRadius.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = profile.switchDurationMs, easing = FastOutSlowInEasing),
            )
        } else {
            blurRadius.snapTo(0f)
        }
    }

    AnimatedContent(
        targetState = targetState,
        modifier = modifier.graphicsLayer {
            val b = blurRadius.value
            renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && profile.supportsTransitionBlur && b > 0.35f) {
                RenderEffect.createBlurEffect(b, b * 0.25f, Shader.TileMode.CLAMP).asComposeRenderEffect()
            } else {
                null
            }
        },
        transitionSpec = {
            if (!profile.animationsEnabled || profile.switchDurationMs <= 0) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else {
                val forward = orderIndex(targetState) >= orderIndex(initialState)
                val shiftPx = if (profile.isLiteMode) 18 else 32
                val dur = profile.switchDurationMs
                (slideInHorizontally(tween(dur, easing = FastOutSlowInEasing)) { if (forward) shiftPx else -shiftPx } +
                    fadeIn(tween(dur, easing = FastOutSlowInEasing))) togetherWith
                    (slideOutHorizontally(tween(dur, easing = FastOutSlowInEasing)) { if (forward) -shiftPx else shiftPx } +
                        fadeOut(tween((dur * 0.8f).toInt().coerceAtLeast(1), easing = FastOutSlowInEasing)))
            }
        },
        label = "rz_section_transition",
    ) { state ->
        content(state)
    }
}
