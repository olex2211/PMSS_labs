package com.example.lab1.data.sensor

import com.example.lab1.domain.model.*
import com.example.lab1.domain.rule.*
import com.example.lab1.data.local.*
import com.example.lab1.data.remote.*

import com.example.lab1.domain.model.*
import com.example.lab1.domain.repository.SensorSource
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow


class SensorReader(context: Context) : SensorSource {
    private val manager = context.getSystemService(SensorManager::class.java)
    private val sensor = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroscope = manager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    override val available: Boolean get() = sensor != null
    override val gyroscopeAvailable: Boolean get() = gyroscope != null
    override val name: String get() = sensor?.name ?: "Accelerometer unavailable"

    override fun readings(): Flow<Acceleration> = callbackFlow {
        val accelerometer = sensor ?: error("Accelerometer unavailable")
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ACCELEROMETER && event.values.size >= 3) {
                    trySend(Acceleration(event.values[0], event.values[1], event.values[2], event.timestamp))
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        check(manager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_GAME)) {
            "Unable to start the accelerometer"
        }
        awaitClose { manager.unregisterListener(listener) }
    }

    /** Angular velocity in rad/s; completes at once when the device has no gyroscope. */
    override fun gyroscopeReadings(): Flow<AngularVelocity> = callbackFlow {
        val gyro = gyroscope
        if (gyro == null) { close(); return@callbackFlow }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_GYROSCOPE && event.values.size >= 3) {
                    trySend(AngularVelocity(event.values[0], event.values[1], event.values[2]))
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        manager.registerListener(listener, gyro, SensorManager.SENSOR_DELAY_GAME)
        awaitClose { manager.unregisterListener(listener) }
    }
}
