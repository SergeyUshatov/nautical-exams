package com.sergius.nautical_exams.ext.truth

import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth
import com.sergius.core.domain.AppSettings
import kotlinx.coroutines.runBlocking

class AppSettingsSubject(
    metadata: FailureMetadata,
    subject: AppSettings?
): Subject(metadata, subject) {
    private var actual: AppSettings? = null

    init {
        this.actual = subject
    }

    fun hasNoCurrentUserId(): AppSettingsSubject {
        runBlocking {
            val userId = actual?.getCurrentUserId()
            check("userId in appSettings").that(userId).isEmpty()
        }
        return this
    }

    fun hasCurrentUserId(): AppSettingsSubject {
        runBlocking {
            val userId = actual?.getCurrentUserId()
            check("userId in appSettings").that(userId).isNotEmpty()
        }
        return this
    }

    fun hasCurrentUserId(expectedUserId: String): AppSettingsSubject {
        runBlocking {
            val userId = actual?.getCurrentUserId()
            check("userId in appSettings").that(userId).isEqualTo(expectedUserId)
        }
        return this
    }

    companion object {
        fun assertThat(appSettings: AppSettings?): AppSettingsSubject {
            return Truth.assertAbout(appSettings()).that(appSettings)
        }

        fun appSettings(): Factory<AppSettingsSubject, AppSettings> {
            return Factory { metadata, subject -> AppSettingsSubject(metadata, subject) }
        }
    }
}