package com.example.lab1.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab1.domain.model.RuleSettings
import com.example.lab1.domain.repository.AppLogger
import com.example.lab1.domain.repository.SettingsRepository
import com.example.lab1.domain.rule.ThresholdValidator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settings: SettingsRepository,
    private val logger: AppLogger,
) : ViewModel() {
    private val mutableState = MutableStateFlow(settings.rules.value.toUiState())
    val state = mutableState.asStateFlow()
    private val messages = Channel<SettingsEvent>(Channel.BUFFERED)
    val events = messages.receiveAsFlow()

    init {
        // Dashboard can also change the saved rule while this tab is hidden.
        viewModelScope.launch {
            settings.rules.collect { rule ->
                mutableState.update { rule.toUiState().copy(saving = it.saving) }
            }
        }
    }

    fun onAction(action: SettingsAction) {
        if (state.value.saving) return
        when (action) {
            is SettingsAction.ThresholdTextChanged -> mutableState.update {
                it.copy(thresholdText = action.value.take(64), thresholdError = null)
            }
            is SettingsAction.AutomaticChanged -> mutableState.update { it.copy(automatic = action.enabled) }
            is SettingsAction.VibrationChanged -> mutableState.update { it.copy(vibrationEnabled = action.enabled) }
            is SettingsAction.BleAutomationChanged -> mutableState.update { it.copy(bleAutomationEnabled = action.enabled) }
            SettingsAction.Reset -> save(RuleSettings())
            SettingsAction.Save -> {
                val draft = state.value
                val validation = ThresholdValidator.validate(draft.thresholdText)
                val threshold = validation.value
                if (threshold == null) {
                    mutableState.update { it.copy(thresholdError = validation.error) }
                    return
                }
                save(RuleSettings(threshold, draft.automatic, draft.vibrationEnabled, draft.bleAutomationEnabled))
            }
        }
    }

    private fun save(rule: RuleSettings) {
        mutableState.update { it.copy(saving = true) }
        viewModelScope.launch {
            try {
                settings.save(rule)
                mutableState.value = settings.rules.value.toUiState()
                messages.send(SettingsEvent.ShowMessage("Smart rule saved"))
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                logger.error("FlashlightSettings", "Save failed", error)
                messages.send(SettingsEvent.ShowMessage("Something went wrong"))
            } finally {
                mutableState.update { it.copy(saving = false) }
            }
        }
    }

    private fun RuleSettings.toUiState() = SettingsState(
        thresholdText = thresholdG.toString(),
        thresholdG = thresholdG,
        automatic = automatic,
        vibrationEnabled = vibrationEnabled,
        bleAutomationEnabled = bleAutomationEnabled,
    )
}
