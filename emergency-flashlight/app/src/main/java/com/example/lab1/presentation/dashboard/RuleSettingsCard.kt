package com.example.lab1.presentation.dashboard
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
@Composable
fun RuleSettingsCard(state: FlashlightUiState, onAction: (FlashlightAction)->Unit) {
 Card { Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
 Text("Smart rule",style=MaterialTheme.typography.titleLarge)
 Text("Shake sensitivity · active ${state.thresholdG} g")
 OutlinedTextField(value=state.thresholdText,onValueChange={onAction(FlashlightAction.ThresholdTextChanged(it))},label={Text("Threshold, g (1.5–3.5)")},isError=state.thresholdError!=null,singleLine=true,modifier=Modifier.fillMaxWidth())
 state.thresholdError?.let { Text(it,color=MaterialTheme.colorScheme.error) }
 Button(onClick={onAction(FlashlightAction.SaveThreshold)}) { Text("Apply threshold") }
 Row { Text("Vibrate on shake",Modifier.weight(1f)); Switch(state.vibrationEnabled,{onAction(FlashlightAction.VibrationChanged(it))}) }
 Row { Text("Control mock lamp",Modifier.weight(1f)); Switch(state.bleAutomationEnabled,{onAction(FlashlightAction.BleAutomationChanged(it))}) }
 } }
}
@Preview(showBackground=true) @Composable private fun RuleSettingsPreview() { MaterialTheme { RuleSettingsCard(FlashlightUiState()) {} } }
