package com.example.lab1.presentation.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.presentation.common.InfoRow
import com.example.lab1.presentation.common.ScreenHeader
import com.example.lab1.presentation.common.SectionCard
import com.example.lab1.presentation.common.number
import com.example.lab1.presentation.theme.Lab1Theme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AnalyticsContent(state: AnalyticsState, onAction: (AnalyticsAction) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(modifier = Modifier.fillMaxSize(), color = colors.background) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ScreenHeader("Analytics", "History", "Newest readings stored in Room")

            SectionCard("Acceleration magnitude, g") {
                if (state.points.isEmpty()) {
                    Text("No readings yet. Open the Dashboard tab and move the device.", color = colors.onSurfaceVariant)
                } else {
                    AccelerationChart(state.points, Modifier.fillMaxWidth().height(240.dp))
                }
                Text("Last ${state.points.size} points, one per second (four per second while walking), plus every shake. Shake threshold: ${number(state.thresholdG, 1)} g.",
                    style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }

            SectionCard("Statistics") {
                InfoRow("Minimum / maximum", "${number(state.minG)} / ${number(state.maxG)} g")
                InfoRow("Average", "${number(state.averageG)} g")
                InfoRow("Shakes in the window", state.shakesInWindow.toString())
                InfoRow("Rows in the database", state.totalRecords.toString())
                InfoRow("Waiting for the cloud", state.pending.toString())
            }

            SectionCard("Actuator events") {
                if (state.events.isEmpty()) {
                    Text("No events yet", style = MaterialTheme.typography.bodySmall)
                }
                val format = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
                state.events.forEach { event ->
                    Text("${format.format(Date(event.timestamp))}  ${event.action} (${event.source})",
                        fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                }
            }

            OutlinedButton(onClick = { onAction(AnalyticsAction.ClearHistory) }, modifier = Modifier.fillMaxWidth()) {
                Text("Clear history")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AnalyticsPreview() {
    Lab1Theme { AnalyticsContent(AnalyticsState()) {} }
}
