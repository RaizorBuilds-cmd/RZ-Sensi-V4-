package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.model.DeviceProfile
import com.example.model.FormFactor
import com.example.ui.MainUiState

@Composable
fun ScanAndDatabaseScreen(
    state: MainUiState,
    allBrands: List<String>,
    brandCounts: Map<String, Int>,
    filteredDevices: List<DeviceProfile>,
    onSelectSection: (Int) -> Unit,
    onRescan: () -> Unit,
    onConfirmBaseline: () -> Unit,
    onOpenCalculator: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectBrand: (String?) -> Unit,
    onSelectForm: (FormFactor?) -> Unit,
    onOpenDetail: (DeviceProfile) -> Unit,
    onCloseDetail: () -> Unit,
    onLoadDevice: (DeviceProfile) -> Unit,
    onUseLiveDevice: () -> Unit = onOpenCalculator,
    modifier: Modifier = Modifier,
) {
    DatabaseScreen(
        state = state,
        allBrands = allBrands,
        brandCounts = brandCounts,
        filteredDevices = filteredDevices,
        onRescan = onRescan,
        onUseLiveDevice = onUseLiveDevice,
        onSearchChange = onSearchChange,
        onSelectBrand = onSelectBrand,
        onSelectForm = onSelectForm,
        onOpenDetail = onOpenDetail,
        onCloseDetail = onCloseDetail,
        onLoadDevice = onLoadDevice,
        modifier = modifier,
    )
}
