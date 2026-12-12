package com.example.lab1.domain.repository

import com.example.lab1.domain.model.*
import kotlinx.coroutines.flow.Flow

class OfflineException : Exception("No network connection")
class StorageLimitException : Exception("Storage queue is full. Sync pending readings before recording more history.")
data class SyncResult(val sent: Int, val left: Int, val lastKey: String?, val uploadError: Throwable? = null)
interface SensorRepository {
    val pending: Flow<Int>
    val totalRecords: Flow<Int>
    fun history(limit: Int = StorageConfig.CHART_POINTS): Flow<List<SensorReading>>
    fun actuatorEvents(limit: Int): Flow<List<ActuatorLog>>
    suspend fun record(reading: SensorReading): Long
    suspend fun logActuator(source: String, action: String, timestamp: Long = System.currentTimeMillis())
    suspend fun save(reading: SensorReading, online: Boolean = true): Result<SyncResult>
    suspend fun syncPending(online: Boolean = true): Result<SyncResult>
    suspend fun clearHistory()
    suspend fun readCommand(): Result<Boolean?>
}
