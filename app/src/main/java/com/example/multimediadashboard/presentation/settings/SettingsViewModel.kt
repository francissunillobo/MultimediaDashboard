package com.pkg.multimediadashboard.presentation.settings

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// ── UI State ──────────────────────────────────────────────────────────────────

enum class SpeedUnit { KMH, MPH }
enum class MapTheme  { DARK, SATELLITE, TERRAIN }

data class SettingsUiState(
    val isNotificationsEnabled: Boolean = true,
    val speedUnit: SpeedUnit            = SpeedUnit.KMH,
    val mapTheme: MapTheme              = MapTheme.DARK,
    val bluetoothEnabled: Boolean       = false,
    val volume: Float                   = 0.70f,    // 0.0 – 1.0
    val brightness: Float               = 0.80f,
    val isAutoLockEnabled: Boolean      = true,
    val language: String                = "English"
)

// ── ViewModel ─────────────────────────────────────────────────────────────────

/**
 * Settings ViewModel – MVVM.
 * Each UI action is a specific function instead of a sealed-class Intent
 * (appropriate for simple toggles; MVI would be overkill here).
 */
class SettingsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun toggleNotifications()   = _uiState.update { it.copy(isNotificationsEnabled = !it.isNotificationsEnabled) }
    fun toggleBluetooth()       = _uiState.update { it.copy(bluetoothEnabled = !it.bluetoothEnabled) }
    fun toggleAutoLock()        = _uiState.update { it.copy(isAutoLockEnabled = !it.isAutoLockEnabled) }

    fun setVolume(v: Float)     = _uiState.update { it.copy(volume = v) }
    fun setBrightness(b: Float) = _uiState.update { it.copy(brightness = b) }
    fun setSpeedUnit(u: SpeedUnit) = _uiState.update { it.copy(speedUnit = u) }
    fun setMapTheme(t: MapTheme)   = _uiState.update { it.copy(mapTheme = t) }
}
