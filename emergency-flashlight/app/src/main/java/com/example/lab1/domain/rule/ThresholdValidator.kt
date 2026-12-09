package com.example.lab1.domain.rule

data class ThresholdValidation(val value: Float? = null, val error: String? = null) { val isValid get() = value != null && error == null }
object ThresholdValidator {
    fun validate(text: String): ThresholdValidation {
        val input = text.trim()
        if (input.isEmpty()) return ThresholdValidation(error = "Enter a threshold")
        if (input.length > 16 || !Regex("[0-9]+([.,][0-9]+)?").matches(input))
            return ThresholdValidation(error = "Use a decimal number, for example 2.5")
        val value = input.replace(',', '.').toFloatOrNull()
        if (value == null || !value.isFinite() || value !in ShakeDetector.MIN_THRESHOLD_G..ShakeDetector.MAX_THRESHOLD_G)
            return ThresholdValidation(error = "Threshold must be between 1.5 and 3.5 g")
        return ThresholdValidation(value = value)
    }
}
