package com.sergius.admob.data

import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.lang.IllegalArgumentException
import java.util.stream.Stream
import kotlin.random.Random
import kotlin.test.assertEquals

class RandomExtTest {

    @Test
    fun `test randomDelay in default range`() {
        val min = 0L
        val max = 10000L
        val randomDelay = Random.nextDelay()

        assertTrue(randomDelay in min..max, "Generated value should be within the range [$min, $max]")
    }

    @ParameterizedTest
    @MethodSource("data")
    fun `test randomDelay min value`(min: Long, max: Long, expectedMessage: String) {
        val exception: Exception? = assertThrows(IllegalArgumentException::class.java, {
            Random.nextDelay(minMillis = min, maxMillis = max)
        })

        assertNotNull(exception)
        assertEquals(expectedMessage, exception.message)
    }

    companion object {
        @JvmStatic
        fun data() = Stream.of(
            Arguments.of(-1L, 10000L, "Minimum delay must be non-negative"),
            Arguments.of(1000L, 999L, "Maximum delay must be greater than or equal to minimum delay"),
        )
    }
}