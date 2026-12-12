package com.example.lab1.presentation.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.data.remote.CloudConfig
import com.example.lab1.presentation.theme.Lab1Theme

@Composable
internal fun ManualControlPanel(state: FlashlightUiState, onAction: (FlashlightAction) -> Unit) {
    Card(shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Actuators · cloud control", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Button, cloud and BLE commands apply in arrival order. A shake turns the light on and never off.",
                style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { onAction(FlashlightAction.TestVibration) }, enabled = state.vibratorAvailable,
                modifier = Modifier.fillMaxWidth()) {
                Text(if (state.vibratorAvailable) "Test vibration" else "Vibrator unavailable")
            }
            Text("Last change: " + (state.lastLightSource?.let { "${it.name} · ${state.lastLightTime}" } ?: "none yet"),
                fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
            Text("Cloud control/flashlight: " + when (state.cloudCommand) {
                true -> "ON"
                false -> "OFF"
                null -> "not set"
            }, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
            Text("Polled every ${CloudConfig.COMMAND_POLL_MS / 1000} s while the app is open and online.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider()
            Text("Actuator log", fontWeight = FontWeight.Bold)
            if (state.actuatorLog.isEmpty()) Text("No actuator events yet", style = MaterialTheme.typography.bodySmall)
            state.actuatorLog.asReversed().take(6).forEach { entry ->
                Text("${entry.time} ${entry.message}", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Preview(showBackground=true) @Composable private fun ManualControlPanelPreview() { Lab1Theme { ManualControlPanel(FlashlightUiState()) {} } }
