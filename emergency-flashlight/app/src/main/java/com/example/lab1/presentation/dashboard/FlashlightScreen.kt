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

internal fun number(value: Float, decimals: Int = 2) = String.format(Locale.US, "%.${decimals}f", value)

@Composable
fun FlashlightScreen(
    vm: FlashlightViewModel,
    onRequestCamera: () -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val currentRequest by rememberUpdatedState(onRequestCamera)
    LaunchedEffect(vm, owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            vm.events.collect { event ->
                when (event) {
                    is FlashlightEvent.ShowMessage -> Toast.makeText(context, event.text, Toast.LENGTH_SHORT).show()
                    FlashlightEvent.RequestCamera -> currentRequest()
                }
            }
        }
    }
    FlashlightContent(state, vm::onAction)
}

@Composable
fun FlashlightContent(state: FlashlightUiState, onAction: (FlashlightAction) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val needsPermission = !state.torch.simulated && !state.cameraPermission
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

            AiInsightsPanel(state)
            RecentReadingsCard(state)

            CloudPanel(state, onAction)

            ManualControlPanel(state, onAction)

            BlePanel(state, onAction)

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Accelerometer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(when {
                    !state.sensorAvailable -> "Unavailable"
                    state.sensorActive -> "● Live"
                    else -> "Paused"
                }, color = if (state.sensorActive) colors.primary else colors.error, style = MaterialTheme.typography.labelMedium)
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
            Text("Sensor readings stop and the flashlight turns off when the app goes into the background.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Text(state.sensorName, style = MaterialTheme.typography.labelSmall, color = colors.outline)
        }
    }
}
