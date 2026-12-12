package com.example.lab1.presentation.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab1.presentation.common.number
import com.example.lab1.presentation.theme.Lab1Theme

@Composable
internal fun AxisValue(axis: String, value: Float, hasReading: Boolean, color: Color, modifier: Modifier) {
    Column(modifier.background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(axis, color = color, fontWeight = FontWeight.Bold)
        Text(if (hasReading) number(value) else "—", fontSize = 21.sp, fontFamily = FontFamily.Monospace, maxLines = 1)
        Text("m/s²", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        // Signed bars also react to tilt while the total acceleration stays near 1 g.
        Canvas(Modifier.fillMaxWidth().height(6.dp)) {
            drawLine(color.copy(alpha = 0.16f), Offset(0f, size.height / 2), Offset(size.width, size.height / 2), strokeWidth = size.height, cap = StrokeCap.Round)
            drawLine(color, Offset(size.width / 2, size.height / 2), Offset(size.width / 2 + size.width / 2 * (value / 20f).coerceIn(-1f, 1f), size.height / 2), strokeWidth = size.height, cap = StrokeCap.Round)
        }
    }
}

@Preview(showBackground=true) @Composable private fun AxisValuePreview() { Lab1Theme { AxisValue("X",1f,true,Color.Green,Modifier) } }
