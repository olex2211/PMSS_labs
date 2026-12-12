package com.example.lab1

import com.example.lab1.presentation.navigation.AppRoot
import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import org.koin.androidx.viewmodel.ext.android.viewModel
import com.example.lab1.presentation.analytics.AnalyticsViewModel
import com.example.lab1.presentation.dashboard.FlashlightViewModel
import com.example.lab1.presentation.dashboard.FlashlightAction
import com.example.lab1.presentation.theme.Lab1Theme

class MainActivity : ComponentActivity() {
    private val model: FlashlightViewModel by viewModel()
    private val analytics: AnalyticsViewModel by viewModel()
    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        model.onAction(FlashlightAction.PermissionResult)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab1Theme {
                AppRoot(model, analytics, onRequestCamera = { permission.launch(Manifest.permission.CAMERA) })
            }
        }
    }

    override fun onResume() {
        super.onResume()
        model.onAction(FlashlightAction.Start)
    }

    override fun onPause() {
        model.onAction(FlashlightAction.Stop)
        super.onPause()
    }
}
