package com.example.lab1.presentation.dashboard

import com.example.lab1.domain.rule.LightSource
import com.example.lab1.domain.rule.ShakeDetector
import com.example.lab1.domain.model.TorchState
import com.example.lab1.domain.model.Activity
import com.example.lab1.domain.repository.BleDevice
import com.example.lab1.domain.repository.ConnectionStatus
import com.example.lab1.domain.model.StorageConfig

enum class SyncStatus { Idle, Syncing, Synced, Pending }

data class ShakeEvent(val time: String = "", val magnitudeG: Float = 0f)
data class TerminalEntry(val time: String = "", val message: String = "")

data class FlashlightUiState(
    val latestRecords: List<com.example.lab1.domain.model.SensorReading> = emptyList(),
    val thresholdText: String = "2.5",
    val thresholdError: String? = null,
    val vibrationEnabled: Boolean = true,
    val bleAutomationEnabled: Boolean = true,
    val desiredLight: Boolean? = null,
    val ruleStatus: String = "NORMAL",
    val storageError: Boolean = false,
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f,
    val magnitudeG: Float = 0f,
    val peakG: Float = 0f,
    val hasReading: Boolean = false,
    val thresholdG: Float = ShakeDetector.DEFAULT_THRESHOLD_G,
    val automatic: Boolean = true,
    val sensorAvailable: Boolean = true,
    val sensorActive: Boolean = false,
    val sensorName: String = "",
    val cameraPermission: Boolean = false,
    val torch: TorchState = TorchState(simulated = true),
    val shakeCount: Int = 0,
    val events: List<ShakeEvent> = emptyList(),
    val scanning: Boolean = false,
    val devices: List<BleDevice> = emptyList(),
    val connection: ConnectionStatus = ConnectionStatus.Disconnected,
    val selectedDevice: BleDevice? = null,
    val transferring: Boolean = false,
    val remoteLight: Boolean? = null,
    val terminal: List<TerminalEntry> = emptyList(),
    val cloudEnabled: Boolean = true,
    val online: Boolean = true,
    val syncStatus: SyncStatus = SyncStatus.Idle,
    val pendingCount: Int = 0,
    val uploadedCount: Int = 0,
    val lastCloudKey: String? = null,
    val lastSyncTime: String = "",
    val vibratorAvailable: Boolean = true,
    val cloudCommand: Boolean? = null,
    val lastLightSource: LightSource? = null,
    val lastLightTime: String = "",
    val actuatorLog: List<TerminalEntry> = emptyList(),
    val modelReady: Boolean = false,
    val modelError: String? = null,
    val windowFill: Int = 0,
    val activity: Activity? = null,
    val activityConfidence: Float = 0f,
    val activityScores: List<Float> = emptyList(),
    val recordIntervalMs: Long = StorageConfig.RECORD_INTERVAL_MS,
)

sealed interface FlashlightAction {
    data object Start : FlashlightAction
    data object Stop : FlashlightAction
    data class AutomaticChanged(val enabled: Boolean) : FlashlightAction
    data class ThresholdChanged(val value: Float) : FlashlightAction
    data object SaveThreshold : FlashlightAction
    data class ThresholdTextChanged(val value: String) : FlashlightAction
    data object ResetSettings : FlashlightAction
    data class VibrationChanged(val enabled: Boolean) : FlashlightAction
    data class BleAutomationChanged(val enabled: Boolean) : FlashlightAction
    data class LightChanged(val enabled: Boolean) : FlashlightAction
    data object ToggleLight : FlashlightAction
    data object RequestCamera : FlashlightAction
    data object PermissionResult : FlashlightAction
    data object ClearShakes : FlashlightAction
    data object Scan : FlashlightAction
    data class Connect(val device: BleDevice) : FlashlightAction
    data object Disconnect : FlashlightAction
    data object ReadStatus : FlashlightAction
    data class SendLight(val enabled: Boolean) : FlashlightAction
    data object SendReading : FlashlightAction
    data object ClearTerminal : FlashlightAction
    data class CloudEnabledChanged(val enabled: Boolean) : FlashlightAction
    data object SyncNow : FlashlightAction
    data object TestVibration : FlashlightAction
}

sealed interface FlashlightEvent {
    data class ShowMessage(val text: String) : FlashlightEvent
    data object RequestCamera : FlashlightEvent
}
