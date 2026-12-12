package com.example.lab1.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.lab1.presentation.analytics.AnalyticsScreen
import com.example.lab1.presentation.analytics.AnalyticsViewModel
import com.example.lab1.presentation.dashboard.FlashlightScreen
import com.example.lab1.presentation.dashboard.FlashlightViewModel
import com.example.lab1.presentation.settings.SettingsScreen
import com.example.lab1.presentation.settings.SettingsViewModel
import org.koin.androidx.compose.koinViewModel

/** Three tabs without a navigation library: the tab index is the only navigation state. */
@Composable
fun AppRoot(flashlight: FlashlightViewModel, analytics: AnalyticsViewModel, onRequestCamera: () -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = tab == 0, onClick = { tab = 0},
                    icon = { TabIcon(chart = false) }, label = { Text("Dashboard") })
                NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Text("⚙") }, label = { Text("Settings") })
                NavigationBarItem(selected = tab == 1, onClick = { tab = 1 },
                    icon = { TabIcon(chart = true) }, label = { Text("Analytics") })
            }
        },
    ) { padding ->
        // The screens add safeDrawingPadding themselves, so the insets used by the bars are marked as consumed.
        Box(Modifier.padding(padding).consumeWindowInsets(padding)) {
            when (tab) {
                0 -> FlashlightScreen(flashlight, onRequestCamera)
                1 -> AnalyticsScreen(analytics)
                else -> SettingsScreen(koinViewModel<SettingsViewModel>())
            }
        }
    }
}
