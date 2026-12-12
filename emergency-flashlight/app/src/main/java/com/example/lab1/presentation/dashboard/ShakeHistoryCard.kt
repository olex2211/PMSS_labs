package com.example.lab1.presentation.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.presentation.common.number
import com.example.lab1.presentation.theme.Lab1Theme

@Composable
internal fun ShakeHistoryCard(state: FlashlightUiState, onAction: (FlashlightAction) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Card(shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Shakes: ${state.shakeCount}", fontWeight = FontWeight.Bold)
                TextButton(onClick = { onAction(FlashlightAction.ClearShakes) }, enabled = state.shakeCount > 0) { Text("Clear") }
            }
            if (state.events.isEmpty()) {
                Text("Waiting for the first shake", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            } else {
                state.events.forEach { event ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(event.time, fontFamily = FontFamily.Monospace, color = colors.onSurfaceVariant)
                        Text("Shake · ${number(event.magnitudeG)} g", color = colors.primary)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ShakeHistoryCardPreview() {
    Lab1Theme { ShakeHistoryCard(FlashlightUiState()) {} }
}
