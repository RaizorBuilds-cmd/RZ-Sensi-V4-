package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.PhoneIphone
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.TabletAndroid
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.SensiCalculatorEngine
import com.example.model.CalcMode
import com.example.model.CombatStyle
import com.example.model.DpiPreference
import com.example.model.DpiRiskLevel
import com.example.model.DragStyle
import com.example.model.FormFactor
import com.example.model.HudLayout
import com.example.model.PlayerQuestionnaire
import com.example.model.PlaystylePreset
import com.example.model.SensitivityValues
import com.example.model.TuningReport
import com.example.ui.MainUiState
import com.example.ui.components.RzMetallicCard
import com.example.ui.components.RzSectionTransition
import com.example.ui.components.SensitivityBarRow
import com.example.ui.components.StatusPill
import com.example.ui.components.rememberAnimatedInt
import com.example.ui.components.rzPressFeedback
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberContainer
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.ChromeBorderSubtle
import com.example.ui.theme.CryoCyan
import com.example.ui.theme.CryoCyanContainer
import com.example.ui.theme.SafeMint
import com.example.ui.theme.SafeMintContainer
import com.example.ui.theme.SteelSurfaceHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private val orderedCalcModes = listOf(
    CalcMode.COMBINED_TO_BUFFER,
    CalcMode.SENSITIVITY_TO_DPI_BUFFER,
    CalcMode.DPI_TO_SENSITIVITY_BUFFER,
)

