package com.sergius.nautical_exams.ext

import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.LocalExamDataSource
import kotlinx.coroutines.runBlocking
import org.awaitility.Awaitility.await
import org.awaitility.core.ConditionTimeoutException
import timber.log.Timber
import java.time.Duration

fun waiUntilQuestionsSynced(dataSource: LocalExamDataSource, subject: ExamSubject, duration: Long = 10L, pollInterval: Long = 1L) {
    val untilQuestionsSynced = await()
        .atMost(Duration.ofSeconds(duration))
        .pollInterval(Duration.ofSeconds(pollInterval))
        .until(
            {
                dataSource.getQuestionsBySubject(subject)
            },
            { list ->
                list.isNotEmpty()
            }
        )

    testAwait(onTimeoutMessage = "Wait until questions synced for subject: $subject") {
        untilQuestionsSynced
    }
}

fun waitUntilProgressReset(dataSource: LocalExamDataSource, userId: String, duration: Long = 5L, pollInterval: Long = 500L) {
    val until = await()
        .atMost(Duration.ofSeconds(duration))
        .pollInterval(Duration.ofMillis(pollInterval))
        .until(
            {
                runBlocking {
                    dataSource.getQuestionsWithAnswers(userId)
                }
            },
            { list -> list.isEmpty() }
        )

    testAwait(onTimeoutMessage = "Wait until progress reset for user: $userId") {
        until
    }
}

private fun testAwait(onTimeoutMessage: String, code: () -> Unit = {}) {
    try {
        code()
    } catch (_: ConditionTimeoutException) {
        Timber.e(onTimeoutMessage)
    }
}