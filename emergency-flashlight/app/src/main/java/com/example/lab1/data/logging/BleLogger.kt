package com.example.lab1.data.logging

object BleLogger {
    const val TAG = "FlashlightBLE"
    fun log(message: String) = AppLog.i(TAG, message)
}
