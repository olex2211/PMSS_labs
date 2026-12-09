package com.example.lab1.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab1.domain.model.RuleSettings
import com.example.lab1.domain.repository.*
import com.example.lab1.domain.rule.ThresholdValidator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SettingsViewModel(private val settings: SettingsRepository, private val logger: AppLogger) : ViewModel() {
    private val initial = settings.rules.value
    private val mutableState = MutableStateFlow(SettingsState(initial.thresholdG.toString(), initial.thresholdG,
        automatic = initial.automatic, vibrationEnabled = initial.vibrationEnabled, bleAutomationEnabled = initial.bleAutomationEnabled))
    val state = mutableState.asStateFlow()
    private val messages = Channel<SettingsEvent>(Channel.BUFFERED)
    val events = messages.receiveAsFlow()
    fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.ThresholdTextChanged -> mutableState.update { it.copy(thresholdText=action.value.take(64), thresholdError=null) }
            is SettingsAction.AutomaticChanged -> mutableState.update { it.copy(automatic=action.enabled) }
            is SettingsAction.VibrationChanged -> mutableState.update { it.copy(vibrationEnabled=action.enabled) }
            is SettingsAction.BleAutomationChanged -> mutableState.update { it.copy(bleAutomationEnabled=action.enabled) }
            SettingsAction.Save -> save()
            SettingsAction.Reset -> { mutableState.value = SettingsState(); save() }
        }
    }
    private fun save() {
        if (state.value.saving) return
        val draft=state.value
        val validation=ThresholdValidator.validate(draft.thresholdText)
        if (!validation.isValid) { mutableState.update { it.copy(thresholdError=validation.error) }; return }
        mutableState.update { it.copy(saving=true) }
        viewModelScope.launch {
            try {
                val rule=RuleSettings(validation.value!!,draft.automatic,draft.vibrationEnabled,draft.bleAutomationEnabled)
                settings.save(rule)
                mutableState.update { it.copy(thresholdG=rule.thresholdG,thresholdText=rule.thresholdG.toString(),thresholdError=null) }
                messages.send(SettingsEvent.ShowMessage("Smart rule saved"))
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) { logger.error("FlashlightSettings","Save failed",error); messages.send(SettingsEvent.ShowMessage("Something went wrong"))
            } finally { mutableState.update { it.copy(saving=false) } }
        }
    }
}
