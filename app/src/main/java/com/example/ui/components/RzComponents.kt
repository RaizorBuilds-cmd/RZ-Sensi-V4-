package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonContainer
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
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SteelSurfaceHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun RzMetallicCard(
    modifier: Modifier = Modifier,
    highlightAccent: Boolean = false,
    pulseKey: Any? = null,
    pulseColor: Color = CryoCyan,
    content: @Composable ColumnScope.() -> Unit,
) {
    val profile = LocalRzMotionProfile.current
    val borderBrush = if (highlightAccent) {
        Brush.linearGradient(
            listOf(CryoCyan.copy(alpha = 0.78f), SafeMint.copy(alpha = 0.55f), CryoCyan.copy(alpha = 0.30f))
        )
    } else {
        Brush.linearGradient(
            listOf(CryoCyan.copy(alpha = 0.34f), ChromeBorder, ChromeBorderSubtle)
        )
    }
    val glowColor = if (highlightAccent) CryoCyan.copy(alpha = 0.34f) else CryoCyan.copy(alpha = 0.12f)
    val shadowMod = if (profile.allowDropGlow) {
        Modifier.shadow(
            elevation = if (highlightAccent) 6.dp else 2.dp,
            shape = MaterialTheme.shapes.large,
            ambientColor = glowColor,
            spotColor = glowColor,
            clip = false,
        )
    } else {
        Modifier
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(shadowMod)
            .rzPulseBorder(triggerKey = pulseKey, accentColor = pulseColor, cornerRadiusDp = 20f)
            .border(1.dp, borderBrush, MaterialTheme.shapes.large),
        color = SteelSurface,
        shape = MaterialTheme.shapes.large,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content,
        )
    }
}

@Composable
fun RzBrandedHeroBanner(
    subtitle: String,
    badgeText: String = stringResource(R.string.app_version_label),
    trailingContent: @Composable (() -> Unit)? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(
                Brush.radialGradient(
                    colors = listOf(SteelSurface, ObsidianVoid),
                    center = Offset(220f, 120f),
                    radius = 580f,
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(CryoCyan.copy(alpha = 0.55f), SafeMint.copy(alpha = 0.35f), ChromeBorderSubtle)
                ),
                shape = MaterialTheme.shapes.extraLarge,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ObsidianVoid)
                    .border(1.dp, BrushedSilver.copy(alpha = 0.32f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.rz_sensi_logo),
                    contentDescription = stringResource(R.string.cd_rz_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp)),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )
                    StatusPill(
                        text = badgeText,
                        backgroundColor = CryoCyanContainer,
                        contentColor = CryoCyan,
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            if (trailingContent != null) {
                trailingContent()
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = backgroundColor,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(0.8.dp, contentColor.copy(alpha = 0.35f)),
    ) {
        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun SectionHeader(
    index: String,
    title: String,
    subtitle: String? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(CryoCyanContainer)
                .border(1.dp, CryoCyan.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = index,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = CryoCyan,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
    }
}

@Composable
fun DpiRangeBar(
    currentDpi: Int,
    referenceDpi: Int?,
    recommendedDpi: Int,
    safeMin: Int,
    safeMax: Int,
    modifier: Modifier = Modifier,
) {
    val spanMin = (minOf(safeMin, currentDpi, referenceDpi ?: safeMin, recommendedDpi) - 40).coerceAtLeast(280)
    val spanMax = (maxOf(safeMax, currentDpi, referenceDpi ?: safeMax, recommendedDpi) + 40).coerceAtLeast(spanMin + 100)
    val range = (spanMax - spanMin).toFloat().coerceAtLeast(1f)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
        ) {
            val trackY = size.height / 2f
            val trackH = 10.dp.toPx()
            // Full background rail
            drawRoundRect(
                color = SteelSurfaceHigh,
                topLeft = Offset(0f, trackY - trackH / 2f),
                size = Size(size.width, trackH),
                cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
            )
            // Safe zone highlight
            val safeStartX = ((safeMin - spanMin) / range).coerceIn(0f, 1f) * size.width
            val safeEndX = ((safeMax - spanMin) / range).coerceIn(0f, 1f) * size.width
            drawRoundRect(
                color = SafeMint.copy(alpha = 0.28f),
                topLeft = Offset(safeStartX, trackY - trackH / 2f),
                size = Size((safeEndX - safeStartX).coerceAtLeast(6f), trackH),
                cornerRadius = CornerRadius(trackH / 2f, trackH / 2f),
            )
            // Reference marker
            if (referenceDpi != null) {
                val refX = ((referenceDpi - spanMin) / range).coerceIn(0f, 1f) * size.width
                drawCircle(
                    color = BrushedSilver,
                    radius = 5.5.dp.toPx(),
                    center = Offset(refX, trackY),
                )
            }
            // Current marker
            val curX = ((currentDpi - spanMin) / range).coerceIn(0f, 1f) * size.width
            drawCircle(
                color = CautionAmber,
                radius = 4.5.dp.toPx(),
                center = Offset(curX, trackY),
            )
            // Recommended Target marker
            val recColor = when {
                recommendedDpi >= 1000 || recommendedDpi > safeMax + 40 -> AlertCrimson
                recommendedDpi > safeMax || recommendedDpi < safeMin -> CautionAmber
                else -> CryoCyan
            }
            val recX = ((recommendedDpi - spanMin) / range).coerceIn(0f, 1f) * size.width
            drawCircle(
                color = recColor.copy(alpha = 0.35f),
                radius = 11.dp.toPx(),
                center = Offset(recX, trackY),
            )
            drawCircle(
                color = recColor,
                radius = 6.5.dp.toPx(),
                center = Offset(recX, trackY),
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "SAFE ${safeMin} dp",
                style = MaterialTheme.typography.labelSmall,
                color = SafeMint,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                LegendDot(color = BrushedSilver, label = "Ref")
                LegendDot(color = CautionAmber, label = "Cur")
                LegendDot(color = CryoCyan, label = "Target")
            }
            Text(
                text = "MAX ${safeMax} dp",
                style = MaterialTheme.typography.labelSmall,
                color = SafeMint,
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@Composable
fun SensitivityBarRow(
    label: String,
    value: Int,
    accentColor: Color = CryoCyan,
    modifier: Modifier = Modifier,
) {
    val animatedValue = rememberAnimatedInt(value)
    val animatedProgress = rememberAnimatedFloat((value / 200f).coerceIn(0f, 1f))
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = TextPrimary,
            )
            Text(
                text = animatedValue.toString(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                ),
                color = accentColor,
            )
        }
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(SteelSurfaceHigh)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .graphicsLayer {
                        scaleX = animatedProgress
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(listOf(accentColor.copy(alpha = 0.55f), accentColor))
                    )
            )
        }
    }
}