@Composable
fun CalculatorScreen(
    state: MainUiState,
    onSelectMode: (CalcMode) -> Unit,
    onSelectPlaystyle: (PlaystylePreset) -> Unit,
    onUpdateQuestionnaire: ((PlayerQuestionnaire) -> PlayerQuestionnaire) -> Unit,
    onCompleteQuestionnaire: () -> Unit,
    onReopenQuestionnaire: () -> Unit,
    onSelectHudLayout: (HudLayout) -> Unit,
    onGenerateBundle: () -> Unit,
    onToggleManualOverrides: () -> Unit,
    onApplyBundleToLauncher: () -> Unit,
    onDpiChanged: (Int) -> Unit,
    onSensitivitiesChanged: ((SensitivityValues) -> SensitivityValues) -> Unit,
    onResetToLive: () -> Unit,
    onOpenDatabase: () -> Unit,
    onSaveProfile: () -> Unit,
    onOpenReport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val report = state.report ?: return
    val isApple = state.activeDevice?.isAppleIos == true
    val effectiveForm = state.activeDevice?.formFactor ?: state.scan?.inferredFormFactor ?: FormFactor.PHONE
    val isTablet = effectiveForm == FormFactor.TABLET || effectiveForm == FormFactor.FOLDABLE
    val platformLabel = when {
        isApple && isTablet -> "iPad"
        isApple -> "iPhone"
        isTablet -> "Android Tablet"
        else -> "Android Phone"
    }
    val platformIcon = when {
        isApple -> Icons.Outlined.PhoneIphone
        isTablet -> Icons.Outlined.TabletAndroid
        else -> Icons.Outlined.PhoneAndroid
    }

    val isBundleMode = state.calcMode == CalcMode.COMBINED_TO_BUFFER
    val isSensiMode = state.calcMode == CalcMode.SENSITIVITY_TO_DPI_BUFFER
    val isDpiMode = state.calcMode == CalcMode.DPI_TO_SENSITIVITY_BUFFER
    val showQuestions = isBundleMode && state.showQuestionnaire

    var showOptionalScopes by remember { mutableStateOf(false) }

    var dpiTextField by remember { mutableStateOf(state.inputTargetDpi.toString()) }
    LaunchedEffect(state.inputTargetDpi) {
        if (dpiTextField.toIntOrNull() != state.inputTargetDpi) {
            dpiTextField = state.inputTargetDpi.toString()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Minimal Header
        item {
            Text(
                text = when {
                    showQuestions -> "QUICK SETUP"
                    isBundleMode -> "MASTER CONFIG"
                    isSensiMode -> "SENSI ENGINE"
                    else -> "DPI ENGINE"
                },
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
            )
        }

        // Clean Device Name Bar (real-time detected device name only — zero specs)
        item {
            Surface(
                color = SteelSurfaceHigh,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, ChromeBorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenDatabase)
                    .testTag("calc_device_context_card"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(platformIcon, contentDescription = platformLabel, tint = CryoCyan, modifier = Modifier.size(22.dp))
                    Text(
                        text = state.selectedOverrideDevice?.displayName ?: state.liveDeviceDisplayName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                    StatusPill(
                        text = if (state.selectedOverrideDevice == null) "LIVE" else "CHANGE",
                        backgroundColor = if (state.selectedOverrideDevice == null) SafeMintContainer else CryoCyanContainer,
                        contentColor = if (state.selectedOverrideDevice == null) SafeMint else CryoCyan,
                    )
                }
            }
        }

        // 3 Core Mode Tabs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                orderedCalcModes.forEach { mode ->
                    val selected = state.calcMode == mode
                    val isMaster = mode == CalcMode.COMBINED_TO_BUFFER
                    val activeContainer = if (isMaster) SafeMintContainer else CryoCyanContainer
                    val activeColor = if (isMaster) SafeMint else CryoCyan
                    val tabInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = { onSelectMode(mode) },
                        interactionSource = tabInteraction,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .rzPressFeedback(tabInteraction, flashColor = activeColor, shape = MaterialTheme.shapes.medium)
                            .testTag("calc_mode_${mode.name.lowercase()}"),
                        color = if (selected) activeContainer else SteelSurfaceHigh,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) activeColor else ChromeBorderSubtle,
                        ),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = when (mode) {
                                    CalcMode.COMBINED_TO_BUFFER -> "Master"
                                    CalcMode.SENSITIVITY_TO_DPI_BUFFER -> "Sensi → DPI"
                                    CalcMode.DPI_TO_SENSITIVITY_BUFFER -> "DPI → Sensi"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) activeColor else TextPrimary,
                                maxLines = 1,
                            )
                            Text(
                                text = when (mode) {
                                    CalcMode.COMBINED_TO_BUFFER -> "Playstyle"
                                    CalcMode.SENSITIVITY_TO_DPI_BUFFER -> "Sensi Engine"
                                    CalcMode.DPI_TO_SENSITIVITY_BUFFER -> "DPI Engine"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) activeColor.copy(alpha = 0.9f) else TextMuted,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Smooth directional slide + transient blur transition between setup and engines
        item {
            RzSectionTransition(
                targetState = state.calcMode to showQuestions,
                orderIndex = { (mode, sq) -> mode.ordinal * 2 + if (sq) 0 else 1 },
            ) { (modeKey, showQ) ->
                val modeBundle = modeKey == CalcMode.COMBINED_TO_BUFFER
                val modeSensi = modeKey == CalcMode.SENSITIVITY_TO_DPI_BUFFER
                val modeDpi = modeKey == CalcMode.DPI_TO_SENSITIVITY_BUFFER
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // === 4-QUESTION PLAYSTYLE QUESTIONNAIRE (shown before Master Config tuning) ===
                    if (showQ) {
                        QuestionnaireCard(
                            questionnaire = state.questionnaire,
                            isApple = isApple,
                            onUpdate = onUpdateQuestionnaire,
                            onBuild = onCompleteQuestionnaire,
                        )
                    } else {
                        // Quick 1-Tap Combat Style Switcher across ALL 3 engines
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CombatStyle.entries.forEach { option ->
                            val selected = state.questionnaire.combatStyle == option
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateQuestionnaire { it.copy(combatStyle = option) } },
                                label = {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SafeMintContainer,
                                    selectedLabelColor = SafeMint,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_combat_${option.name.lowercase()}"),
                            )
                        }
                    }
                    Text(
                        text = state.questionnaire.combatStyle.hint,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }

            // === MASTER CONFIG TOP SUMMARY ===
            if (modeBundle) {
                MasterConfigSummaryCard(
                    report = report,
                    isApple = isApple,
                    isCustomOverride = state.isCombinedOverride,
                    onEditAnswers = onReopenQuestionnaire,
                    onGenerateBundle = onGenerateBundle,
                    onApplyToLauncher = onApplyBundleToLauncher,
                )
            }

            // === SENSI ENGINE INPUT (General & Red Dot) ===
            if (modeSensi) {
                ManualSensiInputCard(
                    sensitivities = state.inputSensitivities,
                    onSensitivitiesChanged = onSensitivitiesChanged,
                )
            }

            // === DPI ENGINE INPUT (Uncapped 240–1440 dp) ===
            if (modeDpi) {
                ManualDpiInputCard(
                    dpi = state.inputTargetDpi,
                    dpiTextField = dpiTextField,
                    isApple = isApple,
                    touchMultiplier = report.iosTouchMultiplier,
                    riskLevel = report.dpiRiskLevel,
                    onDpiTextChange = { dpiTextField = it },
                    onDpiChanged = onDpiChanged,
                )
            }

            // === CORE OUTPUT CARD ===
            val animatedDpi = rememberAnimatedInt(report.recommendedDpiDp)
            RzMetallicCard(
                highlightAccent = true,
                pulseKey = Triple(report.recommendedDpiDp, report.sensitivities.general, modeKey),
                pulseColor = if (modeBundle) SafeMint else CryoCyan,
            ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = when {
                                modeBundle -> "TUNED OUTPUTS"
                                modeSensi -> "HIGH-IMPACT DPI & BUFFER"
                                else -> "SENSITIVITY & BUFFER"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (modeBundle) SafeMint else CryoCyan,
                        )
                        StatusPill(
                            text = if (report.isCustomOverride) "CUSTOM" else report.dpiRiskLevel.label.uppercase(),
                            backgroundColor = when {
                                report.isCustomOverride -> CautionAmberContainer
                                report.dpiRiskLevel == DpiRiskLevel.EXTREME_RISK -> SafeMintContainer
                                report.dpiRiskLevel == DpiRiskLevel.CAUTION_HIGH -> CryoCyanContainer
                                else -> SteelSurfaceHigh
                            },
                            contentColor = when {
                                report.isCustomOverride -> CautionAmber
                                report.dpiRiskLevel == DpiRiskLevel.EXTREME_RISK -> SafeMint
                                report.dpiRiskLevel == DpiRiskLevel.CAUTION_HIGH -> CryoCyan
                                else -> BrushedSilver
                            },
                        )
                    }
                    Spacer(Modifier.height(10.dp))

                    // Primary Metric Row: Target DPI (or iOS Touch Multiplier) + Log Buffer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            color = SteelSurfaceHigh,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, CryoCyan.copy(alpha = 0.4f)),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (isApple) "TOUCH MULTIPLIER" else "TARGET DPI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (isApple) {
                                        "${String.format("%.2f", report.iosTouchMultiplier ?: 1.2f)}x"
                                    } else "$animatedDpi",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = CryoCyan,
                                )
                                Text(
                                    text = if (isApple) "$platformLabel drag feel" else "dp · ${state.questionnaire.dpiPreference.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                        Surface(
                            color = SteelSurfaceHigh,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, ChromeBorder),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("LOG BUFFER", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = report.logBufferAdvice.recommendedSize,
                                    style = MaterialTheme.typography.displayMedium,
                                    color = BrushedSilver,
                                )
                                Text(
                                    text = if (isApple) "Managed by iOS" else "OFF–8M",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    // Sensitivity Suite (General, Red Dot, 2x, 4x + optional Sniper & Free Look)
                    if (modeBundle || modeDpi) {
                        Spacer(Modifier.height(14.dp))
                        Text("SENSITIVITY SUITE (0–200)", style = MaterialTheme.typography.labelSmall, color = BrushedSilver)
                        Spacer(Modifier.height(8.dp))
                        SensitivityBarRow("General", report.sensitivities.general, CryoCyan)
                        Spacer(Modifier.height(8.dp))
                        SensitivityBarRow("Red Dot", report.sensitivities.redDot, CryoCyan)
                        Spacer(Modifier.height(8.dp))
                        SensitivityBarRow("2x Scope", report.sensitivities.scope2x, BrushedSilver)
                        Spacer(Modifier.height(8.dp))
                        SensitivityBarRow("4x Scope", report.sensitivities.scope4x, BrushedSilver)

                        Spacer(Modifier.height(8.dp))
                        Surface(
                            color = SteelSurfaceHigh,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable { showOptionalScopes = !showOptionalScopes }
                                .testTag("calc_toggle_optional_scopes"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Sniper & Free Look (Optional)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BrushedSilver,
                                )
                                Icon(
                                    imageVector = if (showOptionalScopes) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                    contentDescription = "Toggle Sniper and Free Look",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        AnimatedVisibility(visible = showOptionalScopes) {
                            Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SensitivityBarRow("Sniper Scope", report.sensitivities.sniper, SafeMint)
                                SensitivityBarRow("Free Look", report.sensitivities.freeLook, SafeMint)
                            }
                        }
                    }
                }

            // === FIRE BUTTON SIZE CARD ===
            val fire = report.fireButtonAdvice
            val animatedFirePct = rememberAnimatedInt(fire.recommendedSizePercent)
            RzMetallicCard(
                pulseKey = fire.recommendedSizePercent to state.selectedHudLayout,
                pulseColor = SafeMint,
            ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.TouchApp, contentDescription = null, tint = SafeMint, modifier = Modifier.size(18.dp))
                            Text("FIRE BUTTON", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        }
                        StatusPill(fire.dragFeelLabel.uppercase(), SafeMintContainer, SafeMint)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HudLayout.entries.forEach { layout ->
                            FilterChip(
                                selected = state.selectedHudLayout == layout,
                                onClick = { onSelectHudLayout(layout) },
                                label = { Text(layout.shortLabel, style = MaterialTheme.typography.labelLarge) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SafeMintContainer,
                                    selectedLabelColor = SafeMint,
                                ),
                                modifier = Modifier.testTag("hud_layout_${layout.name.lowercase()}"),
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = SteelSurfaceHigh,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, SafeMint.copy(alpha = 0.35f)),
                        ) {
                            Text(
                                text = "$animatedFirePct%",
                                style = MaterialTheme.typography.displayMedium,
                                color = SafeMint,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Range ${fire.sizeRangePercent}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(fire.dragFeelNote, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }

            // === OPTIONAL MANUAL OVERRIDES (Master Config only) ===
            if (modeBundle) {
                RzMetallicCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onToggleManualOverrides)
                                .testTag("toggle_manual_overrides_button"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Outlined.Tune, contentDescription = null, tint = if (state.isCombinedOverride) CautionAmber else BrushedSilver, modifier = Modifier.size(18.dp))
                                Text("Custom Tweaks", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            }
                            if (state.isCombinedOverride) {
                                StatusPill("CUSTOM", CautionAmberContainer, CautionAmber)
                                Spacer(Modifier.width(6.dp))
                            }
                            Icon(
                                imageVector = if (state.showCombinedManualOverrides) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = "Toggle custom tweaks",
                                tint = TextSecondary,
                            )
                        }
                        AnimatedVisibility(visible = state.showCombinedManualOverrides) {
                            Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                HorizontalDivider(color = ChromeBorderSubtle)
                                if (state.isCombinedOverride) {
                                    val resetOverrideInteraction = remember { MutableInteractionSource() }
                                    OutlinedButton(
                                        onClick = onGenerateBundle,
                                        interactionSource = resetOverrideInteraction,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .rzPressFeedback(resetOverrideInteraction, flashColor = CryoCyan, shape = MaterialTheme.shapes.large)
                                            .testTag("override_reset_to_playstyle_button"),
                                    ) {
                                        Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Reset to Profile")
                                    }
                                }
                                if (!isApple) {
                                    DpiAdjustRow(
                                        dpi = state.inputTargetDpi,
                                        dpiTextField = dpiTextField,
                                        onDpiTextChange = { dpiTextField = it },
                                        onDpiChanged = onDpiChanged,
                                    )
                                }
                                SensiSliderControl("General", state.inputSensitivities.general) { v ->
                                    onSensitivitiesChanged { it.copy(general = v) }
                                }
                                SensiSliderControl("Red Dot", state.inputSensitivities.redDot) { v ->
                                    onSensitivitiesChanged { it.copy(redDot = v) }
                                }
                                SensiSliderControl("2x Scope", state.inputSensitivities.scope2x) { v ->
                                    onSensitivitiesChanged { it.copy(scope2x = v) }
                                }
                                SensiSliderControl("4x Scope", state.inputSensitivities.scope4x) { v ->
                                    onSensitivitiesChanged { it.copy(scope4x = v) }
                                }
                                SensiSliderControl("Sniper Scope", state.inputSensitivities.sniper) { v ->
                                    onSensitivitiesChanged { it.copy(sniper = v) }
                                }
                                SensiSliderControl("Free Look", state.inputSensitivities.freeLook) { v ->
                                    onSensitivitiesChanged { it.copy(freeLook = v) }
                                }
                            }
                        }
                    }
            }

            // Bottom Actions + subtle fair-play note
            val saveInteraction = remember { MutableInteractionSource() }
            val shareInteraction = remember { MutableInteractionSource() }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onSaveProfile,
                        interactionSource = saveInteraction,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .rzPressFeedback(saveInteraction, flashColor = CryoCyan, shape = MaterialTheme.shapes.large)
                            .testTag("calc_save_profile_button"),
                    ) {
                        Icon(Icons.Outlined.BookmarkAdd, contentDescription = stringResource(R.string.cd_save_profile), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = onOpenReport,
                        interactionSource = shareInteraction,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .rzPressFeedback(shareInteraction, flashColor = CryoCyan, shape = MaterialTheme.shapes.large)
                            .testTag("calc_view_report_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CryoCyan,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        Text("Copy / Share", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
                Text(
                    text = "Legitimate control & sensitivity tuning only.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionnaireCard(
    questionnaire: PlayerQuestionnaire,
    isApple: Boolean,
    onUpdate: ((PlayerQuestionnaire) -> PlayerQuestionnaire) -> Unit,
    onBuild: () -> Unit,
) {
    RzMetallicCard(highlightAccent = true) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = SafeMint, modifier = Modifier.size(20.dp))
                Text(
                    text = "3 Quick Questions",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                )
            }

            // Q1: Drag Style (9 Free Fire drag techniques)
            QuestionBlock("1. Drag style") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        DragStyle.entries.forEach { option ->
                            FilterChip(
                                selected = questionnaire.dragStyle == option,
                                onClick = { onUpdate { it.copy(dragStyle = option) } },
                                label = { Text(option.label, style = MaterialTheme.typography.labelLarge) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SafeMintContainer,
                                    selectedLabelColor = SafeMint,
                                ),
                                modifier = Modifier.testTag("q_drag_${option.name.lowercase()}"),
                            )
                        }
                    }
                    Text(
                        text = questionnaire.dragStyle.hint,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
            }

            // Q2: Combat Style
            QuestionBlock("2. Combat style") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CombatStyle.entries.forEach { option ->
                            FilterChip(
                                selected = questionnaire.combatStyle == option,
                                onClick = { onUpdate { it.copy(combatStyle = option) } },
                                label = { Text(option.label, style = MaterialTheme.typography.labelLarge) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SafeMintContainer,
                                    selectedLabelColor = SafeMint,
                                ),
                                modifier = Modifier.testTag("q_combat_${option.name.lowercase()}"),
                            )
                        }
                    }
                    Text(
                        text = questionnaire.combatStyle.hint,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
            }

            // Q3: DPI Preference (Stock & Moderated only)
            QuestionBlock(if (isApple) "3. Touch feel preference" else "3. DPI preference") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DpiPreference.entries.forEach { option ->
                        FilterChip(
                            selected = questionnaire.dpiPreference == option,
                            onClick = { onUpdate { it.copy(dpiPreference = option) } },
                            label = { Text(option.label, style = MaterialTheme.typography.labelLarge) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CryoCyanContainer,
                                selectedLabelColor = CryoCyan,
                            ),
                            modifier = Modifier.testTag("q_dpi_${option.name.lowercase()}"),
                        )
                    }
                }
            }

            val buildInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = onBuild,
                interactionSource = buildInteraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .rzPressFeedback(buildInteraction, flashColor = SafeMint, shape = MaterialTheme.shapes.large)
                    .testTag("questionnaire_build_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SafeMint,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Build Master Config", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun QuestionBlock(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = BrushedSilver,
        )
        content()
    }
}

