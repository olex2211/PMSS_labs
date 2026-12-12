package com.example.lab1.presentation.common

import java.util.Locale

fun number(value: Float, decimals: Int = 2): String = String.format(Locale.US, "%.${decimals}f", value)
