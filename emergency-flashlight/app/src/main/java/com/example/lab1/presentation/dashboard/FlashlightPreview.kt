package com.example.lab1.presentation.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab1.presentation.theme.Lab1Theme

@Preview(showBackground = true, locale = "en", widthDp = 393, heightDp = 1400)
@Composable
internal fun FlashlightPreview() {
    Lab1Theme {
        FlashlightContent(FlashlightUiState(z = 9.81f, magnitudeG = 1f, hasReading = true, sensorActive = true)) {}
    }
}
