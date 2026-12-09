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
internal fun CloudPanel(state: FlashlightUiState, onAction: (FlashlightAction) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val statusColor = when (state.syncStatus) {
        SyncStatus.Synced -> Color(0xFF3DDC84)
        SyncStatus.Pending -> Color(0xFFFF5252)
        SyncStatus.Syncing -> Color(0xFFFFC107)
        SyncStatus.Idle -> colors.outline
    }
    val statusText = when (state.syncStatus) {
        SyncStatus.Synced -> "Synced"
        SyncStatus.Pending -> "Pending · ${state.pendingCount} queued"
        SyncStatus.Syncing -> "Syncing"
        SyncStatus.Idle -> if (state.cloudEnabled) "Waiting for data" else "Cloud sync is off"
    }
    Card(shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Cloud sync · Firebase", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("REST over HTTPS · unsynced Room rows every 5 s and on every shake", style = MaterialTheme.typography.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Canvas(Modifier.size(14.dp).semantics { contentDescription = "Cloud status: $statusText" }) { drawCircle(statusColor) }
                Text(statusText, fontWeight = FontWeight.SemiBold, color = statusColor)
            }
            Text("Network: " + if (state.online) "online" else "offline", style = MaterialTheme.typography.bodyMedium)
            Text("Sent: ${state.uploadedCount}" + (state.lastCloudKey?.let { " · last key $it · ${state.lastSyncTime}" } ?: ""),
                style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Send readings to the cloud", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                Switch(checked = state.cloudEnabled, onCheckedChange = { onAction(FlashlightAction.CloudEnabledChanged(it)) },
                    modifier = Modifier.semantics { contentDescription = "Send readings to the cloud" })
            }
            Button(onClick = { onAction(FlashlightAction.SyncNow) }, enabled = state.cloudEnabled, modifier = Modifier.fillMaxWidth()) {
                Text("Send now")
            }
        }
    }
}


@Preview(showBackground=true) @Composable private fun CloudPanelPreview() { Lab1Theme { CloudPanel(FlashlightUiState()) {} } }
