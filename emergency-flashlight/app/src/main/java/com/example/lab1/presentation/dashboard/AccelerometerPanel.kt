package com.example.lab1.presentation.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab1.domain.rule.ShakeDetector
import com.example.lab1.presentation.common.StatusChip
import com.example.lab1.presentation.common.number
import com.example.lab1.presentation.theme.Lab1Theme

@Composable
internal fun AccelerometerPanel(state: FlashlightUiState, onAction: (FlashlightAction) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Accelerometer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            StatusChip(text = when {
                !state.sensorAvailable -> "Unavailable"
                state.sensorActive -> "● Live"
                else -> "Paused"
            }, active = state.sensorActive, warning = !state.sensorAvailable)
        }
        if (!state.sensorAvailable) {
            Text("This device has no accelerometer. Use an emulator with Virtual Sensors support.", color = colors.error)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AxisValue("X", state.x, state.hasReading, Color(0xFFFFB69B), Modifier.weight(1f))
            AxisValue("Y", state.y, state.hasReading, Color(0xFFBCF36B), Modifier.weight(1f))
            AxisValue("Z", state.z, state.hasReading, Color(0xFF94CFF6), Modifier.weight(1f))
        }
        Card(shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Acceleration magnitude", style = MaterialTheme.typography.titleSmall)
                    Text(if (state.hasReading) "${number(state.magnitudeG)} g" else "— g", color = colors.primary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                AccelerationMeter(state.magnitudeG, state.thresholdG)
                Text("At rest ≈ 1 g · peak ${number(state.peakG)} g", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                Text("Shake threshold: ${number(state.thresholdG, 1)} g", fontWeight = FontWeight.SemiBold)
                Slider(
                    value = state.thresholdG,
                    onValueChange = { onAction(FlashlightAction.ThresholdChanged(it)) },
                    onValueChangeFinished = { onAction(FlashlightAction.SaveThreshold) },
                    valueRange = ShakeDetector.MIN_THRESHOLD_G..ShakeDetector.MAX_THRESHOLD_G,
                    steps = 19,
                    modifier = Modifier.semantics { contentDescription = "Shake threshold" },
                )
                Text("Tilting alone does not turn on the light. Return the phone to rest after a shake; another shake can trigger after 1 s.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AccelerometerPanelPreview() {
    Lab1Theme { AccelerometerPanel(FlashlightUiState()) {} }
}
