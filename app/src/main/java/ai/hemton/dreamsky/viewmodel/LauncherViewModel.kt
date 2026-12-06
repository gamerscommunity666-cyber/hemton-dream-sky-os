package ai.hemton.dreamsky.viewmodel

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ai.hemton.dreamsky.data.AppInfo
import ai.hemton.dreamsky.data.AppRepository
import ai.hemton.dreamsky.data.LaunchAiOutcome
import ai.hemton.dreamsky.system.SystemControlState
import ai.hemton.dreamsky.system.SystemController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class ActiveOverlay {
    NONE,
    APP_LIBRARY,
    ENTERTAINMENT,
    CONTROL_CENTER,
    HEMTON_VOICE_SHEET
}

data class ClockUiState(
    val timeText: String = "",
    val dateText: String = "",
    val greeting: String = "Dream Sky",
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)
    val systemController = SystemController(application)

    private val _allApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val allApps: StateFlow<List<AppInfo>> = _allApps.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredApps: StateFlow<List<AppInfo>> = combine(_allApps, _searchQuery) { apps, query ->
        if (query.isBlank()) {
            apps
        } else {
            val q = query.trim().lowercase()
            apps.filter {
                it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val entertainmentApps: StateFlow<List<AppInfo>> = combine(_allApps) { (apps) ->
        apps.filter { it.isEntertainment }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dockApps: StateFlow<List<AppInfo>> = combine(_allApps) { (apps) ->
        val priorityKeywords = listOf("dialer", "phone", "contacts", "messaging", "mms", "messages", "chrome", "browser", "camera")
        val picked = mutableListOf<AppInfo>()
        for (kw in priorityKeywords) {
            val match = apps.firstOrNull { app ->
                app !in picked && (app.packageName.lowercase().contains(kw) || app.label.lowercase().contains(kw))
            }
            if (match != null && picked.size < 4) {
                picked.add(match)
            }
        }
        if (picked.size < 4) {
            for (app in apps) {
                if (app !in picked) {
                    picked.add(app)
                    if (picked.size == 4) break
                }
            }
        }
        picked
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeOverlay = MutableStateFlow(ActiveOverlay.NONE)
    val activeOverlay: StateFlow<ActiveOverlay> = _activeOverlay.asStateFlow()

    private val _clockState = MutableStateFlow(buildClockState())
    val clockState: StateFlow<ClockUiState> = _clockState.asStateFlow()

    private val _controlState = MutableStateFlow(systemController.readCurrentState())
    val controlState: StateFlow<SystemControlState> = _controlState.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents = _toastEvents.asSharedFlow()

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshApps(forceRefresh = true)
        }
    }

    init {
        refreshApps(forceRefresh = false)
        registerPackageChanges()
        startClockTicker()
    }

    private fun registerPackageChanges() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        getApplication<Application>().registerReceiver(packageReceiver, filter)
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (isActive) {
                _clockState.value = buildClockState()
                delay(15_000L)
            }
        }
    }

    private fun buildClockState(): ClockUiState {
        val now = LocalDateTime.now()
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
        val dateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())

        val greeting = when (now.hour) {
            in 5..11 -> "Morning Sky"
            in 12..16 -> "Clear Horizon"
            in 17..20 -> "Golden Cloud"
            else -> "Starlight Drift"
        }

        val batteryIntent = getApplication<Application>().registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        return ClockUiState(
            timeText = now.format(timeFormatter),
            dateText = now.format(dateFormatter),
            greeting = greeting,
            batteryPercent = pct,
            isCharging = charging
        )
    }

    fun refreshApps(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _allApps.value = repository.loadInstalledApps(forceRefresh)
        }
    }

    fun refreshSystemControls() {
        _controlState.value = systemController.readCurrentState()
        _clockState.value = buildClockState()
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setOverlay(overlay: ActiveOverlay) {
        if (overlay == ActiveOverlay.CONTROL_CENTER) {
            refreshSystemControls()
        }
        if (overlay != ActiveOverlay.APP_LIBRARY) {
            _searchQuery.value = ""
        }
        _activeOverlay.value = overlay
    }

    fun dismissOverlay() {
        _searchQuery.value = ""
        _activeOverlay.value = ActiveOverlay.NONE
    }

    fun launchApp(app: AppInfo) {
        val result = repository.launchApp(app)
        result.onSuccess {
            dismissOverlay()
        }.onFailure { err ->
            _toastEvents.tryEmit(err.message ?: "Unable to launch ${app.label}")
        }
    }

    fun onOrbSingleTap() {
        _activeOverlay.value = ActiveOverlay.HEMTON_VOICE_SHEET
    }

    fun onOrbDoubleTap() {
        when (val outcome = repository.launchHemtonAiOrFallback()) {
            is LaunchAiOutcome.LaunchedApp -> {
                dismissOverlay()
            }
            LaunchAiOutcome.LaunchedSystemVoice -> {
                dismissOverlay()
            }
            LaunchAiOutcome.Unavailable -> {
                _activeOverlay.value = ActiveOverlay.HEMTON_VOICE_SHEET
                _toastEvents.tryEmit("Hemton AI app not installed — opened Hemton Sky Assistant")
            }
        }
    }

    fun triggerSystemVoiceFallback() {
        val outcome = repository.launchHemtonAiOrFallback()
        if (outcome is LaunchAiOutcome.Unavailable) {
            _toastEvents.tryEmit("No system voice service available on this device")
        }
    }

    fun updateVolume(fraction: Float) {
        systemController.setMediaVolume(fraction)
        _controlState.value = _controlState.value.copy(volumeFraction = fraction.coerceIn(0f, 1f))
    }

    fun updateBrightness(fraction: Float) {
        val updated = systemController.setScreenBrightness(fraction)
        if (updated) {
            _controlState.value = _controlState.value.copy(
                brightnessFraction = fraction.coerceIn(0.05f, 1f),
                canWriteBrightness = true
            )
        } else {
            _toastEvents.tryEmit("Grant 'Modify system settings' to control brightness")
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            getApplication<Application>().unregisterReceiver(packageReceiver)
        } catch (_: Exception) {
        }
    }
}

