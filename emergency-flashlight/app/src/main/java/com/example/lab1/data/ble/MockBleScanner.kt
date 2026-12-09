package com.example.lab1.data.ble

import com.example.lab1.domain.model.*
import com.example.lab1.domain.rule.*
import com.example.lab1.data.local.*
import com.example.lab1.data.remote.*

import com.example.lab1.domain.repository.*
import com.example.lab1.domain.rule.FlashlightBleProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** No radio APIs: the lab explicitly requires a virtual device after two seconds. */
class MockBleScanner : BleScanner {
    override fun scan(): Flow<List<BleDevice>> = flow {
        delay(SCAN_DELAY_MS)
        emit(listOf(FlashlightBleProfile.device))
    }

    companion object { const val SCAN_DELAY_MS = 2_000L }
}
