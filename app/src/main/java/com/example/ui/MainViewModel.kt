package com.example.ui

import android.app.Application
import android.content.ComponentCallbacks2
import android.content.res.Configuration
import android.database.ContentObserver
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DeviceRepository
import com.example.data.DeviceScanner
import com.example.data.DiscoverableApp
import com.example.data.GameLauncherRepository
import com.example.data.PreferencesStore
import com.example.domain.SensiCalculatorEngine
import com.example.model.CalcMode
import com.example.model.CombatStyle
import com.example.model.CrosshairConfig
import com.example.model.DeviceProfile
import com.example.model.DpiPreference
import com.example.model.DragStyle
import com.example.model.FormFactor
import com.example.model.GameProfileEntry
import com.example.model.HudLayout
import com.example.model.PlayerQuestionnaire
import com.example.model.PlaystylePreset
import com.example.model.SavedProfile
import com.example.model.ScannedDeviceInfo
import com.example.model.SensitivityValues
import com.example.model.TuningReport
import com.example.overlay.CrosshairOverlayService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppTab(val route: String) {
    SCAN_DB("scan_db"),
    CALCULATOR("calculator"),
    CROSSHAIR("crosshair"),
    LAUNCHER("launcher"),
}

data class MainUiState(
    val activeTab: AppTab = AppTab.SCAN_DB,
    val scanDbSection: Int = 0, // 0 = Live Scan, 1 = Database
    val isScanning: Boolean = false,
    val scan: ScannedDeviceInfo? = null,
    val autoMatchedDevice: DeviceProfile? = null,
    val selectedOverrideDevice: DeviceProfile? = null,
    val calcMode: CalcMode = CalcMode.COMBINED_TO_BUFFER,
    val playstyle: PlaystylePreset = PlaystylePreset.ONE_TAP_DRAG,
    val questionnaire: PlayerQuestionnaire = PlayerQuestionnaire(),
    val showQuestionnaire: Boolean = true,
    val selectedHudLayout: HudLayout = HudLayout.THUMB,
    val isCombinedOverride: Boolean = false,
    val showCombinedManualOverrides: Boolean = false,
    val inputTargetDpi: Int = 520,
    val inputSensitivities: SensitivityValues = SensitivityValues(
        general = 168,
        redDot = 152,
        scope2x = 134,
        scope4x = 114,
        sniper = 82,
        freeLook = 128,
    ),
    val confirmedBaselines: Map<String, Int> = emptyMap(),
    val savedProfiles: List<SavedProfile> = emptyList(),
    val report: TuningReport? = null,
    // Crosshair Overlay
    val crosshair: CrosshairConfig = CrosshairConfig(),
    val hasOverlayPermission: Boolean = false,
    // Game Launcher Hub
    val gameEntries: List<GameProfileEntry> = emptyList(),
    val installedGamePackages: Set<String> = emptySet(),
    val discoverableApps: List<DiscoverableApp> = emptyList(),
    val showAddGameSheet: Boolean = false,
    // Database search & filters
    val searchQuery: String = "",
    val selectedBrandFilter: String? = null,
    val selectedFormFilter: FormFactor? = null,
    val detailDevice: DeviceProfile? = null,
    // Dialogs
    val showConfirmBaselineDialog: Boolean = false,
    val pendingExtremeDpi: Int? = null,
    val acknowledgedExtremeDpi: Boolean = false,
    val showSaveProfileDialog: Boolean = false,
) {
    val activeDevice: DeviceProfile? get() = selectedOverrideDevice ?: autoMatchedDevice
    val isLiveTargetDevice: Boolean get() = selectedOverrideDevice == null
    val liveDeviceDisplayName: String
        get() = autoMatchedDevice?.displayName ?: scan?.resolvedDeviceName ?: "Scanning..."
    val activeDeviceKey: String
        get() = activeDevice?.id ?: "live_${scan?.manufacturer}_${scan?.model}".lowercase().replace(" ", "_")
    val currentConfirmedBaselineDp: Int? get() = confirmedBaselines[activeDeviceKey]
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val repository = DeviceRepository()
    private val scanner = DeviceScanner(application)
    private val prefs = PreferencesStore(application)
    private val launcherRepo = GameLauncherRepository(application)

    private val _uiState = MutableStateFlow(
        MainUiState(
            gameEntries = launcherRepo.defaultBuiltInGames(),
            hasOverlayPermission = Settings.canDrawOverlays(application),
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val displayManager = application.getSystemService(DisplayManager::class.java)
    private val powerManager = application.getSystemService(PowerManager::class.java)
    private val contentResolver = application.contentResolver
    private val mainHandler = Handler(Looper.getMainLooper())
    private var pendingRealtimeRescan: Runnable? = null
    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = scheduleRealtimeRescan()
        override fun onDisplayRemoved(displayId: Int) = Unit
        override fun onDisplayChanged(displayId: Int) = scheduleRealtimeRescan()
    }
    private val settingsObserver = object : ContentObserver(mainHandler) {
        override fun onChange(selfChange: Boolean) = scheduleRealtimeRescan()
    }
    private val componentCallbacks = object : ComponentCallbacks2 {
        override fun onConfigurationChanged(newConfig: Configuration) = scheduleRealtimeRescan()
        @Deprecated("Deprecated in Java")
        override fun onLowMemory() = scheduleRealtimeRescan()
        override fun onTrimMemory(level: Int) {
            if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
                scheduleRealtimeRescan()
            }
        }
    }
    private val thermalListener: PowerManager.OnThermalStatusChangedListener? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            PowerManager.OnThermalStatusChangedListener { scheduleRealtimeRescan() }
        } else null

    init {
        viewModelScope.launch {
            prefs.confirmedBaselines.collect { baselines ->
                _uiState.update { state -> recomputeReport(state.copy(confirmedBaselines = baselines)) }
            }
        }
        viewModelScope.launch {
            prefs.savedProfiles.collect { profiles ->
                _uiState.update { it.copy(savedProfiles = profiles) }
            }
        }
        viewModelScope.launch {
            prefs.crosshairConfig.collect { cfg ->
                _uiState.update { it.copy(crosshair = cfg) }
            }
        }
        viewModelScope.launch {
            prefs.gameProfiles.collect { saved ->
                val list = saved?.takeIf { it.isNotEmpty() } ?: launcherRepo.defaultBuiltInGames()
                _uiState.update { it.copy(gameEntries = list) }
                refreshInstalledGameStatus(list)
            }
        }
        registerRealtimeListeners(application)
        runDeviceScan(initial = true)
    }

    private fun registerRealtimeListeners(application: Application) {
        try {
            displayManager?.registerDisplayListener(displayListener, mainHandler)
        } catch (_: Throwable) {
        }
        try {
            application.registerComponentCallbacks(componentCallbacks)
        } catch (_: Throwable) {
        }
        try {
            contentResolver.registerContentObserver(
                Settings.System.getUriFor("pointer_speed"),
                false,
                settingsObserver,
            )
            contentResolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
                false,
                settingsObserver,
            )
        } catch (_: Throwable) {
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && thermalListener != null) {
            try {
                powerManager?.addThermalStatusListener(thermalListener)
            } catch (_: Throwable) {
            }
        }
    }

    private fun scheduleRealtimeRescan() {
        pendingRealtimeRescan?.let { mainHandler.removeCallbacks(it) }
        val task = Runnable { runDeviceScan(initial = false, silentRealtime = true) }
        pendingRealtimeRescan = task
        mainHandler.postDelayed(task, 250L)
    }

    override fun onCleared() {
        pendingRealtimeRescan?.let { mainHandler.removeCallbacks(it) }
        try { displayManager?.unregisterDisplayListener(displayListener) } catch (_: Throwable) {}
        try { getApplication<Application>().unregisterComponentCallbacks(componentCallbacks) } catch (_: Throwable) {}
        try { contentResolver.unregisterContentObserver(settingsObserver) } catch (_: Throwable) {}
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && thermalListener != null) {
            try { powerManager?.removeThermalStatusListener(thermalListener) } catch (_: Throwable) {}
        }
        super.onCleared()
    }

    fun selectTab(tab: AppTab) {
        if (tab == AppTab.CROSSHAIR) refreshOverlayPermission()
        if (tab == AppTab.LAUNCHER) refreshInstalledGameStatus(_uiState.value.gameEntries)
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun openDatabaseSection() {
        _uiState.update { it.copy(activeTab = AppTab.SCAN_DB, scanDbSection = 1) }
    }

    fun setScanDbSection(index: Int) {
        _uiState.update { it.copy(scanDbSection = index.coerceIn(0, 1)) }
    }

    fun refreshOverlayPermission() {
        val granted = Settings.canDrawOverlays(getApplication())
        _uiState.update { it.copy(hasOverlayPermission = granted) }
    }

    fun updateCrosshair(transform: (CrosshairConfig) -> CrosshairConfig) {
        val ctx = getApplication<Application>()
        val next = transform(_uiState.value.crosshair)
        _uiState.update { it.copy(crosshair = next, hasOverlayPermission = Settings.canDrawOverlays(ctx)) }
        CrosshairOverlayService.applyConfig(ctx, next)
        viewModelScope.launch {
            prefs.saveCrosshairConfig(next)
        }
    }

    fun resetCrosshairOffset() {
        updateCrosshair { it.copy(offsetXDp = 0f, offsetYDp = 0f) }
        _messages.tryEmit("Crosshair centered (0, 0 dp)")
    }

    private fun refreshInstalledGameStatus(entries: List<GameProfileEntry>) {
        val installed = entries.filter { launcherRepo.isInstalled(it.packageName) }.map { it.packageName }.toSet()
        _uiState.update { it.copy(installedGamePackages = installed) }
    }

    fun openAddGameSheet() {
        val existingPkgs = _uiState.value.gameEntries.map { it.packageName }.toSet()
        val apps = launcherRepo.discoverLaunchableApps(existingPkgs)
        _uiState.update { it.copy(discoverableApps = apps, showAddGameSheet = true) }
    }

    fun closeAddGameSheet() {
        _uiState.update { it.copy(showAddGameSheet = false) }
    }

    fun addGameToHub(app: DiscoverableApp) {
        val report = _uiState.value.report
        val entry = GameProfileEntry(
            packageName = app.packageName,
            displayName = app.label,
            isBuiltIn = false,
            boundPresetName = report?.playstyle?.label ?: "Current Setup",
            boundTargetDpi = report?.recommendedDpiDp ?: _uiState.value.inputTargetDpi,
            boundSensitivities = report?.sensitivities ?: _uiState.value.inputSensitivities,
            boundBuffer = report?.logBufferAdvice?.recommendedSize ?: "1M",
            boundCrosshairPreset = _uiState.value.crosshair.preset,
        )
        val updated = _uiState.value.gameEntries + entry
        _uiState.update { it.copy(gameEntries = updated, showAddGameSheet = false) }
        refreshInstalledGameStatus(updated)
        viewModelScope.launch { prefs.saveGameProfiles(updated) }
        _messages.tryEmit("Added ${app.label} to Game Hub")
    }

    fun removeGameFromHub(packageName: String) {
        val updated = _uiState.value.gameEntries.filterNot { it.packageName == packageName && !it.isBuiltIn }
        _uiState.update { it.copy(gameEntries = updated) }
        viewModelScope.launch { prefs.saveGameProfiles(updated) }
    }

    fun bindCurrentSetupToGame(packageName: String) {
        val state = _uiState.value
        val report = state.report ?: return
        val updated = state.gameEntries.map { entry ->
            if (entry.packageName == packageName) {
                entry.copy(
                    boundPresetName = "${report.playstyle.label} · ${report.recommendedDpiDp} dp",
                    boundTargetDpi = report.recommendedDpiDp,
                    boundSensitivities = report.sensitivities,
                    boundBuffer = report.logBufferAdvice.recommendedSize,
                    boundCrosshairPreset = state.crosshair.preset,
                )
            } else entry
        }
        _uiState.update { it.copy(gameEntries = updated) }
        viewModelScope.launch { prefs.saveGameProfiles(updated) }
        _messages.tryEmit("Bound current DPI, Sensitivity & Crosshair preset")
    }

    fun toggleGameAutoCrosshair(packageName: String, enabled: Boolean) {
        val updated = _uiState.value.gameEntries.map { entry ->
            if (entry.packageName == packageName) entry.copy(autoShowCrosshair = enabled) else entry
        }
        _uiState.update { it.copy(gameEntries = updated) }
        viewModelScope.launch { prefs.saveGameProfiles(updated) }
    }

    fun toggleGameLandscapeCheck(packageName: String, checked: Boolean) {
        val updated = _uiState.value.gameEntries.map { entry ->
            if (entry.packageName == packageName) entry.copy(landscapeChecked = checked) else entry
        }
        _uiState.update { it.copy(gameEntries = updated) }
        viewModelScope.launch { prefs.saveGameProfiles(updated) }
    }

    fun launchOrOpenStore(entry: GameProfileEntry) {
        val ctx = getApplication<Application>()
        if (entry.autoShowCrosshair && Settings.canDrawOverlays(ctx)) {
            val nextXhair = _uiState.value.crosshair.copy(
                enabled = true,
                hidden = false,
                preset = entry.boundCrosshairPreset,
            )
            updateCrosshair { nextXhair }
        }
        val launched = launcherRepo.launchGame(entry.packageName)
        if (launched) {
            val updated = _uiState.value.gameEntries.map {
                if (it.packageName == entry.packageName) it.copy(lastPlayedEpochMs = System.currentTimeMillis()) else it
            }
            _uiState.update { it.copy(gameEntries = updated) }
            viewModelScope.launch { prefs.saveGameProfiles(updated) }
            _messages.tryEmit("Launching ${entry.displayName}...")
        } else {
            launcherRepo.openStoreListing(entry.packageName)
            _messages.tryEmit("${entry.displayName} not installed — opening Store")
        }
    }

    fun runDeviceScan(initial: Boolean = false, silentRealtime: Boolean = false) {
        viewModelScope.launch {
            if (!silentRealtime) {
                _uiState.update { it.copy(isScanning = true) }
                if (!initial) delay(360)
            }
            val scan = scanner.scanNow()
            val match = repository.findMatch(scan)
            _uiState.update { current ->
                // Skip redundant state updates when nothing meaningful changed in a silent background poll
                val prev = current.scan
                if (silentRealtime && prev != null &&
                    prev.model == scan.model &&
                    prev.currentSmallestWidthDp == scan.currentSmallestWidthDp &&
                    prev.activeRefreshRateHz == scan.activeRefreshRateHz &&
                    prev.isLandscape == scan.isLandscape &&
                    prev.thermalElevated == scan.thermalElevated &&
                    prev.lowMemory == scan.lowMemory &&
                    prev.isPowerSaveMode == scan.isPowerSaveMode &&
                    prev.pointerSpeed == scan.pointerSpeed &&
                    prev.touchSlopDp == scan.touchSlopDp
                ) {
                    return@update current
                }

                val activeTarget = current.selectedOverrideDevice ?: match
                val baseKey = activeTarget?.id
                    ?: "live_${scan.manufacturer}_${scan.model}".lowercase().replace(" ", "_")
                val baseDpi = current.confirmedBaselines[baseKey]
                    ?: activeTarget?.referenceDpiDp
                    ?: scan.currentSmallestWidthDp

                // Never wipe out user manual tweaks during a silent background refresh
                val useSeedDpi = when {
                    initial -> true
                    silentRealtime -> current.selectedOverrideDevice == null && !current.isCombinedOverride
                    else -> current.selectedOverrideDevice == null
                }
                val nextTarget = if (useSeedDpi) {
                    val (sMin, sMax) = SensiCalculatorEngine.getEffectiveSafeBounds(activeTarget, scan, baseDpi)
                    baseDpi.coerceIn(sMin, sMax)
                } else current.inputTargetDpi

                val nextHudLayout = if (initial) {
                    val form = activeTarget?.formFactor ?: scan.inferredFormFactor
                    if (form == FormFactor.TABLET || scan.currentSmallestWidthDp >= 600) {
                        HudLayout.TABLET_LANDSCAPE
                    } else HudLayout.THUMB
                } else current.selectedHudLayout

                val (bundleDpi, bundleSensi) = SensiCalculatorEngine.generatePlaystyleBundle(
                    device = activeTarget,
                    scan = scan,
                    confirmedBaselineDp = current.confirmedBaselines[baseKey],
                    playstyle = current.playstyle,
                    questionnaire = current.questionnaire,
                    isLiveTargetDevice = current.selectedOverrideDevice == null,
                )
                recomputeReport(
                    current.copy(
                        isScanning = false,
                        scan = scan,
                        autoMatchedDevice = match,
                        inputTargetDpi = if (useSeedDpi) bundleDpi else nextTarget,
                        inputSensitivities = if (useSeedDpi && current.calcMode == CalcMode.COMBINED_TO_BUFFER) bundleSensi else current.inputSensitivities,
                        isCombinedOverride = if (useSeedDpi) false else current.isCombinedOverride,
                        selectedHudLayout = nextHudLayout,
                    )
                )
            }
            if (!initial && !silentRealtime) {
                _messages.tryEmit("Device updated")
            }
        }
    }

    fun useLiveScannedDevice() {
        resetToLiveScannedDevice()
        _uiState.update { it.copy(activeTab = AppTab.CALCULATOR) }
    }

    fun loadDeviceFromDatabase(device: DeviceProfile) {
        _uiState.update { current ->
            val confirmed = current.confirmedBaselines[device.id]
            val scan = current.scan ?: scanner.scanNow()
            val (sMin, sMax) = SensiCalculatorEngine.getEffectiveSafeBounds(device, scan, confirmed)
            val seedDpi = (confirmed ?: device.referenceDpiDp ?: sMin).coerceIn(sMin, sMax)
            val nextHudLayout = if (device.formFactor == FormFactor.TABLET) {
                HudLayout.TABLET_LANDSCAPE
            } else current.selectedHudLayout
            val (bundleDpi, bundleSensi) = SensiCalculatorEngine.generatePlaystyleBundle(
                device = device,
                scan = scan,
                confirmedBaselineDp = confirmed,
                playstyle = current.playstyle,
                questionnaire = current.questionnaire,
            )
            recomputeReport(
                current.copy(
                    selectedOverrideDevice = device,
                    detailDevice = null,
                    inputTargetDpi = if (current.calcMode == CalcMode.COMBINED_TO_BUFFER) bundleDpi else seedDpi,
                    inputSensitivities = if (current.calcMode == CalcMode.COMBINED_TO_BUFFER) bundleSensi else current.inputSensitivities,
                    isCombinedOverride = false,
                    selectedHudLayout = nextHudLayout,
                    acknowledgedExtremeDpi = false,
                    activeTab = AppTab.CALCULATOR,
                )
            )
        }
        _messages.tryEmit("Loaded ${device.displayName} into Calculator")
    }

    fun resetToLiveScannedDevice() {
        _uiState.update { current ->
            val scan = current.scan ?: scanner.scanNow()
            val match = current.autoMatchedDevice
            val key = match?.id ?: "live_${scan.manufacturer}_${scan.model}".lowercase().replace(" ", "_")
            val confirmed = current.confirmedBaselines[key]
            val (sMin, sMax) = SensiCalculatorEngine.getEffectiveSafeBounds(match, scan, confirmed)
            val seedDpi = (confirmed ?: scan.currentSmallestWidthDp).coerceIn(sMin, sMax)
            val (bundleDpi, bundleSensi) = SensiCalculatorEngine.generatePlaystyleBundle(
                device = match,
                scan = scan,
                confirmedBaselineDp = confirmed,
                playstyle = current.playstyle,
                questionnaire = current.questionnaire,
            )
            recomputeReport(
                current.copy(
                    selectedOverrideDevice = null,
                    inputTargetDpi = if (current.calcMode == CalcMode.COMBINED_TO_BUFFER) bundleDpi else seedDpi,
                    inputSensitivities = if (current.calcMode == CalcMode.COMBINED_TO_BUFFER) bundleSensi else current.inputSensitivities,
                    isCombinedOverride = false,
                    acknowledgedExtremeDpi = false,
                )
            )
        }
        _messages.tryEmit("Switched back to live scanned device")
    }

    fun setCalcMode(mode: CalcMode) {
        _uiState.update { current ->
            val scan = current.scan
            if (mode == CalcMode.COMBINED_TO_BUFFER && !current.isCombinedOverride && scan != null) {
                val (bundleDpi, bundleSensi) = SensiCalculatorEngine.generatePlaystyleBundle(
                    device = current.activeDevice,
                    scan = scan,
                    confirmedBaselineDp = current.currentConfirmedBaselineDp,
                    playstyle = current.playstyle,
                    questionnaire = current.questionnaire,
                )
                recomputeReport(
                    current.copy(
                        calcMode = mode,
                        inputTargetDpi = bundleDpi,
                        inputSensitivities = bundleSensi,
                        isCombinedOverride = false,
                    )
                )
            } else {
                recomputeReport(current.copy(calcMode = mode))
            }
        }
    }

    fun updateQuestionnaire(transform: (PlayerQuestionnaire) -> PlayerQuestionnaire) {
        _uiState.update { current ->
            val nextQ = transform(current.questionnaire)
            val nextStyle = nextQ.toPlaystylePreset()
            val scan = current.scan
            if (scan != null && current.calcMode == CalcMode.COMBINED_TO_BUFFER) {
                val (bundleDpi, bundleSensi) = SensiCalculatorEngine.generatePlaystyleBundle(
                    device = current.activeDevice,
                    scan = scan,
                    confirmedBaselineDp = current.currentConfirmedBaselineDp,
                    playstyle = nextStyle,
                    questionnaire = nextQ,
                )
                recomputeReport(
                    current.copy(
                        questionnaire = nextQ,
                        playstyle = nextStyle,
                        inputTargetDpi = bundleDpi,
                        inputSensitivities = bundleSensi,
                        isCombinedOverride = false,
                    )
                )
            } else {
                recomputeReport(current.copy(questionnaire = nextQ, playstyle = nextStyle))
            }
        }
    }

    fun completeQuestionnaire() {
        _uiState.update { current ->
            val scan = current.scan
            if (scan != null) {
                val (bundleDpi, bundleSensi) = SensiCalculatorEngine.generatePlaystyleBundle(
                    device = current.activeDevice,
                    scan = scan,
                    confirmedBaselineDp = current.currentConfirmedBaselineDp,
                    playstyle = current.questionnaire.toPlaystylePreset(),
                    questionnaire = current.questionnaire,
                )
                recomputeReport(
                    current.copy(
                        showQuestionnaire = false,
                        calcMode = CalcMode.COMBINED_TO_BUFFER,
                        playstyle = current.questionnaire.toPlaystylePreset(),
                        inputTargetDpi = bundleDpi,
                        inputSensitivities = bundleSensi,
                        isCombinedOverride = false,
                    )
                )
            } else {
                current.copy(showQuestionnaire = false)
            }
        }
    }

    fun reopenQuestionnaire() {
        _uiState.update { it.copy(showQuestionnaire = true, calcMode = CalcMode.COMBINED_TO_BUFFER) }
    }

    fun setPlaystyle(playstyle: PlaystylePreset) {
        _uiState.update { current ->
            val scan = current.scan
            if (current.calcMode == CalcMode.COMBINED_TO_BUFFER && scan != null) {
                val (bundleDpi, bundleSensi) = SensiCalculatorEngine.generatePlaystyleBundle(
                    device = current.activeDevice,
                    scan = scan,
                    confirmedBaselineDp = current.currentConfirmedBaselineDp,
                    playstyle = playstyle,
                    questionnaire = current.questionnaire,
                )
                recomputeReport(
                    current.copy(
                        playstyle = playstyle,
                        inputTargetDpi = bundleDpi,
                        inputSensitivities = bundleSensi,
                        isCombinedOverride = false,
                        acknowledgedExtremeDpi = false,
                    )
                )
            } else {
                recomputeReport(current.copy(playstyle = playstyle))
            }
        }
    }

    fun generatePlaystyleBundle(showMessage: Boolean = true) {
        _uiState.update { current ->
            val scan = current.scan ?: return@update current
            val (bundleDpi, bundleSensi) = SensiCalculatorEngine.generatePlaystyleBundle(
                device = current.activeDevice,
                scan = scan,
                confirmedBaselineDp = current.currentConfirmedBaselineDp,
                playstyle = current.playstyle,
                questionnaire = current.questionnaire,
            )
            recomputeReport(
                current.copy(
                    calcMode = CalcMode.COMBINED_TO_BUFFER,
                    inputTargetDpi = bundleDpi,
                    inputSensitivities = bundleSensi,
                    isCombinedOverride = false,
                    acknowledgedExtremeDpi = false,
                )
            )
        }
        if (showMessage) {
            val r = _uiState.value.report
            if (r != null) {
                val target = if (r.iosTouchMultiplier != null) {
                    "${String.format("%.2f", r.iosTouchMultiplier)}x Touch"
                } else "${r.recommendedDpiDp} dp"
                _messages.tryEmit("Master Config ready · $target · Buffer ${r.logBufferAdvice.recommendedSize}")
            }
        }
    }

    fun toggleCombinedManualOverrides() {
        _uiState.update { it.copy(showCombinedManualOverrides = !it.showCombinedManualOverrides) }
    }

    fun applyCurrentBundleToGameLauncher() {
        val state = _uiState.value
        val report = state.report ?: return
        val labelPrefix = if (report.isCustomOverride) "${report.playstyleProfileLabel} (Custom)" else report.playstyleProfileLabel
        val targetLabel = if (report.iosTouchMultiplier != null) {
            "${String.format("%.2f", report.iosTouchMultiplier)}x"
        } else "${report.recommendedDpiDp} dp"
        val presetName = "$labelPrefix · $targetLabel"
        val targetPackages = setOf("com.dts.freefireth", "com.dts.freefiremax")
        val updated = state.gameEntries.map { entry ->
            if (entry.packageName in targetPackages) {
                entry.copy(
                    boundPresetName = presetName,
                    boundTargetDpi = report.recommendedDpiDp,
                    boundSensitivities = report.sensitivities,
                    boundBuffer = report.logBufferAdvice.recommendedSize,
                    boundCrosshairPreset = state.crosshair.preset,
                )
            } else entry
        }
        _uiState.update { it.copy(gameEntries = updated) }
        viewModelScope.launch { prefs.saveGameProfiles(updated) }
        _messages.tryEmit("Applied $presetName to Free Fire & Free Fire MAX")
    }

    fun setHudLayout(layout: HudLayout) {
        _uiState.update { current -> recomputeReport(current.copy(selectedHudLayout = layout)) }
    }

    fun updateTargetDpi(dpi: Int, bypassWarningCheck: Boolean = false) {
        val current = _uiState.value
        val device = current.activeDevice
        if (device?.isAppleIos == true) return
        val clamped = dpi.coerceIn(SensiCalculatorEngine.MIN_DPI_INPUT, SensiCalculatorEngine.MAX_DPI_INPUT)
        _uiState.update { state ->
            recomputeReport(
                state.copy(
                    inputTargetDpi = clamped,
                    isCombinedOverride = state.calcMode == CalcMode.COMBINED_TO_BUFFER || state.isCombinedOverride,
                )
            )
        }
    }

    fun confirmExtremeDpiWarning() {
        val pending = _uiState.value.pendingExtremeDpi ?: return
        _uiState.update { state ->
            recomputeReport(
                state.copy(
                    pendingExtremeDpi = null,
                    acknowledgedExtremeDpi = true,
                    inputTargetDpi = pending,
                    isCombinedOverride = state.calcMode == CalcMode.COMBINED_TO_BUFFER || state.isCombinedOverride,
                )
            )
        }
    }

    fun dismissExtremeDpiWarning() {
        _uiState.update { it.copy(pendingExtremeDpi = null) }
    }

    fun updateSensitivities(transform: (SensitivityValues) -> SensitivityValues) {
        _uiState.update { state ->
            recomputeReport(
                state.copy(
                    inputSensitivities = transform(state.inputSensitivities).clamped(),
                    isCombinedOverride = state.calcMode == CalcMode.COMBINED_TO_BUFFER || state.isCombinedOverride,
                )
            )
        }
    }

    fun openConfirmBaselineDialog() {
        _uiState.update { it.copy(showConfirmBaselineDialog = true) }
    }

    fun dismissConfirmBaselineDialog() {
        _uiState.update { it.copy(showConfirmBaselineDialog = false) }
    }

    fun saveConfirmedBaseline(dpiDp: Int?) {
        val key = _uiState.value.activeDeviceKey
        viewModelScope.launch {
            prefs.setConfirmedBaseline(key, dpiDp)
            _uiState.update { it.copy(showConfirmBaselineDialog = false) }
            _messages.tryEmit(
                if (dpiDp != null) "Confirmed baseline saved: $dpiDp dp"
                else "Cleared confirmed baseline override"
            )
        }
    }

    fun openSaveProfileDialog() {
        _uiState.update { it.copy(showSaveProfileDialog = true) }
    }

    fun dismissSaveProfileDialog() {
        _uiState.update { it.copy(showSaveProfileDialog = false) }
    }

    fun saveCurrentProfile(name: String) {
        val report = _uiState.value.report ?: return
        val cleanName = name.trim().ifBlank { "${report.playstyle.label} · ${report.recommendedDpiDp} dp" }
        val profile = SavedProfile(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            deviceName = report.deviceSummaryModel,
            targetDpiDp = report.recommendedDpiDp,
            referenceDpiDp = report.referenceDpiDp,
            recommendedBuffer = report.logBufferAdvice.recommendedSize,
            sensitivities = report.sensitivities,
            modeName = report.mode.title,
            savedAtEpochMs = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            prefs.saveProfile(profile)
            _uiState.update { it.copy(showSaveProfileDialog = false) }
            _messages.tryEmit("Saved profile \"$cleanName\"")
        }
    }

    fun applySavedProfile(profile: SavedProfile) {
        _uiState.update { state ->
            recomputeReport(
                state.copy(
                    calcMode = CalcMode.COMBINED_TO_BUFFER,
                    inputTargetDpi = profile.targetDpiDp,
                    inputSensitivities = profile.sensitivities,
                    isCombinedOverride = true,
                    activeTab = AppTab.CALCULATOR,
                )
            )
        }
        _messages.tryEmit("Applied \"${profile.name}\"")
    }

    fun deleteSavedProfile(profileId: String) {
        viewModelScope.launch {
            prefs.deleteProfile(profileId)
            _messages.tryEmit("Deleted saved profile")
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setBrandFilter(brand: String?) {
        _uiState.update { it.copy(selectedBrandFilter = if (it.selectedBrandFilter == brand) null else brand) }
    }

    fun setFormFilter(formFactor: FormFactor?) {
        _uiState.update { it.copy(selectedFormFilter = if (it.selectedFormFilter == formFactor) null else formFactor) }
    }

    fun openDeviceDetail(device: DeviceProfile) {
        _uiState.update { it.copy(detailDevice = device) }
    }

    fun closeDeviceDetail() {
        _uiState.update { it.copy(detailDevice = null) }
    }

    fun getFilteredDevices(): List<DeviceProfile> {
        val s = _uiState.value
        return repository.search(
            query = s.searchQuery,
            brand = s.selectedBrandFilter,
            formFactor = s.selectedFormFilter,
        )
    }

    fun getFormattedReportText(): String {
        val report = _uiState.value.report ?: return ""
        return SensiCalculatorEngine.formatReportAsPlainText(report)
    }

    fun notifyMessage(msg: String) {
        _messages.tryEmit(msg)
    }

    private fun recomputeReport(state: MainUiState): MainUiState {
        val scan = state.scan ?: return state
        val report = SensiCalculatorEngine.buildReport(
            mode = state.calcMode,
            playstyle = state.playstyle,
            device = state.activeDevice,
            scan = scan,
            isLiveTargetDevice = state.isLiveTargetDevice,
            confirmedBaselineDp = state.currentConfirmedBaselineDp,
            inputTargetDpi = state.inputTargetDpi,
            inputSensitivities = state.inputSensitivities,
            hudLayout = state.selectedHudLayout,
            isCombinedOverride = state.isCombinedOverride,
            questionnaire = state.questionnaire,
        )
        return state.copy(report = report)
    }
}
