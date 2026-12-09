package com.example.lab1.data.actuator

import com.example.lab1.domain.model.*
import com.example.lab1.domain.rule.*
import com.example.lab1.data.local.*
import com.example.lab1.data.remote.*

import com.example.lab1.domain.repository.HapticActuator
import android.content.Context
import android.os.VibrationEffect
import android.os.VibratorManager

/** Vibration feedback through VibratorManager (API 31+). Emulators may report no vibrator. */
class VibrationActuator(context: Context) : HapticActuator {
    private val vibrator = context.getSystemService(VibratorManager::class.java).defaultVibrator

    override val available: Boolean = vibrator.hasVibrator()

    /** Returns false when the device has no vibrator, so the caller can report it. */
    override fun pulse(durationMs: Long): Boolean {
        if (!available) return false
        vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
        return true
    }

    companion object {
        const val PULSE_MS = 400L
    }
}
