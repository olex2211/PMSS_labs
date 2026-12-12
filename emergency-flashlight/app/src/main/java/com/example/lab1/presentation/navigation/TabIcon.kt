package com.example.lab1.presentation.navigation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.presentation.theme.Lab1Theme

@Composable
internal fun TabIcon(chart: Boolean) {
    val color = LocalContentColor.current
    Canvas(Modifier.size(22.dp)) {
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        if (chart) {
            val path = Path().apply {
                moveTo(size.width * 0.05f, size.height * 0.75f)
                lineTo(size.width * 0.35f, size.height * 0.35f)
                lineTo(size.width * 0.6f, size.height * 0.6f)
                lineTo(size.width * 0.95f, size.height * 0.15f)
            }
            drawPath(path, color, style = stroke)
        } else {
            drawCircle(color, radius = size.minDimension * 0.42f, style = stroke)
            drawLine(color, Offset(size.width / 2, size.height * 0.28f), Offset(size.width / 2, size.height * 0.55f),
                strokeWidth = stroke.width, cap = StrokeCap.Round)
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun TabIconPreview() {
    Lab1Theme { TabIcon(chart = true) }
}
