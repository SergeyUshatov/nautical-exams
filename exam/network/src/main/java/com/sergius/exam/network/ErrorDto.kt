package com.sergius.exam.network

import kotlinx.serialization.Serializable

@Serializable
data class ErrorDto(
    val reason: String? = null,
    val devMessage: Map<String, String>? = null,
)
