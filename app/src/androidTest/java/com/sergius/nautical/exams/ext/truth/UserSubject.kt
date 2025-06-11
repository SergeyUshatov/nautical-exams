package com.sergius.nautical.exams.ext.truth

import com.sergius.core.domain.exam.User
import com.google.common.truth.FailureMetadata
import com.google.common.truth.Subject
import com.google.common.truth.Truth

class UserSubject(
    metadata: FailureMetadata,
    subject: User?
): Subject(metadata, subject) {
    private var actual: User? = null

    init {
        this.actual = subject
    }

    fun hasExternalId(expectedId: String): UserSubject {
        externalId().isNotNull()
        externalId().isEqualTo(expectedId)
        return this
    }

    fun hasId(): UserSubject {
        id().isNotNull()
        id().isNotEmpty()
        return this
    }

    private fun id() = check("id").that(actual!!.id)
    private fun externalId() = check("externalId").that(actual!!.externalId)

    companion object {
        fun assertThat(user: User?): UserSubject {
            return Truth.assertAbout(user()).that(user)
        }

        fun user(): Factory<UserSubject, User> {
            return Factory { metadata, subject -> UserSubject(metadata, subject) }
        }
    }
}