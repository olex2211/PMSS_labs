package com.example.lab1.presentation.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.presentation.common.number

@Composable
fun RecentReadingsCard(state: FlashlightUiState) {
 Card { Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
 Text("Latest 5 · Room",style=MaterialTheme.typography.titleLarge)
 if(state.latestRecords.isEmpty()) Text("Waiting for sensor readings")
 state.latestRecords.forEach { row ->
 Text("${java.text.SimpleDateFormat("HH:mm:ss",java.util.Locale.US).format(java.util.Date(row.timestamp))}   ${number(row.magnitudeG)} g   ${if(row.shake) "SHAKE" else "NORMAL"}   ${if(row.synced) "Synced" else "Pending"}")
 }
 } }
}
@Preview(showBackground=true) @Composable private fun RecentReadingsPreview() { MaterialTheme { RecentReadingsCard(FlashlightUiState()) } }
