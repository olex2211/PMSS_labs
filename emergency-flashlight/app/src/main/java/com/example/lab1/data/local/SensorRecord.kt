package com.example.lab1.data.local

import com.example.lab1.domain.model.*
import com.example.lab1.domain.rule.*
import com.example.lab1.data.local.*
import com.example.lab1.data.remote.*

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One row of the sensor time series (Room table `sensor_records`).
 * [synced] is false until the cloud has accepted the row, so the table is also the offline queue.
 */
@Entity(
    tableName = "sensor_records",
    indices = [Index("timestamp"), Index("synced")],
)
data class SensorRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    /** Acceleration magnitude in g; this is the value drawn on the chart. */
    val sensorValue: Float,
    val x: Float,
    val y: Float,
    val z: Float,
    /** True when the row was produced by a detected shake (the actuator was triggered). */
    val actionTriggered: Boolean,
    val synced: Boolean = false,
    @androidx.room.ColumnInfo(defaultValue = "''") val eventId: String = java.util.UUID.randomUUID().toString(),
    val activity: String? = null,
    val confidence: Float? = null,
    @androidx.room.ColumnInfo(defaultValue="'NORMAL'") val ruleStatus:String="NORMAL",
    @androidx.room.ColumnInfo(defaultValue="2.5") val thresholdG:Float=2.5f,
)

fun SensorReading.toRecord() = SensorRecord(
    timestamp = timestamp,
    sensorValue = magnitudeG,
    x = x,
    y = y,
    z = z,
    actionTriggered = shake,
    eventId = eventId, activity = activity, confidence = confidence, ruleStatus=ruleStatus, thresholdG=thresholdG,
)

fun SensorRecord.toReading() = SensorReading(
    x = x,
    y = y,
    z = z,
    magnitudeG = sensorValue,
    shake = actionTriggered,
    timestamp = timestamp, id = id, eventId = eventId, synced = synced, activity = activity, confidence = confidence, ruleStatus=ruleStatus, thresholdG=thresholdG,
)

fun SensorRecord.toPayload() = toReading().toPayload()
