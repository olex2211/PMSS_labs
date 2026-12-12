package com.example.lab1.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.presentation.theme.Lab1Theme

@Composable
fun SettingsContent(state: SettingsState, onAction: (SettingsAction) -> Unit) {
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Smart rule", style = MaterialTheme.typography.headlineLarge)
        Text("Choose when a shake should turn on the light. Saved settings survive a restart.")
        Card {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Active threshold: ${state.thresholdG} g", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = state.thresholdText,
                    onValueChange = { onAction(SettingsAction.ThresholdTextChanged(it)) },
                    label = { Text("Shake threshold, g") },
                    supportingText = { Text(state.thresholdError ?: "Allowed range: 1.5–3.5 g. Comma or decimal point.") },
                    isError = state.thresholdError != null,
                    enabled = !state.saving,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                SettingsToggle("Automatic light", state.automatic, !state.saving) {
                    onAction(SettingsAction.AutomaticChanged(it))
                }
                SettingsToggle("Vibration feedback", state.vibrationEnabled, !state.saving) {
                    onAction(SettingsAction.VibrationChanged(it))
                }
                SettingsToggle("Control mock lamp", state.bleAutomationEnabled, !state.saving) {
                    onAction(SettingsAction.BleAutomationChanged(it))
                }
                Button(
                    onClick = { onAction(SettingsAction.Save) },
                    enabled = !state.saving,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (state.saving) "Saving…" else "Save smart rule")
                }
                TextButton(onClick = { onAction(SettingsAction.Reset) }, enabled = !state.saving) {
                    Text("Restore defaults")
                }
            }
        }
        Text(
            "Noise protection uses hysteresis and a 1-second cooldown. Repeated shakes never turn the light off.",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() {
    Lab1Theme { SettingsContent(SettingsState()) {} }
}

@Preview(showBackground = true)
@Composable
private fun InvalidSettingsPreview() {
    Lab1Theme { SettingsContent(SettingsState(thresholdText = "abc", thresholdError = "Enter a number")) {} }
}
