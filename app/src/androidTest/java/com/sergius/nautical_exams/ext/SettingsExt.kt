package com.sergius.nautical_exams.ext

import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.LocalExamDataSource
import kotlinx.coroutines.runBlocking
import org.awaitility.Awaitility.await
import java.time.Duration

fun waiUntilQuestionsSynced(dataSource: LocalExamDataSource, subject: ExamSubject, duration: Long = 10L, pollInterval: Long = 1L) {
    await()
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
}

fun waitUntilProgressReset(dataSource: LocalExamDataSource, userId: String, duration: Long = 5L, pollInterval: Long = 500L) {
    await()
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
}