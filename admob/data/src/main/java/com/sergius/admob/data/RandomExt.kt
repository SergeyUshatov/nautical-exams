package com.sergius.admob.data

import kotlin.random.Random

fun Random.randomDelay(
    minMillis: Long = 2000L,
    maxMillis: Long = 10000L
): Long {
    require(minMillis >= 0) { "Minimum delay must be non-negative" }
    require(maxMillis >= minMillis) { "Maximum delay must be greater than or equal to minimum delay" }
    return nextLong(minMillis, maxMillis + 1)
}