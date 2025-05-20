package com.sergius.core.domain.ext

import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

fun String.toCreatedAt(): Long {
    val dateFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
    val parsed = ZonedDateTime.parse(this, dateFormat)
    return parsed.toInstant().toEpochMilli()
}