@Composable
private fun MasterConfigSummaryCard(
    report: TuningReport,
    isApple: Boolean,
    isCustomOverride: Boolean,
    onEditAnswers: () -> Unit,
    onGenerateBundle: () -> Unit,
    onApplyToLauncher: () -> Unit,
) {
    val animatedGen = rememberAnimatedInt(report.sensitivities.general)
    val animatedRed = rememberAnimatedInt(report.sensitivities.redDot)
    val animatedDpi = rememberAnimatedInt(report.recommendedDpiDp)
    val animatedFire = rememberAnimatedInt(report.fireButtonAdvice.recommendedSizePercent)
    val answersInteraction = remember { MutableInteractionSource() }
    val regenInteraction = remember { MutableInteractionSource() }
    val applyInteraction = remember { MutableInteractionSource() }

    RzMetallicCard(
        highlightAccent = true,
        pulseKey = Triple(report.recommendedDpiDp, report.sensitivities.general, report.fireButtonAdvice.recommendedSizePercent),
        pulseColor = SafeMint,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PLAYSTYLE PROFILE",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isCustomOverride) CautionAmber else SafeMint,
                )
                Text(
                    text = report.playstyleProfileLabel,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                )
            }
            OutlinedButton(
                onClick = onEditAnswers,
                interactionSource = answersInteraction,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier
                    .height(48.dp)
                    .rzPressFeedback(answersInteraction, flashColor = CryoCyan, shape = MaterialTheme.shapes.large)
                    .testTag("edit_questionnaire_button"),
            ) {
                Icon(Icons.Outlined.Edit, contentDescription = "Edit answers", modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Answers", style = MaterialTheme.typography.labelMedium)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SummaryStatChip("G / R", "$animatedGen/$animatedRed", CryoCyan, Modifier.weight(1f))
            SummaryStatChip(
                label = if (isApple) "TOUCH" else "DPI",
                value = if (isApple) "${String.format("%.2f", report.iosTouchMultiplier ?: 1.2f)}x" else "$animatedDpi",
                accent = CryoCyan,
                modifier = Modifier.weight(1f),
            )
            SummaryStatChip("BUFFER", report.logBufferAdvice.recommendedSize, BrushedSilver, Modifier.weight(1f))
            SummaryStatChip("FIRE", "$animatedFire%", SafeMint, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onGenerateBundle,
                interactionSource = regenInteraction,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .rzPressFeedback(regenInteraction, flashColor = CryoCyan, shape = MaterialTheme.shapes.large)
                    .testTag("generate_playstyle_bundle_button"),
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
                Icon(
                    imageVector = if (isCustomOverride) Icons.Outlined.RestartAlt else Icons.Outlined.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (isCustomOverride) "Reset" else "Recalculate",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
            }
            Button(
                onClick = onApplyToLauncher,
                interactionSource = applyInteraction,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .rzPressFeedback(applyInteraction, flashColor = SafeMint, shape = MaterialTheme.shapes.large)
                    .testTag("apply_bundle_to_launcher_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SafeMint,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
                Icon(Icons.Outlined.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("Send to Games", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
        }
    }
}

@Composable
private fun SummaryStatChip(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = SteelSurfaceHigh,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = accent, maxLines = 1)
        }
    }
}

@Composable
private fun ManualDpiInputCard(
    dpi: Int,
    dpiTextField: String,
    isApple: Boolean,
    touchMultiplier: Float?,
    riskLevel: DpiRiskLevel,
    onDpiTextChange: (String) -> Unit,
    onDpiChanged: (Int) -> Unit,
) {
    RzMetallicCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isApple) "TOUCH MULTIPLIER" else "YOUR CURRENT DPI",
                style = MaterialTheme.typography.labelLarge,
                color = BrushedSilver,
            )
            StatusPill(
                text = riskLevel.label.uppercase(),
                backgroundColor = CryoCyanContainer,
                contentColor = CryoCyan,
            )
        }
        Spacer(Modifier.height(10.dp))
        if (isApple) {
            Text(
                text = "iOS Touch Multiplier: ${String.format("%.2f", touchMultiplier ?: 1.2f)}x",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CryoCyan,
            )
        } else {
            DpiAdjustRow(dpi, dpiTextField, onDpiTextChange, onDpiChanged)
        }
    }
}

