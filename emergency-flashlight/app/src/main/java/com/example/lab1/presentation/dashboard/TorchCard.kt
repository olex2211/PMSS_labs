package com.example.lab1.presentation.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.presentation.theme.Lab1Theme

@Composable
internal fun TorchCard(state: FlashlightUiState, onAction: (FlashlightAction) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val needsPermission = !state.torch.simulated && !state.cameraPermission
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = colors.surface)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LampGraphic(state.torch.enabled, Modifier.size(76.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(if (state.torch.enabled) "Light is on" else "Light is off", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(if (state.torch.simulated) "Simulation · device has no flash" else "Camera flash", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
            }
            if (needsPermission) {
                Text("Grant camera access to control the hardware flashlight.", style = MaterialTheme.typography.bodySmall)
                Button(onClick = { onAction(FlashlightAction.RequestCamera) }, modifier = Modifier.fillMaxWidth()) { Text("Grant camera access") }
            } else {
                Button(onClick = { onAction(FlashlightAction.ToggleLight) }, enabled = state.torch.available, modifier = Modifier.fillMaxWidth()) {
                    Text(if (state.torch.enabled) "Turn off flashlight" else "Turn on flashlight")
                }
            }
            state.torch.error?.let { Text(it, color = colors.error, style = MaterialTheme.typography.bodySmall) }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("Turn on automatically when shaken", style = MaterialTheme.typography.titleSmall)
                    Text("Only while the app is open", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                Switch(checked = state.automatic, onCheckedChange = { onAction(FlashlightAction.AutomaticChanged(it)) }, enabled = state.sensorAvailable,
                    modifier = Modifier.semantics { contentDescription = "Turn on automatically when shaken" })
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TorchCardPreview() {
    Lab1Theme { TorchCard(FlashlightUiState()) {} }
}
