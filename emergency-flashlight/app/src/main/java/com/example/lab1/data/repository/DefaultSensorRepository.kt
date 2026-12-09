package com.example.lab1.data.repository

import com.example.lab1.domain.model.*
import com.example.lab1.domain.rule.*
import com.example.lab1.data.local.*
import com.example.lab1.data.remote.*

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.example.lab1.domain.repository.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Outcome of one sync pass: rows sent now, rows still waiting, key of the last stored cloud record. */


/**
 * The only place that touches Room and the cloud. One instance lives in [com.example.lab1.FlashlightApp].
 * Rule: a row is written to Room first and uploaded afterwards; a failed upload leaves `synced = false`,
 * so the data survives offline periods and application restarts and is sent later.
 */
class DefaultSensorRepository(
    private val api: CloudApi,
    private val dao: SensorDao,
    private val events: ActuatorEventDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : SensorRepository {
    private val syncLock = Mutex()

    /** Number of rows that the cloud has not accepted yet. */
    override val pending: Flow<Int> = dao.pendingCount()
    override val totalRecords: Flow<Int> = dao.count()

    /** Newest [limit] rows; Room emits again after every insert. */
    override fun history(limit: Int): Flow<List<SensorReading>> = dao.latest(limit).map { rows -> rows.map { it.toReading() } }

    override fun actuatorEvents(limit: Int): Flow<List<ActuatorLog>> = events.latest(limit).map { rows -> rows.map { ActuatorLog(it.timestamp,it.source,it.action) } }

    /** Step 1 of local-first: the row exists in Room before any network call. */
    override suspend fun record(reading: SensorReading): Long = withContext(ioDispatcher) {
        if(dao.pendingNow() >= StorageConfig.MAX_UNSYNCED) throw StorageLimitException()
        dao.insert(reading.toRecord())
    }

    override suspend fun logActuator(source: String, action: String, timestamp: Long) {
        withContext(ioDispatcher) {
            events.insert(ActuatorEvent(timestamp = timestamp, source = source, action = action))
            events.trim(StorageConfig.RETAIN_EVENTS)
        }
    }

    /** Saves the reading locally and then tries to send everything that is not synced yet. */
    override suspend fun save(reading: SensorReading, online: Boolean): Result<SyncResult> {
        record(reading)
        return syncPending(online)
    }

    /**
     * Step 2: sends unsynced rows oldest first and marks each one after the cloud accepted it.
     * Stops at the first failure and keeps the rest pending. Fails only when nothing could be sent.
     */
    override suspend fun syncPending(online: Boolean): Result<SyncResult> = withContext(ioDispatcher) {
        if (!online) return@withContext Result.failure(OfflineException())
        syncLock.withLock {
            var sent = 0
            var lastKey: String? = null
            var failure: Throwable? = null
            while (failure == null) {
                val batch = dao.unsynced(StorageConfig.SYNC_BATCH)
                if (batch.isEmpty()) break
                for (record in batch) {
                    val result = attempt { api.upload(record.eventId, record.toPayload()) }
                    if (result.isFailure) {
                        failure = result.exceptionOrNull()
                        break
                    }
                    dao.markSynced(record.id)
                    lastKey = record.eventId
                    sent++
                }
            }
            dao.trimSynced(StorageConfig.RETAIN_SYNCED)
            // Unsynced rows are never silently removed.
            val left = dao.pendingNow()
            val error = failure
            if (error != null && sent == 0) Result.failure(error) else Result.success(SyncResult(sent, left, lastKey))
        }
    }

    override suspend fun clearHistory() = withContext(ioDispatcher) {
        dao.clear()
        events.clear()
    }

    /** Reads the cloud command for the flashlight. Null means the node or value is not set. */
    override suspend fun readCommand(): Result<Boolean?> = withContext(ioDispatcher) {
        attempt {
            val response = api.readControl()
            check(response.isSuccessful) { "HTTP ${response.code()}" }
            response.body()?.flashlight
        }
    }

    private suspend fun <T> attempt(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }
}
