package com.example.lab1.presentation.settings

data class SettingsState(val thresholdText: String = "2.5", val thresholdG: Float = 2.5f,
    val thresholdError: String? = null, val automatic: Boolean = true, val vibrationEnabled: Boolean = true,
    val bleAutomationEnabled: Boolean = true, val saving: Boolean = false)
sealed interface SettingsAction {
    data class ThresholdTextChanged(val value: String) : SettingsAction
    data class AutomaticChanged(val enabled: Boolean) : SettingsAction
    data class VibrationChanged(val enabled: Boolean) : SettingsAction
    data class BleAutomationChanged(val enabled: Boolean) : SettingsAction
    data object Save : SettingsAction
    data object Reset : SettingsAction
}
sealed interface SettingsEvent { data class ShowMessage(val text: String) : SettingsEvent }