@Composable
private fun DpiAdjustRow(
    dpi: Int,
    dpiTextField: String,
    onDpiTextChange: (String) -> Unit,
    onDpiChanged: (Int) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledTonalIconButton(
                onClick = { onDpiChanged(dpi - 20) },
                colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = SteelSurfaceHigh),
                modifier = Modifier.testTag("dpi_minus_button"),
            ) {
                Icon(Icons.Outlined.Remove, contentDescription = "Decrease DPI by 20")
            }
            OutlinedTextField(
                value = dpiTextField,
                onValueChange = { raw ->
                    val digits = raw.filter { it.isDigit() }.take(4)
                    onDpiTextChange(digits)
                    val num = digits.toIntOrNull()
                    if (num != null && num in SensiCalculatorEngine.MIN_DPI_INPUT..SensiCalculatorEngine.MAX_DPI_INPUT) {
                        onDpiChanged(num)
                    }
                },
                singleLine = true,
                label = { Text("DPI") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .weight(1f)
                    .testTag("target_dpi_input"),
            )
            FilledTonalIconButton(
                onClick = { onDpiChanged(dpi + 20) },
                colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = SteelSurfaceHigh),
                modifier = Modifier.testTag("dpi_plus_button"),
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Increase DPI by 20")
            }
        }
        Spacer(Modifier.height(6.dp))
        Slider(
            value = dpi.toFloat().coerceIn(
                SensiCalculatorEngine.MIN_DPI_INPUT.toFloat(),
                SensiCalculatorEngine.MAX_DPI_INPUT.toFloat(),
            ),
            onValueChange = { onDpiChanged(it.toInt()) },
            valueRange = SensiCalculatorEngine.MIN_DPI_INPUT.toFloat()..SensiCalculatorEngine.MAX_DPI_INPUT.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = CryoCyan,
                activeTrackColor = CryoCyan,
            ),
            modifier = Modifier.testTag("target_dpi_slider"),
        )
    }
}

