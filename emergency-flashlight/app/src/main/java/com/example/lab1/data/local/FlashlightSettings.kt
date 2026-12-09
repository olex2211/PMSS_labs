package com.example.lab1.data.local

import com.example.lab1.domain.model.*
import com.example.lab1.domain.rule.*
import com.example.lab1.data.local.*
import com.example.lab1.data.remote.*

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import com.example.lab1.domain.model.RuleSettings
import com.example.lab1.domain.repository.*
import com.example.lab1.domain.rule.ShakeDetector
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class FlashlightSettings(private val context: Context, private val logger: AppLogger = SilentLogger,
    private val io: CoroutineDispatcher = Dispatchers.IO) : SettingsRepository {
    private val preferences = context.getSharedPreferences("flashlight", Context.MODE_PRIVATE)
    private val mutableRules = MutableStateFlow(load())
    override val rules = mutableRules.asStateFlow()
    private fun load(): RuleSettings = try {
        val raw = preferences.getFloat("threshold", ShakeDetector.DEFAULT_THRESHOLD_G)
        val threshold = raw.takeIf { it.isFinite() && it in 1.5f..3.5f } ?: ShakeDetector.DEFAULT_THRESHOLD_G
        RuleSettings(threshold, preferences.getBoolean("automatic", true), preferences.getBoolean("vibration", true), preferences.getBoolean("bleAutomation", true))
    } catch (error: Exception) { logger.error("FlashlightSettings", "Invalid saved settings", error); RuleSettings() }
    override suspend fun save(settings: RuleSettings) = withContext(io) {
        require(settings.thresholdG.isFinite() && settings.thresholdG in 1.5f..3.5f)
        check(preferences.edit().putFloat("threshold", settings.thresholdG).putBoolean("automatic",settings.automatic)
            .putBoolean("vibration",settings.vibrationEnabled).putBoolean("bleAutomation",settings.bleAutomationEnabled).commit()) { "Settings could not be saved" }
        mutableRules.value = settings
    }
    fun threshold() = rules.value.thresholdG
    fun saveThreshold(value: Float) { check(preferences.edit().putFloat("threshold", value).commit()); mutableRules.value = rules.value.copy(thresholdG = value) }
    override fun cameraAllowed() = context.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
}
