package com.example.lab1.presentation.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import android.widget.Toast
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab1.domain.repository.ConnectionStatus
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab1.domain.rule.ShakeDetector
import com.example.lab1.domain.model.Activity
import com.example.lab1.domain.rule.ImuWindowBuilder
import com.example.lab1.data.remote.CloudConfig
import com.example.lab1.presentation.theme.Lab1Theme
import java.util.Locale

@Composable
internal fun BlePanel(state: FlashlightUiState, onAction: (FlashlightAction) -> Unit) {
    val connected = state.connection == ConnectionStatus.Connected
    val idle = state.connection == ConnectionStatus.Disconnected
    Card(shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("BLE · virtual smart hub", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Mock service · Bluetooth radio is not used", style = MaterialTheme.typography.bodySmall)
            Text(when {
                state.scanning -> "Scanning · searching for devices"
                connected && state.transferring -> "Connected · Data Transfer"
                else -> state.connection.name
            }, color = MaterialTheme.colorScheme.primary)
            if (state.scanning || state.connection == ConnectionStatus.Connecting || state.transferring) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
            Button(onClick = { onAction(FlashlightAction.Scan) }, enabled = idle && !state.scanning,
                modifier = Modifier.fillMaxWidth()) { Text("Search for devices") }
            state.devices.forEach { device ->
                Text(device.name, fontWeight = FontWeight.SemiBold)
                Text(device.id, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = { onAction(FlashlightAction.Connect(device)) },
                    enabled = idle && !state.scanning) { Text("Connect") }
            }
            if (state.connection != ConnectionStatus.Disconnected) {
                OutlinedButton(onClick = { onAction(FlashlightAction.Disconnect) }) { Text("Disconnect") }
            }
            Text("Hub state: " + when (state.remoteLight) { true -> "ON"; false -> "OFF"; null -> "unknown" })
            val ready = connected && !state.transferring
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onAction(FlashlightAction.SendLight(true)) }, enabled = ready) { Text("BLE ON") }
                Button(onClick = { onAction(FlashlightAction.SendLight(false)) }, enabled = ready) { Text("BLE OFF") }
            }
            OutlinedButton(onClick = { onAction(FlashlightAction.ReadStatus) }, enabled = ready) { Text("Read status") }
            OutlinedButton(onClick = { onAction(FlashlightAction.SendReading) }, enabled = ready && state.hasReading) {
                Text("Send current reading")
            }
            Text("A shake automatically sends X/Y/Z and g to the connected hub. BLE ON/OFF returns a notification and controls this flashlight.",
                style = MaterialTheme.typography.bodySmall)
            HorizontalDivider()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("BLE terminal", fontWeight = FontWeight.Bold)
                TextButton(onClick = { onAction(FlashlightAction.ClearTerminal) }) { Text("Clear terminal") }
            }
            if (state.terminal.isEmpty()) Text("No data exchanged yet", style = MaterialTheme.typography.bodySmall)
            Column(Modifier.fillMaxWidth().heightIn(max = 220.dp).verticalScroll(rememberScrollState())) {
                state.terminal.asReversed().forEach { entry ->
                    Text("${entry.time} ${entry.message}", fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 6.dp))
                }
            }
        }
    }
}


@Preview(showBackground=true) @Composable private fun BlePanelPreview() { Lab1Theme { BlePanel(FlashlightUiState()) {} } }
