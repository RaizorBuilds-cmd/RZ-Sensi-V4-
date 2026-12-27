package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CenterFocusWeak
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CrosshairConfig
import com.example.model.CrosshairPreset
import com.example.ui.MainUiState
import com.example.ui.components.RzMetallicCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberContainer
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.ChromeBorderSubtle
import com.example.ui.theme.CryoCyan
import com.example.ui.theme.CryoCyanContainer
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SafeMint
import com.example.ui.theme.SafeMintContainer
import com.example.ui.theme.SteelSurfaceHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private val crosshairSwatches = listOf(
    0xFF63D2FFL to "Ice Cyan",
    0xFF4BE3A6L to "Laser Mint",
    0xFFFFFFFFL to "Pure White",
    0xFFFF5252L to "Neon Red",
    0xFFFFC145L to "Amber Gold",
    0xFFFF5CE1L to "Magenta",
)

@Composable
fun CrosshairScreen(
    state: MainUiState,
    onUpdateCrosshair: ((CrosshairConfig) -> CrosshairConfig) -> Unit,
    onResetOffset: () -> Unit,
    onRefreshPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cfg = state.crosshair
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "FLOATING CROSSHAIR",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                )
                Text(
                    text = "Visual aim-aid overlay only — does not modify game files or perform automation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }

        // Permission & Master Toggle Card
        item {
            RzMetallicCard(highlightAccent = cfg.enabled && state.hasOverlayPermission) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = if (state.hasOverlayPermission) SafeMint else CautionAmber,
                            modifier = Modifier.size(22.dp),
                        )
                        Column {
                            Text("SYSTEM OVERLAY", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            Text(
                                text = if (state.hasOverlayPermission) "Display-over-apps permission granted" else "Permission needed to draw over games",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                    Switch(
                        checked = cfg.enabled && state.hasOverlayPermission,
                        onCheckedChange = { wantEnable ->
                            if (wantEnable && !state.hasOverlayPermission) {
                                openOverlaySettings(context)
                            } else {
                                onUpdateCrosshair { it.copy(enabled = wantEnable, hidden = false) }
                            }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = ObsidianVoid, checkedTrackColor = CryoCyan),
                        modifier = Modifier.testTag("crosshair_master_switch"),
                    )
                }

                if (!state.hasOverlayPermission) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { openOverlaySettings(context) },
                            colors = ButtonDefaults.buttonColors(containerColor = CryoCyan, contentColor = MaterialTheme.colorScheme.onPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("crosshair_grant_permission_button"),
                        ) {
                            Text("Grant Overlay Permission", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(onClick = onRefreshPermission) {
                            Text("Check")
                        }
                    }
                } else {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onUpdateCrosshair { it.copy(hidden = !it.hidden) } },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("crosshair_hide_button"),
                        ) {
                            Icon(
                                imageVector = if (cfg.hidden) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (cfg.hidden) "Show" else "Hide")
                        }
                        OutlinedButton(
                            onClick = { onUpdateCrosshair { it.copy(locked = !it.locked) } },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("crosshair_lock_button"),
                        ) {
                            Icon(
                                imageVector = if (cfg.locked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (cfg.locked) "Locked" else "Lock")
                        }
                    }
                }
            }
        }

        // Live Calibration Preview Canvas
        item {
            RzMetallicCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("LIVE CALIBRATION PREVIEW", style = MaterialTheme.typography.labelLarge, color = BrushedSilver)
                    StatusPill(
                        text = "X ${cfg.offsetXDp.toInt()} · Y ${cfg.offsetYDp.toInt()} dp",
                        backgroundColor = if (cfg.hidden) CautionAmberContainer else SafeMintContainer,
                        contentColor = if (cfg.hidden) CautionAmber else SafeMint,
                    )
                }
                Spacer(Modifier.height(10.dp))
                CrosshairPreviewCanvas(config = cfg)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Non-touchable overlay (zero input blocking).",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                    OutlinedButton(
                        onClick = onResetOffset,
                        enabled = !cfg.locked,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("crosshair_reset_offset_button"),
                    ) {
                        Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Center")
                    }
                }
            }
        }

        // Presets + Color Picker
        item {
            RzMetallicCard {
                Text("RETICLE PRESET", style = MaterialTheme.typography.labelLarge, color = BrushedSilver)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CrosshairPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = cfg.preset == preset,
                            onClick = { onUpdateCrosshair { it.copy(preset = preset) } },
                            enabled = !cfg.locked,
                            label = { Text(preset.label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CryoCyanContainer,
                                selectedLabelColor = CryoCyan,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text("COLOR", style = MaterialTheme.typography.labelLarge, color = BrushedSilver)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    crosshairSwatches.forEach { (argb, label) ->
                        val selected = cfg.colorArgb == argb
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(argb.toInt()))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) CryoCyan else ChromeBorder,
                                    shape = CircleShape,
                                )
                                .clickable(enabled = !cfg.locked) {
                                    onUpdateCrosshair { it.copy(colorArgb = argb) }
                                }
                                .testTag("crosshair_color_${label.lowercase().replace(" ", "_")}"),
                        )
                    }
                }
            }
        }

        // Size, Thickness, Opacity, X/Y Fine Offset Sliders
        item {
            RzMetallicCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CenterFocusWeak, contentDescription = null, tint = CryoCyan, modifier = Modifier.size(18.dp))
                        Text("DIMENSIONS & OFFSET", style = MaterialTheme.typography.labelLarge, color = BrushedSilver)
                    }
                    if (cfg.locked) StatusPill("LOCKED", CautionAmberContainer, CautionAmber)
                }
                Spacer(Modifier.height(10.dp))
                ParamSlider("Size", "${cfg.sizeDp.toInt()} dp", cfg.sizeDp, 10f..64f, !cfg.locked) { v ->
                    onUpdateCrosshair { it.copy(sizeDp = v) }
                }
                ParamSlider("Stroke Thickness", String.format("%.1f dp", cfg.strokeWidthDp), cfg.strokeWidthDp, 1.0f..6.0f, !cfg.locked) { v ->
                    onUpdateCrosshair { it.copy(strokeWidthDp = v) }
                }
                ParamSlider("Opacity", "${(cfg.opacity * 100).toInt()}%", cfg.opacity, 0.20f..1.0f, !cfg.locked) { v ->
                    onUpdateCrosshair { it.copy(opacity = v) }
                }
                ParamSlider("X Offset (Horizontal)", "${cfg.offsetXDp.toInt()} dp", cfg.offsetXDp, -80f..80f, !cfg.locked) { v ->
                    onUpdateCrosshair { it.copy(offsetXDp = v) }
                }
                ParamSlider("Y Offset (Vertical)", "${cfg.offsetYDp.toInt()} dp", cfg.offsetYDp, -80f..80f, !cfg.locked) { v ->
                    onUpdateCrosshair { it.copy(offsetYDp = v) }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tip: Use X/Y fine offsets to align centered iron sights on tablets (e.g., Galaxy Tab A9+ 5G) in landscape.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
            }
        }
    }
}

