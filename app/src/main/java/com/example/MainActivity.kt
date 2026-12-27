package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusWeak
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.CenterFocusWeak
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AppTab
import com.example.ui.MainViewModel
import com.example.ui.components.ConfirmBaselineDialog
import com.example.ui.components.ExtremeDpiWarningDialog
import com.example.ui.components.LocalRzMotionProfile
import com.example.ui.components.RzSectionTransition
import com.example.ui.components.SaveProfileDialog
import com.example.ui.components.computeMotionProfile
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.CrosshairScreen
import com.example.ui.screens.GameLauncherScreen
import com.example.ui.screens.ScanAndDatabaseScreen
import com.example.ui.theme.CryoCyan
import com.example.ui.theme.CryoCyanContainer
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.RzSensiTheme
import com.example.ui.theme.SteelSurfaceLow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            RzSensiTheme {
                RzSensiApp(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshOverlayPermission()
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val navDestinations = listOf(
    NavDestination(AppTab.SCAN_DB, R.string.nav_scan_db, Icons.Filled.Radar, Icons.Outlined.Radar),
    NavDestination(AppTab.CALCULATOR, R.string.nav_calculator, Icons.Filled.Tune, Icons.Outlined.Tune),
    NavDestination(AppTab.CROSSHAIR, R.string.nav_crosshair, Icons.Filled.CenterFocusWeak, Icons.Outlined.CenterFocusWeak),
    NavDestination(AppTab.LAUNCHER, R.string.nav_launcher, Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports),
)

@Composable
private fun RzSensiApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler(enabled = state.activeTab != AppTab.SCAN_DB) {
        viewModel.selectTab(AppTab.SCAN_DB)
    }

    val filteredDevices = remember(
        state.searchQuery,
        state.selectedBrandFilter,
        state.selectedFormFilter,
    ) {
        viewModel.getFilteredDevices()
    }
    val motionProfile = remember(
        state.scan?.lowMemory,
        state.scan?.isPowerSaveMode,
        state.scan?.chipsetTier,
        state.scan?.maxSupportedRefreshRateHz,
        state.scan?.animatorScale,
        state.scan?.totalRamBytes,
    ) {
        computeMotionProfile(state.scan)
    }

    CompositionLocalProvider(LocalRzMotionProfile provides motionProfile) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianCanvas),
    ) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianCanvas,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = SteelSurfaceLow,
                        contentColor = TextPrimary,
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = state.activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CryoCyan,
                                    selectedTextColor = CryoCyan,
                                    indicatorColor = CryoCyanContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted,
                                ),
                                modifier = Modifier.testTag("nav_${dest.tab.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = SteelSurfaceLow,
                        contentColor = TextPrimary,
                        modifier = Modifier.windowInsetsPadding(WindowInsets(0, 0, 0, 0)),
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = state.activeTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CryoCyan,
                                    selectedTextColor = CryoCyan,
                                    indicatorColor = CryoCyanContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted,
                                ),
                                modifier = Modifier.testTag("rail_${dest.tab.route}"),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    val contentModifier = Modifier.widthIn(max = 860.dp)
                    RzSectionTransition(
                        targetState = state.activeTab,
                        orderIndex = { it.ordinal },
                    ) { activeTab ->
                        when (activeTab) {
                            AppTab.SCAN_DB -> ScanAndDatabaseScreen(
                                state = state,
                                allBrands = viewModel.repository.allBrands,
                                brandCounts = viewModel.repository.brandCounts,
                                filteredDevices = filteredDevices,
                                onSelectSection = viewModel::setScanDbSection,
                                onRescan = { viewModel.runDeviceScan(initial = false) },
                                onConfirmBaseline = viewModel::openConfirmBaselineDialog,
                                onOpenCalculator = { viewModel.selectTab(AppTab.CALCULATOR) },
                                onSearchChange = viewModel::updateSearchQuery,
                                onSelectBrand = viewModel::setBrandFilter,
                                onSelectForm = viewModel::setFormFilter,
                                onOpenDetail = viewModel::openDeviceDetail,
                                onCloseDetail = viewModel::closeDeviceDetail,
                                onLoadDevice = viewModel::loadDeviceFromDatabase,
                                onUseLiveDevice = viewModel::useLiveScannedDevice,
                                modifier = contentModifier,
                            )

                            AppTab.CALCULATOR -> CalculatorScreen(
                                state = state,
                                onSelectMode = viewModel::setCalcMode,
                                onSelectPlaystyle = viewModel::setPlaystyle,
                                onUpdateQuestionnaire = viewModel::updateQuestionnaire,
                                onCompleteQuestionnaire = viewModel::completeQuestionnaire,
                                onReopenQuestionnaire = viewModel::reopenQuestionnaire,
                                onSelectHudLayout = viewModel::setHudLayout,
                                onGenerateBundle = { viewModel.generatePlaystyleBundle(showMessage = true) },
                                onToggleManualOverrides = viewModel::toggleCombinedManualOverrides,
                                onApplyBundleToLauncher = viewModel::applyCurrentBundleToGameLauncher,
                                onDpiChanged = { viewModel.updateTargetDpi(it) },
                                onSensitivitiesChanged = viewModel::updateSensitivities,
                                onResetToLive = viewModel::resetToLiveScannedDevice,
                                onOpenDatabase = viewModel::openDatabaseSection,
                                onSaveProfile = viewModel::openSaveProfileDialog,
                                onOpenReport = {
                                    val text = viewModel.getFormattedReportText()
                                    if (text.isNotBlank()) {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText("RZ Sensi V4 Config", text))
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "RZ Sensi V4 Config")
                                            putExtra(Intent.EXTRA_TEXT, text)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share RZ Sensi V4 Config"))
                                    }
                                },
                                modifier = contentModifier,
                            )

                            AppTab.CROSSHAIR -> CrosshairScreen(
                                state = state,
                                onUpdateCrosshair = viewModel::updateCrosshair,
                                onResetOffset = viewModel::resetCrosshairOffset,
                                onRefreshPermission = viewModel::refreshOverlayPermission,
                                modifier = contentModifier,
                            )

                            AppTab.LAUNCHER -> GameLauncherScreen(
                                state = state,
                                onToggleCrosshairEnabled = { enabled ->
                                    viewModel.updateCrosshair { it.copy(enabled = enabled, hidden = false) }
                                },
                                onLaunchGame = viewModel::launchOrOpenStore,
                                modifier = contentModifier,
                            )
                        }
                    }
                }
            }
        }
    }
    }

    val pendingExtreme = state.pendingExtremeDpi
    if (pendingExtreme != null) {
        ExtremeDpiWarningDialog(
            requestedDpi = pendingExtreme,
            safeMax = state.report?.safeDpiMax ?: 560,
            onConfirm = viewModel::confirmExtremeDpiWarning,
            onDismiss = viewModel::dismissExtremeDpiWarning,
        )
    }

    if (state.showConfirmBaselineDialog) {
        ConfirmBaselineDialog(
            deviceName = state.selectedOverrideDevice?.displayName ?: "Selected Device",
            currentDetectedDp = state.scan?.currentSmallestWidthDp ?: 0,
            profileReferenceDp = state.activeDevice?.referenceDpiDp,
            existingConfirmedDp = state.currentConfirmedBaselineDp,
            hintNote = state.activeDevice?.dpiNote,
            onSave = viewModel::saveConfirmedBaseline,
            onDismiss = viewModel::dismissConfirmBaselineDialog,
        )
    }

    if (state.showSaveProfileDialog) {
        val defaultName = "${state.playstyle.label} · ${state.report?.recommendedDpiDp ?: state.inputTargetDpi} dp"
        SaveProfileDialog(
            defaultName = defaultName,
            onSave = viewModel::saveCurrentProfile,
            onDismiss = viewModel::dismissSaveProfileDialog,
        )
    }
}
