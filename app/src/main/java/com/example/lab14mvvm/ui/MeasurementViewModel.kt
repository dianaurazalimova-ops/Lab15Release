package com.example.lab14mvvm.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab14mvvm.data.Measurement
import com.example.lab14mvvm.data.MeasurementRepository
import com.example.lab14mvvm.data.MeasurementStats
import com.example.lab14mvvm.domain.computeStats
import com.example.lab14mvvm.domain.filterWeak
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val DEFAULT_THRESHOLD = -80.0

data class UiState(
    val measurements: List<Measurement> = emptyList(),
    val visible: List<Measurement> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
    val statistics: MeasurementStats = computeStats(emptyList()),
    val onlyWeak: Boolean = false
)

class MeasurementViewModel(private val repo: MeasurementRepository) : ViewModel() {
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        Log.i("Lab14VM", "init ViewModel instance=${System.identityHashCode(this)}")
        viewModelScope.launch {
            repo.observe()
                .catch { e -> _state.update { it.copy(loading = false, error = e.message ?: "Ошибка чтения") } }
                .collect { items ->
                    _state.update { s ->
                        s.copy(measurements = items,
                            visible = if (s.onlyWeak) filterWeak(items, DEFAULT_THRESHOLD) else items,
                            statistics = computeStats(items), loading = false, error = null)
                    }
                }
        }
    }

    fun onAdd(value: String) {
        val dbm = value.replace(',', '.').toDoubleOrNull()
        if (dbm == null || !dbm.isFinite() || dbm !in -150.0..30.0) {
            _state.update { it.copy(error = "Введите значение от −150 до +30 дБм") }
            return
        }
        viewModelScope.launch { try { repo.insert(dbm); _state.update { it.copy(error = null) } }
            catch (e: Exception) { _state.update { it.copy(error = e.message ?: "Ошибка записи") } } }
    }
    fun onDelete(item: Measurement) = viewModelScope.launch {
        try { repo.delete(item) } catch (e: Exception) { _state.update { it.copy(error = e.message ?: "Ошибка удаления") } }
    }
    fun onFilter(weakOnly: Boolean) = _state.update { s ->
        s.copy(onlyWeak = weakOnly, visible = if (weakOnly) filterWeak(s.measurements, DEFAULT_THRESHOLD) else s.measurements)
    }
}
