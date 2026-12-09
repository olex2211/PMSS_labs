package com.example.lab1

import com.example.lab1.domain.rule.ThresholdValidator
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/** User input is a validation result, never an exception or implicit clamp. */
@RunWith(Parameterized::class)
class ThresholdValidatorTest(private val input: String, private val expected: Float?) {
    @Test fun acceptsOnlySafePlainDecimalsInTheSupportedRange() {
        val actual = ThresholdValidator.validate(input)
        assertEquals("validity for <$input>", expected != null, actual.isValid)
        if (expected == null) {
            assertNull(actual.value)
            assertFalse("Invalid input needs an explanation", actual.error.isNullOrBlank())
        } else {
            assertEquals(expected, actual.value!!, 0f)
            assertNull(actual.error)
        }
    }

    companion object {
        @JvmStatic @Parameterized.Parameters(name = "{index}: <{0}> -> {1}")
        fun cases(): List<Array<Any?>> = listOf(
            arrayOf("1.5", 1.5f), arrayOf("3.5", 3.5f), arrayOf("2.5", 2.5f),
            arrayOf("2", 2f), arrayOf("2,75", 2.75f), arrayOf(" 2.25 ", 2.25f),
            arrayOf("1.5000", 1.5f), arrayOf("3.5000", 3.5f),
            arrayOf("", null), arrayOf("   ", null), arrayOf(".", null), arrayOf(",", null),
            arrayOf("-", null), arrayOf("+", null), arrayOf("1,2.3", null), arrayOf("2..5", null),
            arrayOf("2,,5", null), arrayOf("abc", null), arrayOf("2 g", null),
            arrayOf("NaN", null), arrayOf("Infinity", null), arrayOf("-Infinity", null),
            arrayOf("1e30", null), arrayOf("2e0", null), arrayOf("0x1.4p1", null),
            arrayOf("0", null), arrayOf("-2.5", null), arrayOf("1.4999", null), arrayOf("3.5001", null),
            arrayOf("10000000000000000000000000000000", null), arrayOf("2\n5", null)
        )
    }
}
