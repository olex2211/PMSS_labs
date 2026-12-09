package com.example.lab1.domain.model

import java.util.UUID

/** Domain snapshot; ML context is optional and is never fabricated while the model warms up. */
data class SensorReading(
    val sensorType: String = "accelerometer",
    val x: Float, val y: Float, val z: Float, val magnitudeG: Float,
    val shake: Boolean, val timestamp: Long,
    val id: Long = 0,
    val eventId: String = UUID.randomUUID().toString(),
    val synced: Boolean = false,
    val activity: String? = null,
    val confidence: Float? = null,
    val predictionTimestamp: Long? = null,
    val ruleStatus: String = "NORMAL",
    val thresholdG: Float = 2.5f,
    val lightRequested: Boolean = false,
    val lightConfirmed: Boolean = false,
)
data class ActuatorLog(val timestamp: Long, val source: String, val action: String)
data class Acceleration(val x: Float, val y: Float, val z: Float, val timestampNanos: Long)
data class AngularVelocity(val x: Float, val y: Float, val z: Float)
data class TorchState(val simulated: Boolean, val enabled: Boolean = false, val available: Boolean = true, val error: String? = null)
data class RuleSettings(val thresholdG: Float = 2.5f, val automatic: Boolean = true, val vibrationEnabled: Boolean = true, val bleAutomationEnabled: Boolean = true)