@Composable
private fun ManualSensiInputCard(
    sensitivities: SensitivityValues,
    onSensitivitiesChanged: ((SensitivityValues) -> SensitivityValues) -> Unit,
) {
    var showMoreScopes by remember { mutableStateOf(false) }

    RzMetallicCard {
        Text(
            text = "GENERAL & RED DOT (0–200)",
            style = MaterialTheme.typography.labelLarge,
            color = BrushedSilver,
        )
        Spacer(Modifier.height(10.dp))
        SensiSliderControl("General", sensitivities.general) { v ->
            onSensitivitiesChanged { it.copy(general = v) }
        }
        SensiSliderControl("Red Dot", sensitivities.redDot) { v ->
            onSensitivitiesChanged { it.copy(redDot = v) }
        }
        Spacer(Modifier.height(6.dp))
        Surface(
            color = SteelSurfaceHigh,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable { showMoreScopes = !showMoreScopes }
                .testTag("sensi_toggle_more_scopes"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "More Scopes (Optional)",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrushedSilver,
                )
                Icon(
                    imageVector = if (showMoreScopes) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = "Toggle optional scope sliders",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        AnimatedVisibility(visible = showMoreScopes) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                SensiSliderControl("2x Scope", sensitivities.scope2x) { v ->
                    onSensitivitiesChanged { it.copy(scope2x = v) }
                }
                SensiSliderControl("4x Scope", sensitivities.scope4x) { v ->
                    onSensitivitiesChanged { it.copy(scope4x = v) }
                }
                SensiSliderControl("Sniper Scope", sensitivities.sniper) { v ->
                    onSensitivitiesChanged { it.copy(sniper = v) }
                }
                SensiSliderControl("Free Look", sensitivities.freeLook) { v ->
                    onSensitivitiesChanged { it.copy(freeLook = v) }
                }
            }
        }
    }
}

@Composable
private fun SensiSliderControl(
    label: String,
    value: Int,
    onChange: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CryoCyan,
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = 0f..200f,
            colors = SliderDefaults.colors(
                thumbColor = CryoCyan,
                activeTrackColor = CryoCyan,
            ),
            modifier = Modifier.testTag("sensi_slider_${label.lowercase().replace(" ", "_")}"),
        )
    }
}
