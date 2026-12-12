package com.example.lab1.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FlashlightContent(state: FlashlightUiState, onAction: (FlashlightAction) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier = Modifier.fillMaxSize(), color = colors.background) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("LAB 07  /  VARIANT 16", color = colors.primary, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.5.sp)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Emergency\nFlashlight", fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 37.sp)
                Text("Shake to turn on the light", color = colors.onSurfaceVariant)
            }

            TorchCard(state, onAction)

            AiInsightsPanel(state)
            RecentReadingsCard(state)

            CloudPanel(state, onAction)

            ManualControlPanel(state, onAction)

            BlePanel(state, onAction)

            AccelerometerPanel(state, onAction)
            ShakeHistoryCard(state, onAction)
            Text("Sensor readings stop and the flashlight turns off when the app goes into the background.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Text(state.sensorName, style = MaterialTheme.typography.labelSmall, color = colors.outline)
        }
    }
}
