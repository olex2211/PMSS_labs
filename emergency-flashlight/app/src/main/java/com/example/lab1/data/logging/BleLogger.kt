package com.example.lab1.data.logging

import com.example.lab1.domain.model.*
import com.example.lab1.domain.rule.*
import com.example.lab1.data.local.*
import com.example.lab1.data.remote.*

import android.util.Log

object BleLogger {
    const val TAG = "FlashlightBLE"
    fun log(message: String) { Log.i(TAG, message) }
}