@Composable
fun ExtremeDpiWarningDialog(
    requestedDpi: Int,
    safeMax: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SteelSurface,
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(AlertCrimsonContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = AlertCrimson,
                )
            }
        },
        title = {
            Text(
                text = "Extreme DPI Warning",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
            )
        },
        text = {
            Text(
                text = "You entered $requestedDpi dp, which is above this device's safe ceiling ($safeMax dp). Setting Minimum width near or above 1000 dp can break Android System UI, shrink touch buttons, or force a factory reset on certain OEM skins.\n\nOnly proceed if you know how to revert via ADB or Safe Mode.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson, contentColor = Color.White),
                modifier = Modifier.testTag("extreme_dpi_confirm_button"),
            ) {
                Text("I Understand Risk")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("extreme_dpi_cancel_button"),
            ) {
                Text("Keep Safe Range")
            }
        },
    )
}

@Composable
fun ConfirmBaselineDialog(
    deviceName: String,
    currentDetectedDp: Int,
    profileReferenceDp: Int?,
    existingConfirmedDp: Int?,
    hintNote: String?,
    onSave: (Int?) -> Unit,
    onDismiss: () -> Unit,
) {
    var inputText by remember(existingConfirmedDp, currentDetectedDp, profileReferenceDp) {
        mutableStateOf((existingConfirmedDp ?: profileReferenceDp ?: currentDetectedDp).toString())
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SteelSurface,
        title = {
            Text(
                text = "Confirm Factory Baseline DPI",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter your baseline value if you want to customize it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                if (!hintNote.isNullOrBlank()) {
                    Surface(
                        color = CautionAmberContainer,
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = hintNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = CautionAmber,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { raw -> inputText = raw.filter { it.isDigit() }.take(4) },
                    label = { Text("Factory Minimum width (dp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("baseline_dpi_input"),
                )
                Text(
                    text = "Check Settings → Developer Options → Smallest width (or Minimum width) to verify.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = inputText.toIntOrNull()?.coerceIn(280, 1400)
                    if (parsed != null) onSave(parsed)
                },
                modifier = Modifier.testTag("baseline_dpi_save_button"),
            ) {
                Text("Save Baseline")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (existingConfirmedDp != null) {
                    TextButton(onClick = { onSave(null) }) {
                        Text("Clear")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        },
    )
}

@Composable
fun SaveProfileDialog(
    defaultName: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember(defaultName) { mutableStateOf(defaultName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SteelSurface,
        title = {
            Text(
                text = "Save Tuning Profile",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
            )
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(40) },
                label = { Text("Profile Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_profile_name_input"),
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(name) },
                modifier = Modifier.testTag("save_profile_confirm_button"),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun RiskBanner(
    isExtreme: Boolean,
    message: String,
) {
    val bg = if (isExtreme) AlertCrimsonContainer else CautionAmberContainer
    val fg = if (isExtreme) AlertCrimson else CautionAmber
    Surface(
        color = bg,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = fg,
            )
        }
    }
}

@Composable
fun VerifiedChip(isVerified: Boolean, label: String) {
    StatusPill(
        text = label,
        backgroundColor = if (isVerified) SafeMintContainer else CautionAmberContainer,
        contentColor = if (isVerified) SafeMint else CautionAmber,
    )
}
