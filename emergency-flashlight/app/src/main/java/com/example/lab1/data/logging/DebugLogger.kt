package com.example.lab1.data.logging

import com.example.lab1.domain.model.*
import com.example.lab1.domain.rule.*
import com.example.lab1.data.local.*
import com.example.lab1.data.remote.*

import android.util.Log
import com.example.lab1.BuildConfig
import com.example.lab1.domain.repository.AppLogger

class DebugLogger : AppLogger {
    override fun info(tag: String, message: String) { if (BuildConfig.DEBUG) Log.i(tag, message) }
    override fun error(tag: String, message: String, error: Throwable) { if (BuildConfig.DEBUG) Log.e(tag, message, error) }
}
