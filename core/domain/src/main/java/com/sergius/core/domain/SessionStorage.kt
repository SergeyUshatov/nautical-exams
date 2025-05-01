package com.sergius.core.domain

interface SessionStorage {
    suspend fun fetch(): AuthInfo?
    suspend fun save(info: AuthInfo?)
}