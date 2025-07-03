package com.sergius.core.domain.ext

import com.sergius.core.domain.document.DocumentType
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

fun String.toCreatedAt(): Long {
    val dateFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
    val parsed = ZonedDateTime.parse(this, dateFormat)
    return parsed.toInstant().toEpochMilli()
}

fun String.toDocumentType(): DocumentType {
    try {
        return DocumentType.valueOf(this)
    } catch (e: Exception) {
        throw IllegalArgumentException("Invalid document type: $this", e)
    }
}