package com.example.lab1.presentation.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.presentation.common.number
import com.example.lab1.presentation.theme.Lab1Theme

@Composable
internal fun AccelerationMeter(value: Float, threshold: Float) {
    val color = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant
    Canvas(Modifier.fillMaxWidth().height(22.dp).semantics { contentDescription = "Acceleration ${number(value)} g, threshold ${number(threshold)} g" }) {
        val y = size.height / 2
        drawLine(track, Offset(0f, y), Offset(size.width, y), strokeWidth = 12.dp.toPx(), cap = StrokeCap.Round)
        if (value > 0) drawLine(color, Offset(0f, y), Offset(size.width * (value / 4f).coerceIn(0f, 1f), y), strokeWidth = 12.dp.toPx(), cap = StrokeCap.Round)
        val x = size.width * threshold / 4f
        drawLine(Color.White, Offset(x, 0f), Offset(x, size.height), strokeWidth = 2.dp.toPx())
    }
}

@Preview(showBackground=true) @Composable private fun AccelerationMeterPreview() { Lab1Theme { AccelerationMeter(1f,2.5f) } }
