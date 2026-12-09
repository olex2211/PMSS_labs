package com.example.lab1.presentation.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.presentation.theme.Lab1Theme

@Composable
fun StatusChip(text: String, active: Boolean = true, warning: Boolean = false, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val foreground = when { warning -> colors.error; active -> colors.primary; else -> colors.onSurfaceVariant }
    val background = when { warning -> colors.errorContainer; active -> colors.primaryContainer; else -> colors.surfaceVariant }
    Surface(modifier, color = background, contentColor = foreground, shape = RoundedCornerShape(50)) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Canvas(Modifier.size(6.dp)) { drawCircle(foreground) }
            Text(text, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Preview(showBackground = true)
@Composable private fun StatusChipPreview() { Lab1Theme { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { StatusChip("Live"); StatusChip("Offline", active = false); StatusChip("Pending", warning = true) } } }
