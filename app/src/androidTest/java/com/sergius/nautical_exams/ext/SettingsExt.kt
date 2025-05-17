package com.sergius.nautical_exams.ext

import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.LocalExamDataSource
import kotlinx.coroutines.runBlocking
import org.awaitility.Awaitility.await
import java.time.Duration

fun waiUntilQuestionsSynced(dataSource: LocalExamDataSource, subject: ExamSubject) {
    await()
        .atMost(Duration.ofSeconds(10))
        .pollInterval(Duration.ofSeconds(1))
        .until(
            {
                    dataSource.getQuestionsBySubject(subject)
            },
            { list ->
                list.isNotEmpty()
            }
        )
}

fun waitUntilProgressReset(dataSource: LocalExamDataSource, userId: String) {
    await()
        .atMost(Duration.ofSeconds(5))
        .pollInterval(Duration.ofMillis(500))
        .until(
            {
                runBlocking {
                    dataSource.getQuestionsWithAnswers(userId)
                }
            },
            { list -> list.isEmpty() }
        )
}