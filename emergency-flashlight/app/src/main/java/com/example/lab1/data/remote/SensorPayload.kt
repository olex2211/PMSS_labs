package com.example.lab1.data.remote
import com.example.lab1.domain.model.SensorReading

/** JSON body sent to the cloud. Keeps the network format separate from the domain model. */
data class SensorPayload(
    val deviceId: String,
    val sensorType: String,
    val x: Float,
    val y: Float,
    val z: Float,
    val magnitudeG: Float,
    val shake: Boolean,
    val timestamp: Long,
    val eventId:String="", val activity:String?=null, val confidence:Float?=null, val ruleStatus:String="NORMAL", val thresholdG:Float=2.5f,
)

fun SensorReading.toPayload(deviceId: String = CloudConfig.DEVICE_ID) = SensorPayload(
    deviceId = deviceId,
    sensorType = sensorType,
    x = x,
    y = y,
    z = z,
    magnitudeG = magnitudeG,
    shake = shake,
    timestamp = timestamp, eventId=eventId, activity=activity, confidence=confidence, ruleStatus=ruleStatus, thresholdG=thresholdG,
)
