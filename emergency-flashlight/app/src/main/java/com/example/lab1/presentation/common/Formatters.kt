package com.example.lab1.presentation.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun number(value: Float, decimals: Int = 2): String = String.format(Locale.US, "%.${decimals}f", value)
fun clock(timestamp: Long): String = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
fun onOff(value: Boolean?): String = when (value) { true -> "ON"; false -> "OFF"; null -> "Not confirmed" }
