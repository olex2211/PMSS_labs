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
internal fun LampGraphic(enabled: Boolean, modifier: Modifier) {
    val color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Canvas(modifier.semantics { contentDescription = if (enabled) "Light indicator is on" else "Light indicator is off" }) {
        val u = size.minDimension
        drawCircle(color.copy(alpha = if (enabled) 0.17f else 0.08f))
        drawRoundRect(color, Offset(u * 0.37f, u * 0.43f), Size(u * 0.26f, u * 0.33f), style = Stroke(u * 0.035f))
        drawLine(color, Offset(u * 0.29f, u * 0.32f), Offset(u * 0.71f, u * 0.32f), u * 0.06f, StrokeCap.Round)
        drawLine(color, Offset(u * 0.29f, u * 0.32f), Offset(u * 0.37f, u * 0.43f), u * 0.035f)
        drawLine(color, Offset(u * 0.71f, u * 0.32f), Offset(u * 0.63f, u * 0.43f), u * 0.035f)
        drawCircle(color, u * 0.03f, Offset(u * 0.5f, u * 0.55f))
        if (enabled) {
            for (i in -1..1) {
                drawLine(color, Offset(u * (0.5f + i * 0.14f), u * 0.21f), Offset(u * (0.5f + i * 0.18f), u * 0.12f), u * 0.035f, StrokeCap.Round)
            }
        }
    }
}


@Preview(showBackground=true) @Composable private fun LampGraphicPreview() { Lab1Theme { LampGraphic(true,Modifier.size(76.dp)) } }
