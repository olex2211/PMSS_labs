package com.example.lab1.presentation.analytics

import com.example.lab1.domain.repository.AppLogger
import com.example.lab1.domain.repository.SensorRepository
import com.example.lab1.domain.repository.SettingsRepository
import kotlinx.coroutines.CancellationException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab1.domain.model.StorageConfig
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Observes Room through the repository. It never reads the sensor: the Control screen writes the rows,
 * and Room's Flow pushes every change here, so the chart updates without any polling.
 */
class AnalyticsViewModel(
    private val repository: SensorRepository,
    private val settings: SettingsRepository,
    private val logger: AppLogger,
) : ViewModel() {

    private val _state = MutableStateFlow(AnalyticsState(thresholdG = settings.rules.value.thresholdG))
    val state: StateFlow<AnalyticsState> = _state.asStateFlow()
    private val _events = Channel<AnalyticsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            repository.history(StorageConfig.CHART_POINTS).collect { rows ->
                _state.update { it.withPoints(chartPoints(rows)) }
            }
        }
        viewModelScope.launch {
            repository.totalRecords.collect { total -> _state.update { it.copy(totalRecords = total) } }
        }
        viewModelScope.launch {
            repository.pending.collect { pending -> _state.update { it.copy(pending = pending) } }
        }
        viewModelScope.launch {
            repository.actuatorEvents(EVENT_ROWS).collect { rows ->
                _state.update { it.copy(events = rows.map { row -> EventRow(row.timestamp, row.source, row.action) }) }
            }
        }
    }

    /** The only entry point for the screen. */
    fun onAction(action: AnalyticsAction) {
        when (action) {
            AnalyticsAction.Opened -> _state.update { it.copy(thresholdG = settings.rules.value.thresholdG) }
            AnalyticsAction.ClearHistory -> viewModelScope.launch {
                try {
                    repository.clearHistory()
                    _events.send(AnalyticsEvent.ShowMessage("History cleared"))
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    logger.error("Analytics", "Clearing history failed", error)
                    _events.send(AnalyticsEvent.ShowMessage("Something went wrong"))
                }
            }
        }
    }

    private companion object {
        const val EVENT_ROWS = 8
    }
}
