package com.example.lab1.domain.repository

import com.example.lab1.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface SensorSource {
    val available: Boolean
    val gyroscopeAvailable: Boolean
    val name: String
    fun readings(): Flow<Acceleration>
    fun gyroscopeReadings(): Flow<AngularVelocity>
}
interface LightActuator : AutoCloseable {
    val state: TorchState
    val states: StateFlow<TorchState>
    fun setEnabled(enabled: Boolean): Boolean
    fun stop()
}
interface HapticActuator { val available: Boolean; fun pulse(durationMs: Long = 400L): Boolean }
interface BleScanner { fun scan(): Flow<List<BleDevice>> }
interface NetworkSource { fun isOnlineNow(): Boolean; fun online(): Flow<Boolean> }
interface SettingsRepository {
    val rules: StateFlow<RuleSettings>
    suspend fun save(settings: RuleSettings)
    fun cameraAllowed(): Boolean
}
interface ActivityModel : AutoCloseable { fun classify(window: FloatArray): Prediction }
fun interface ActivityModelFactory { fun create(): ActivityModel }
interface AppLogger {
    fun info(tag: String, message: String)
    fun error(tag: String, message: String, error: Throwable)
}
object SilentLogger : AppLogger {
    override fun info(tag: String, message: String) = Unit
    override fun error(tag: String, message: String, error: Throwable) = Unit
}
