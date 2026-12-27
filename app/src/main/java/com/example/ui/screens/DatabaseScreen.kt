package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TabletAndroid
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DeviceProfile
import com.example.model.FormFactor
import com.example.ui.MainUiState
import com.example.ui.components.RzMetallicCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.ChromeBorderSubtle
import com.example.ui.theme.CryoCyan
import com.example.ui.theme.CryoCyanContainer
import com.example.ui.theme.SafeMint
import com.example.ui.theme.SafeMintContainer
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SteelSurfaceHigh
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Clean real-time device detector + 1-device-per-entry model picker.
 * Shows ONLY the device name—no hardware specs, scanned metrics, or analyzed settings.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatabaseScreen(
    state: MainUiState,
    allBrands: List<String>,
    brandCounts: Map<String, Int>,
    filteredDevices: List<DeviceProfile>,
    onRescan: () -> Unit,
    onUseLiveDevice: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectBrand: (String?) -> Unit,
    onSelectForm: (FormFactor?) -> Unit,
    onOpenDetail: (DeviceProfile) -> Unit,
    onCloseDetail: () -> Unit,
    onLoadDevice: (DeviceProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalCount = remember(brandCounts) { brandCounts.values.sum() }
    val isLiveSelected = state.selectedOverrideDevice == null

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "DEVICES",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary,
                    )
                    StatusPill(
                        text = "${allBrands.size} BRANDS · $totalCount MODELS",
                        backgroundColor = CryoCyanContainer,
                        contentColor = CryoCyan,
                    )
                }
            }

            // Real-Time Detected Device Card (DEVICE NAME ONLY — zero specs/telemetry)
            item {
                RzMetallicCard(
                    highlightAccent = isLiveSelected,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onUseLiveDevice)
                        .testTag("live_detected_device_card"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            color = if (isLiveSelected) SafeMintContainer else SteelSurfaceHigh,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.size(46.dp),
                        ) {
                            Icon(
                                imageVector = if (state.scan?.inferredFormFactor == FormFactor.TABLET) {
                                    Icons.Outlined.TabletAndroid
                                } else {
                                    Icons.Outlined.PhoneAndroid
                                },
                                contentDescription = "Detected device",
                                tint = if (isLiveSelected) SafeMint else CryoCyan,
                                modifier = Modifier.padding(11.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "THIS DEVICE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SafeMint,
                                )
                                StatusPill(
                                    text = if (state.isScanning) "SCANNING" else "LIVE",
                                    backgroundColor = SafeMintContainer,
                                    contentColor = SafeMint,
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = state.liveDeviceDisplayName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                modifier = Modifier.testTag("live_detected_device_name"),
                            )
                        }
                        OutlinedButton(
                            onClick = onRescan,
                            enabled = !state.isScanning,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("live_rescan_button"),
                        ) {
                            if (state.isScanning) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = CryoCyan,
                                    modifier = Modifier.size(16.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Scan device",
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Spacer(Modifier.width(5.dp))
                            Text("Scan", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search brand or model...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = CryoCyan) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChange("") },
                                modifier = Modifier.testTag("db_clear_search_button"),
                            ) {
                                Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_clear_search))
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("db_search_input"),
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = state.selectedFormFilter == null,
                        onClick = { onSelectForm(null) },
                        label = { Text("All ($totalCount)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CryoCyanContainer,
                            selectedLabelColor = CryoCyan,
                        ),
                    )
                    FormFactor.entries.forEach { form ->
                        FilterChip(
                            selected = state.selectedFormFilter == form,
                            onClick = { onSelectForm(form) },
                            label = { Text(form.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CryoCyanContainer,
                                selectedLabelColor = CryoCyan,
                            ),
                            modifier = Modifier.testTag("db_form_${form.name.lowercase()}"),
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = state.selectedBrandFilter == null,
                        onClick = { onSelectBrand(null) },
                        label = { Text("All Brands") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CryoCyanContainer,
                            selectedLabelColor = CryoCyan,
                        ),
                    )
                    allBrands.forEach { brand ->
                        val count = brandCounts[brand] ?: 0
                        FilterChip(
                            selected = state.selectedBrandFilter.equals(brand, ignoreCase = true),
                            onClick = { onSelectBrand(brand) },
                            label = { Text("$brand ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CryoCyanContainer,
                                selectedLabelColor = CryoCyan,
                            ),
                        )
                    }
                }
            }

            if (filteredDevices.isEmpty()) {
                item {
                    RzMetallicCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Outlined.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(32.dp))
                            Text("No matching models", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Try clearing filters or searching another name.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            } else {
                items(filteredDevices, key = { it.id }) { device ->
                    DeviceListCard(
                        device = device,
                        isSelected = state.selectedOverrideDevice?.id == device.id,
                        onClick = { onOpenDetail(device) },
                    )
                }
            }
        }
    }

    // Minimal Confirm Sheet (device name only — zero specs)
    val detail = state.detailDevice
    if (detail != null) {
        ModalBottomSheet(
            onDismissRequest = onCloseDetail,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SteelSurface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = detail.displayName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                )
                Button(
                    onClick = { onLoadDevice(detail) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("device_detail_load_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CryoCyan,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Use This Device", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun DeviceListCard(
    device: DeviceProfile,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("device_card_${device.id}"),
        color = if (isSelected) CryoCyanContainer.copy(alpha = 0.55f) else SteelSurface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, if (isSelected) CryoCyan else ChromeBorderSubtle),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                color = SteelSurfaceHigh,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.size(44.dp),
            ) {
                Icon(
                    imageVector = if (device.formFactor == FormFactor.TABLET) Icons.Outlined.TabletAndroid else Icons.Outlined.PhoneAndroid,
                    contentDescription = null,
                    tint = if (device.formFactor == FormFactor.TABLET) CryoCyan else BrushedSilver,
                    modifier = Modifier.padding(10.dp),
                )
            }
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = device.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (isSelected) {
                    StatusPill("ACTIVE", CryoCyanContainer, CryoCyan)
                }
            }
        }
    }
}
