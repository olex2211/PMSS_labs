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
internal fun AiInsightsPanel(state: FlashlightUiState) {
    val colors = MaterialTheme.colorScheme
    Card(shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("AI Insights · on-device", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("TensorFlow Lite · UCI HAR activity model · no network", style = MaterialTheme.typography.bodySmall)
            when {
                state.modelError != null -> Text("Model unavailable: ${state.modelError}", color = colors.error)
                !state.modelReady -> Text("Loading model…", color = colors.onSurfaceVariant)
                !state.sensorActive -> Text("Sensors are paused", color = colors.onSurfaceVariant)
                state.activity == null -> {
                    Text("Collecting window: ${state.windowFill}/${ImuWindowBuilder.WINDOW}", fontFamily = FontFamily.Monospace)
                    LinearProgressIndicator(progress = { state.windowFill / ImuWindowBuilder.WINDOW.toFloat() }, modifier = Modifier.fillMaxWidth())
                }
                else -> {
                    Text("Current Activity: ${state.activity.label} (${(state.activityConfidence * 100).toInt()}%)",
                        style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = colors.primary)
                    Activity.entries.forEachIndexed { i, a ->
                        val p = state.activityScores.getOrElse(i) { 0f }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(a.label, Modifier.width(132.dp), style = MaterialTheme.typography.bodySmall)
                            LinearProgressIndicator(progress = { p.coerceIn(0f, 1f) }, modifier = Modifier.weight(1f))
                            Text("${(p * 100).toInt()}%", Modifier.width(40.dp), style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
            Text("Recording to Room every ${state.recordIntervalMs} ms" + if (state.recordIntervalMs < 1000) " (walking)" else "",
                style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
            Text("The model recognises activity only. The light is still driven by the shake threshold.",
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}

@Preview(showBackground=true) @Composable private fun AiInsightsPanelPreview() { Lab1Theme { AiInsightsPanel(FlashlightUiState(modelReady=true,activity=Activity.Sitting,activityConfidence=0.88f)) } }