@Composable
private fun CrosshairPreviewCanvas(config: CrosshairConfig) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(
                Brush.verticalGradient(listOf(Color(0xFF101922), ObsidianVoid))
            )
            .border(1.dp, ChromeBorderSubtle, MaterialTheme.shapes.medium),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle tactical arena grid
            val step = 28.dp.toPx()
            val gridColor = ChromeBorderSubtle.copy(alpha = 0.55f)
            var x = 0f
            while (x <= size.width) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y <= size.height) {
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }

            // Reference center ticks
            val baseCx = size.width / 2f
            val baseCy = size.height / 2f
            drawCircle(TextMuted.copy(alpha = 0.25f), radius = 3.dp.toPx(), center = Offset(baseCx, baseCy))

            if (!config.hidden) {
                val cx = (baseCx + config.offsetXDp.dp.toPx()).coerceIn(16f, size.width - 16f)
                val cy = (baseCy + config.offsetYDp.dp.toPx()).coerceIn(16f, size.height - 16f)
                val r = (config.sizeDp.dp.toPx()) / 2f
                val strokePx = config.strokeWidthDp.dp.toPx().coerceAtLeast(1.5f)
                val gap = (r * 0.28f).coerceAtLeast(4f)
                val c = Color(config.colorArgb.toInt()).copy(alpha = config.opacity.coerceIn(0.15f, 1f))

                when (config.preset) {
                    CrosshairPreset.DOT -> {
                        drawCircle(c, radius = (strokePx * 1.45f).coerceAtLeast(4f), center = Offset(cx, cy))
                    }
                    CrosshairPreset.CROSS -> {
                        drawLine(c, Offset(cx - r, cy), Offset(cx - gap, cy), strokePx, StrokeCap.Round)
                        drawLine(c, Offset(cx + gap, cy), Offset(cx + r, cy), strokePx, StrokeCap.Round)
                        drawLine(c, Offset(cx, cy - r), Offset(cx, cy - gap), strokePx, StrokeCap.Round)
                        drawLine(c, Offset(cx, cy + gap), Offset(cx, cy + r), strokePx, StrokeCap.Round)
                    }
                    CrosshairPreset.CIRCLE_DOT -> {
                        drawCircle(c, radius = r * 0.72f, center = Offset(cx, cy), style = Stroke(width = strokePx))
                        drawCircle(c, radius = (strokePx * 1.15f).coerceAtLeast(3.5f), center = Offset(cx, cy))
                    }
                    CrosshairPreset.T_SHAPE -> {
                        drawLine(c, Offset(cx - r, cy), Offset(cx - gap, cy), strokePx, StrokeCap.Round)
                        drawLine(c, Offset(cx + gap, cy), Offset(cx + r, cy), strokePx, StrokeCap.Round)
                        drawLine(c, Offset(cx, cy + gap), Offset(cx, cy + r), strokePx, StrokeCap.Round)
                        drawCircle(c, radius = (strokePx * 0.9f).coerceAtLeast(2.5f), center = Offset(cx, cy))
                    }
                }
            }
        }
        if (config.hidden) {
            Text(
                text = "HIDDEN",
                style = MaterialTheme.typography.labelLarge,
                color = CautionAmber,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

@Composable
private fun ParamSlider(
    label: String,
    readout: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    enabled: Boolean,
    onChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
            Text(readout, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CryoCyan)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            enabled = enabled,
            colors = SliderDefaults.colors(thumbColor = CryoCyan, activeTrackColor = CryoCyan),
        )
    }
}

private fun openOverlaySettings(context: android.content.Context) {
    try {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } catch (_: Throwable) {
    }
}
