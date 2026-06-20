package com.pkg.multimediadashboard.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pkg.multimediadashboard.data.model.CarStats
import com.pkg.multimediadashboard.data.repository.CarRepository
import com.pkg.multimediadashboard.data.repository.FakeCarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ── UI State ──────────────────────────────────────────────────────────────────

/**
 * MVVM: the ViewModel exposes a single [StateFlow] of [DashboardUiState].
 * The Screen reads it via collectAsStateWithLifecycle() – no business logic in the UI.
 */
data class DashboardUiState(
    val stats: CarStats        = CarStats(),
    val isLoading: Boolean     = true,
    val errorMessage: String?  = null
)

// ── ViewModel ─────────────────────────────────────────────────────────────────

class DashboardViewModel(
    private val repository: CarRepository = FakeCarRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())

    /**
     * Read-only state exposed to the UI layer.
     * Backed by a [MutableStateFlow] – any update triggers recomposition only
     * in composables that read the changed fields (structural equality check).
     */
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        collectTelemetry()
    }

    private fun collectTelemetry() {
        viewModelScope.launch {
            repository.streamCarStats()
                .catch { e ->
                    // Surface the error without crashing
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
                .collect { stats ->
                    // .update {} is thread-safe and atomic
                    _uiState.update { it.copy(stats = stats, isLoading = false) }
                }
        }
    }

    /** Called from the UI when the user dismisses an error snackbar. */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
