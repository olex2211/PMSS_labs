package com.example.lab1.presentation.dashboard

import com.example.lab1.domain.model.Acceleration
import com.example.lab1.data.logging.BleLogger
import com.example.lab1.data.logging.AppLog as Log
import androidx.lifecycle.ViewModel
import com.example.lab1.domain.model.RuleSettings
import com.example.lab1.domain.usecase.ApplySmartRuleUseCase
import com.example.lab1.domain.usecase.RecordReadingUseCase
import androidx.lifecycle.viewModelScope
import com.example.lab1.domain.rule.CloudCommandTracker
import com.example.lab1.domain.rule.LightCommand
import com.example.lab1.domain.rule.LightDecision
import com.example.lab1.domain.rule.LightSource
import com.example.lab1.domain.rule.*
import com.example.lab1.domain.repository.*
import com.example.lab1.domain.model.Activity
import com.example.lab1.domain.rule.ImuWindowBuilder
import com.example.lab1.domain.model.Prediction
import com.example.lab1.data.remote.CloudConfig
import com.example.lab1.domain.repository.OfflineException
import com.example.lab1.domain.model.SensorReading
import com.example.lab1.domain.model.StorageConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FlashlightViewModel(
    private val repository: SensorRepository,
    private val settings: SettingsRepository,
    private val sensor: SensorSource,
    private val scanner: BleScanner,
    private val connector: IBleConnector,
    private val network: NetworkSource,
    private val vibrator: HapticActuator,
    private val flashlight: LightActuator,
    private val modelFactory: ActivityModelFactory,
    private val smartRule: ApplySmartRuleUseCase,
    private val recordReading: RecordReadingUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(FlashlightUiState())
    val state: StateFlow<FlashlightUiState> = _state.asStateFlow()
    private val _events = Channel<FlashlightEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()
    private val detector = ShakeDetector(settings.rules.value.thresholdG)
    private val cloudCommands = CloudCommandTracker()
    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())
    private var sensorJob: Job? = null
    private var scanJob: Job? = null
    private var connectJob: Job? = null
    private var transferJob: Job? = null
    private var uploadJob: Job? = null
    private var networkJob: Job? = null
    private var commandJob: Job? = null
    private var lastRecordMs = 0L
    private var commandErrorShown = false
    private var pendingNotified = false
    private var lastUiNanos = 0L
    private var peakG = 0f
    private var active = false
    private var gyroJob: Job? = null
    private val windowBuilder = ImuWindowBuilder()
    @Volatile private var model: ActivityModel? = null
    private val inferenceBusy = AtomicBoolean(false)
    @Volatile private var recordIntervalMs = StorageConfig.RECORD_INTERVAL_MS
    private var lastActivity: Activity? = null

    init {
        viewModelScope.launch { flashlight.states.collect { torch -> _state.update { it.copy(torch = torch) } } }
        viewModelScope.launch { settings.rules.collect { rules ->
            if (detector.thresholdG != rules.thresholdG) detector.thresholdG = rules.thresholdG
            _state.update { it.copy(thresholdG=rules.thresholdG,automatic=rules.automatic,vibrationEnabled=rules.vibrationEnabled,bleAutomationEnabled=rules.bleAutomationEnabled) }
        } }

        viewModelScope.launch { repository.history(5).collect { rows -> _state.update { it.copy(latestRecords=rows) } } }
        _state.update { it.copy(thresholdG = detector.thresholdG, sensorAvailable = sensor.available,
            sensorName = sensor.name, torch = flashlight.state, cameraPermission = settings.cameraAllowed(),
            online = network.isOnlineNow(), vibratorAvailable = vibrator.available) }
        viewModelScope.launch {
            runCatching { withContext(Dispatchers.Default) { modelFactory.create() } }
                .onSuccess { model = it; _state.update { s -> s.copy(modelReady = true) }; Log.i(ML_TAG, "Model loaded") }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    Log.w(ML_TAG, "Model loading failed", error)
                    _state.update { it.copy(modelError = "Something went wrong") }
                    message("Something went wrong")
                }
        }
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            repository.pending.collect { count -> _state.update { it.copy(pendingCount = count) } }
        }
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            connector.connection.collect { status -> _state.update { it.copy(connection = status) } }
        }
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            connector.notifications.collect { packet ->
                if (!active || connector.connection.value != ConnectionStatus.Connected) return@collect
                log("NOTIFY ${packet.characteristic} ← ${packet.payload}")
                if (packet.characteristic == FlashlightBleProfile.STATUS) {
                    FlashlightBleProfile.parseStatus(packet.payload)?.let { enabled ->
                        _state.update { it.copy(remoteLight = enabled) }
                        applyCommand(LightCommand(enabled, LightSource.Ble))
                    }
                }
            }
        }
    }

    /** The only entry point for screen and Activity actions. */
    fun onAction(action: FlashlightAction) {
        when (action) {
            FlashlightAction.Start -> start()
            FlashlightAction.Stop -> stop()
            is FlashlightAction.AutomaticChanged -> {
                detector.reset()
                saveRule(settings.rules.value.copy(automatic = action.enabled))
            }
            is FlashlightAction.ThresholdChanged -> if (action.value.isFinite()) {
                detector.thresholdG = action.value.coerceIn(ShakeDetector.MIN_THRESHOLD_G, ShakeDetector.MAX_THRESHOLD_G)
                _state.update { it.copy(thresholdG = detector.thresholdG) }
            }
            FlashlightAction.SaveThreshold -> saveRule(settings.rules.value.copy(thresholdG = detector.thresholdG))
            FlashlightAction.ToggleLight -> applyCommand(LightCommand(!state.value.torch.enabled, LightSource.Manual))
            FlashlightAction.TestVibration -> vibrate(LightSource.Manual.name)
            FlashlightAction.RequestCamera -> event(FlashlightEvent.RequestCamera)
            FlashlightAction.PermissionResult -> _state.update { it.copy(cameraPermission = settings.cameraAllowed()) }
            FlashlightAction.ClearShakes -> {
                peakG = 0f
                _state.update { it.copy(events = emptyList(), shakeCount = 0, peakG = 0f) }
                message("Shake history cleared")
            }
            FlashlightAction.Scan -> scan()
            is FlashlightAction.Connect -> connect(action.device)
            FlashlightAction.Disconnect -> disconnect()
            FlashlightAction.ReadStatus -> transfer {
                log("READ ${FlashlightBleProfile.STATUS}")
                val packet = connector.readStatus()
                _state.update { it.copy(remoteLight = FlashlightBleProfile.parseStatus(packet.payload)) }
                log("READ OK ← ${packet.payload}")
            }
            is FlashlightAction.SendLight -> write(FlashlightBleProfile.lightCommand(action.enabled), FlashlightBleProfile.COMMAND)
            FlashlightAction.SendReading -> {
                val s = state.value
                if (s.hasReading) write(FlashlightBleProfile.sample(s.x, s.y, s.z, s.magnitudeG), FlashlightBleProfile.TELEMETRY)
                else message("Wait for an accelerometer reading first")
            }
            FlashlightAction.ClearTerminal -> _state.update { it.copy(terminal = emptyList()) }
            is FlashlightAction.CloudEnabledChanged -> _state.update {
                it.copy(cloudEnabled = action.enabled, syncStatus = if (action.enabled) it.syncStatus else SyncStatus.Idle)
            }
            FlashlightAction.SyncNow -> syncNow()
        }
    }

    private fun start() {
        if (active) return
        active = true
        detector.reset()
        lastUiNanos = 0L
        _state.update { it.copy(cameraPermission = settings.cameraAllowed()) }
        if (sensor.available) sensorJob = viewModelScope.launch {
            try {
                _state.update { it.copy(sensorActive = true) }
                sensor.readings().collect(::onReading)
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) { Log.e(ML_TAG,"Sensor failed",error); message("Something went wrong")
            } finally { _state.update { it.copy(sensorActive = false) } }
        }
        if (sensor.gyroscopeAvailable) gyroJob = viewModelScope.launch {
            sensor.gyroscopeReadings().collect { windowBuilder.onGyroscope(it.x, it.y, it.z) }
        }
        startCloud()
    }

    private fun stop() {
        active = false
        sensorJob?.cancel(); sensorJob = null
        gyroJob?.cancel(); gyroJob = null
        windowBuilder.reset()
        recordIntervalMs = StorageConfig.RECORD_INTERVAL_MS
        lastActivity = null
        uploadJob?.cancel(); uploadJob = null
        networkJob?.cancel(); networkJob = null
        commandJob?.cancel(); commandJob = null
        detector.reset()
        scanJob?.cancel(); scanJob = null
        disconnect()
        flashlight.stop()
        _state.update { it.copy(sensorActive = false, scanning = false, windowFill = 0, activity = null,
            activityConfidence = 0f, activityScores = emptyList(), recordIntervalMs = StorageConfig.RECORD_INTERVAL_MS) }
    }

    private fun scan() {
        if (!active || state.value.scanning || state.value.connection != ConnectionStatus.Disconnected) return
        _state.update { it.copy(scanning = true, devices = emptyList(), selectedDevice = null) }
        log("SCAN started · mock · service ${FlashlightBleProfile.SERVICE}")
        scanJob = viewModelScope.launch {
            try {
                scanner.scan().collect { devices ->
                    _state.update { it.copy(devices = devices) }
                    log("SCAN found ${devices.joinToString { it.name }}")
                }
            } finally { _state.update { it.copy(scanning = false) } }
        }
    }

    private fun connect(device: BleDevice) {
        if (!active || state.value.scanning || connectJob?.isActive == true ||
            state.value.connection != ConnectionStatus.Disconnected || device !in state.value.devices) return
        _state.update { it.copy(selectedDevice = device) }
        connectJob = viewModelScope.launch {
            try {
                log("CONNECT ${device.id}")
                withTimeout(OPERATION_TIMEOUT_MS) { connector.connect(device) }
                log("CONNECTED ${device.name}")
                onAction(FlashlightAction.ReadStatus)
            } catch (error: TimeoutCancellationException) {
                connector.disconnect()
                failure(IllegalStateException("Connection timed out. Search again."))
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) {
                connector.disconnect()
                failure(error)
            }
        }
    }

    private fun disconnect() {
        connectJob?.cancel(); connectJob = null
        transferJob?.cancel(); transferJob = null
        val wasConnected = connector.connection.value != ConnectionStatus.Disconnected
        connector.disconnect()
        _state.update { it.copy(connection = ConnectionStatus.Disconnected, transferring = false, remoteLight = null) }
        if (wasConnected) log("DISCONNECTED · pending operations cancelled")
    }

    private fun write(payload: String, characteristic: String) = transfer {
        log("WRITE $characteristic → $payload")
        connector.sendData(payload)
        log("WRITE OK → $payload")
    }

    private fun transfer(operation: suspend () -> Unit) {
        if (!active || connector.connection.value != ConnectionStatus.Connected) {
            message("Connect to the hub first"); return
        }
        if (transferJob?.isActive == true) { log("BUSY · retry after the current transfer completes"); return }
        _state.update { it.copy(transferring = true) }
        transferJob = viewModelScope.launch {
            try { withTimeout(OPERATION_TIMEOUT_MS) { operation() }
            } catch (error: TimeoutCancellationException) {
                failure(IllegalStateException("Transfer timed out. Retry the command."))
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) { failure(error)
            } finally { _state.update { it.copy(transferring = false) } }
        }
    }

    private fun onReading(v: Acceleration) {
        if (!active || !listOf(v.x, v.y, v.z).all { it.isFinite() }) return
        val sample = detector.accept(v.x, v.y, v.z, v.timestampNanos)
        peakG = maxOf(peakG, sample.magnitudeG)
        val reading = SensorReading(x = v.x, y = v.y, z = v.z, magnitudeG = sample.magnitudeG,
            shake = sample.triggered, timestamp = System.currentTimeMillis(),
            activity=state.value.activity?.name, confidence=state.value.activity?.let { state.value.activityConfidence },
            ruleStatus=if(sample.triggered && state.value.automatic) "CRITICAL" else "NORMAL", thresholdG=detector.thresholdG,
            lightRequested=sample.triggered && state.value.automatic, lightConfirmed=flashlight.state.enabled)
        // Room gets one row per second (every 250 ms while the model reports walking); a shake is stored at once and sent at once.
        if (!sample.triggered && reading.timestamp - lastRecordMs >= recordIntervalMs) {
            lastRecordMs = reading.timestamp
            viewModelScope.launch { persistReading(reading) }
        }
        windowBuilder.onAccelerometer(v.x, v.y, v.z, v.timestampNanos)
        windowBuilder.windowIfDue()?.let(::classify)
        if (sample.triggered) {
            lastRecordMs = reading.timestamp
            _state.update { it.copy(shakeCount = it.shakeCount + 1,
                events = (listOf(ShakeEvent(timeFormat.format(Date()), sample.magnitudeG)) + it.events).take(5)) }
            viewModelScope.launch {
                if(persistReading(reading)) syncPending()
            }
            smartRule.onShake(settings.rules.value, flashlight.state.enabled)?.let(::applyDecision)
            if (connector.connection.value == ConnectionStatus.Connected) {
                if (state.value.automatic && state.value.bleAutomationEnabled) write(FlashlightBleProfile.lightCommand(true), FlashlightBleProfile.COMMAND)
            }
        }
        if (lastUiNanos == 0L || v.timestampNanos - lastUiNanos >= 50_000_000L || sample.triggered) {
            lastUiNanos = v.timestampNanos
            _state.update { it.copy(x = v.x, y = v.y, z = v.z, magnitudeG = sample.magnitudeG, peakG = peakG, hasReading = true,
                windowFill = windowBuilder.fill) }
        }
    }

    /** Runs the model off the main thread; a window that arrives while one is running is skipped. */
    private fun classify(window: FloatArray) {
        val m = model ?: return
        if (!inferenceBusy.compareAndSet(false, true)) return
        viewModelScope.launch {
            try {
                val prediction = withContext(Dispatchers.Default) { m.classify(window) }
                if (active) applyPrediction(prediction)
            } catch (error: CancellationException) { throw error
            } catch (error: Exception) { Log.w(ML_TAG, "Inference failed", error)
                if (state.value.modelError == null) message("Something went wrong")
                _state.update { it.copy(modelError = "Something went wrong") }
            } finally { inferenceBusy.set(false) }
        }
    }

    /** Motion classes shorten the Room record interval (lab 5 integration); the light is still driven by the shake rule. */
    private fun applyPrediction(p: Prediction) {
        recordIntervalMs = if (p.activity.moving) StorageConfig.MOTION_RECORD_INTERVAL_MS else StorageConfig.RECORD_INTERVAL_MS
        Log.d(ML_TAG, "SCORES " + p.scores.joinToString(" ") { String.format(Locale.US, "%.2f", it) })
        if (p.activity != lastActivity) {
            lastActivity = p.activity
            Log.i(ML_TAG, "ACTIVITY " + p.activity.name + " conf=" + String.format(Locale.US, "%.2f", p.confidence) + " recordEveryMs=" + recordIntervalMs)
        }
        _state.update { it.copy(modelError = null, activity = p.activity, activityConfidence = p.confidence,
            activityScores = p.scores, recordIntervalMs = recordIntervalMs) }
    }

    /** Reacts to network changes and sends the rows Room still holds as unsynced every [CloudConfig.UPLOAD_INTERVAL_MS]. */
    private fun startCloud() {
        networkJob = viewModelScope.launch {
            network.online().collect { online ->
                Log.i(CloudConfig.TAG, "NETWORK " + if (online) "online" else "offline")
                _state.update { it.copy(online = online) }
                if (online) syncPending()
            }
        }
        uploadJob = viewModelScope.launch {
            while (true) {
                delay(CloudConfig.UPLOAD_INTERVAL_MS)
                syncPending()
            }
        }
        commandJob = viewModelScope.launch {
            while (true) {
                delay(CloudConfig.COMMAND_POLL_MS)
                pollCommand()
            }
        }
    }

    /** Cloud-to-device: polls control/flashlight and applies a value only when it changes in the cloud. */
    private suspend fun pollCommand() {
        if (!state.value.cloudEnabled || !state.value.online) return
        repository.readCommand()
            .onSuccess { value ->
                commandErrorShown = false
                _state.update { it.copy(cloudCommand = value) }
                cloudCommands.onRead(value)?.let { enabled ->
                    Log.i(CloudConfig.TAG, "COMMAND control/flashlight=$enabled")
                    actuatorLog("CLOUD control/flashlight = ${if (enabled) "ON" else "OFF"}")
                    applyCommand(LightCommand(enabled, LightSource.Cloud))
                }
            }
            .onFailure { error ->
                Log.w(CloudConfig.TAG, "Command read failed", error)
                if (!commandErrorShown) message("Something went wrong")
                commandErrorShown = true
            }
    }

    /** Every light change goes through [ApplySmartRuleUseCase]; this is the only place that drives the torch from rules. */
    private fun applyCommand(command: LightCommand) = applyDecision(smartRule.onCommand(command, flashlight.state.enabled))

    private fun applyDecision(result: LightDecision) {
        if (result.changed) {
            if (!flashlight.setEnabled(result.enabled)) { message("Flashlight unavailable"); return }
            actuatorLog("LIGHT ${if (result.enabled) "ON" else "OFF"} (${result.source.name})")
            persistEvent(result.source.name, if (result.enabled) "LIGHT_ON" else "LIGHT_OFF")
            _state.update { it.copy(lastLightSource = result.source, lastLightTime = timeFormat.format(Date())) }
        }
        if (result.vibrate && state.value.vibrationEnabled) vibrate(result.source.name)
    }

    private fun vibrate(source: String) {
        if (vibrator.pulse(VIBRATION_MS)) {
            actuatorLog("VIBRATE ${VIBRATION_MS} ms")
            persistEvent(source, "VIBRATE")
        } else {
            actuatorLog("VIBRATE unavailable: no vibrator")
        }
    }

    /** Every actuator action also goes to Room so the history survives a restart. */
    private fun persistEvent(source: String, action: String) {
        viewModelScope.launch {
            try {
                repository.logActuator(source, action)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                failure(error)
            }
        }
    }

    /** Actuator events go to Logcat (tag [ACTUATOR_TAG]) and to the on-screen actuator log, apart from the BLE terminal. */
    private fun actuatorLog(text: String) {
        Log.i(ACTUATOR_TAG, text)
        _state.update { it.copy(actuatorLog = (it.actuatorLog + TerminalEntry(timeFormat.format(Date()), text)).takeLast(20)) }
    }

    private fun syncNow() {
        if (!state.value.cloudEnabled) { message("Cloud sync is off"); return }
        viewModelScope.launch { syncPending() }
    }

    /** Sends the rows that Room holds as unsynced; the indicator mirrors the result. */
    private suspend fun syncPending() {
        if (!state.value.cloudEnabled) return
        val wasPending = state.value.syncStatus == SyncStatus.Pending
        _state.update { it.copy(syncStatus = SyncStatus.Syncing) }
        repository.syncPending(online = state.value.online)
            .onSuccess { result ->
                if (result.sent > 0 || result.left > 0) {
                    Log.i(CloudConfig.TAG, "SYNC sent=${result.sent} left=${result.left} key=${result.lastKey}")
                }
                if (result.left == 0) pendingNotified = false
                _state.update { it.copy(
                    syncStatus = if (result.left > 0) SyncStatus.Pending else SyncStatus.Synced,
                    uploadedCount = it.uploadedCount + result.sent,
                    lastCloudKey = result.lastKey ?: it.lastCloudKey,
                    lastSyncTime = if (result.sent > 0) timeFormat.format(Date()) else it.lastSyncTime) }
                result.uploadError?.let(::markPending)
                if (wasPending && result.left == 0 && result.sent > 0) message("Pending readings sent: ${result.sent}")
            }
            .onFailure { error -> markPending(error) }
    }

    private fun saveRule(rule: RuleSettings) {
        viewModelScope.launch {
            try {
                settings.save(rule)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                detector.thresholdG = settings.rules.value.thresholdG
                _state.update { it.copy(thresholdG = detector.thresholdG) }
                failure(error)
            }
        }
    }

    private fun markPending(error: Throwable) {
        Log.w(CloudConfig.TAG, "Readings pending", error)
        _state.update { it.copy(syncStatus = SyncStatus.Pending) }
        if (!pendingNotified) {
            pendingNotified = true
            message(if (error is OfflineException) "No network: readings kept as Pending" else "Something went wrong. Readings kept as Pending.")
        }
    }

    private fun log(text: String) {
        BleLogger.log(text)
        _state.update { it.copy(terminal = (it.terminal + TerminalEntry(timeFormat.format(Date()), text)).takeLast(100)) }
    }
    private fun failure(error: Exception) {
        Log.e(ACTUATOR_TAG,"Operation failed",error)
        val text = "Something went wrong"
        log("ERROR $text")
        message(text)
    }
    private suspend fun persistReading(reading:SensorReading):Boolean = try {
        recordReading(reading)
        _state.update { it.copy(storageError = false) }
        true
    } catch(error:CancellationException) { throw error
    } catch(error:Exception) {
        Log.e(ACTUATOR_TAG,"Local persistence failed",error)
        if(!state.value.storageError) message("Local storage unavailable. Light control still works.")
        _state.update { it.copy(storageError=true) }; false
    }
    private fun message(text: String) = event(FlashlightEvent.ShowMessage(text))
    private fun event(event: FlashlightEvent) { viewModelScope.launch { _events.send(event) } }

    override fun onCleared() {
        stop()
        flashlight.close()
        model?.close(); model = null
        _events.close()
        super.onCleared()
    }

    companion object {
        private const val VIBRATION_MS = 400L
        private const val OPERATION_TIMEOUT_MS = 5_000L
        const val ACTUATOR_TAG = "FlashlightActuator"
        const val ML_TAG = "FlashlightML"
    }
}
