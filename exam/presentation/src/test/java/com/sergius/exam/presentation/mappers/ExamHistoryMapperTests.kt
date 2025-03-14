package com.sergius.exam.presentation.mappers

import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamHistory
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.exam.truth.extension.ExamHistoryUISubject.Companion.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.util.stream.Stream
import kotlin.test.assertTrue

class ExamHistoryMapperTests {

    @Test
    fun `test long converted to date string`() {
        val regex = "\\d{2}.\\d{2}.\\d{4} \\d{2}:\\d{2}".toRegex()
        val longVal = System.currentTimeMillis()
        val dateString = longVal.toDateString()

        assertTrue(dateString.matches(regex))
    }

    @ParameterizedTest(name = "- {0}")
    @MethodSource("testData")
    fun `test examHistory converted to examHistoryUi`(description: String, examHistory: ExamHistory, expectedStatus: ExamStatus) {
        val result = examHistory.toExamHistoryUI()
        assertThat(result)
            .hasId(examHistory.id)
            .hasCorrectAnswers(examHistory.correctAnswers)
            .hasTotalQuestions(examHistory.totalQuestions)
            .hasDate(examHistory.date.toDateString())
            .hasStatus(expectedStatus)
            .hasOnClick()
    }

    companion object {
        @JvmStatic
        fun testData(): Stream<Arguments> {
            val examHistoryPassed = ExamHistory(
                id = "1",
                category = ExamCategory.PNB,
                correctAnswers = 10,
                totalQuestions = 10,
                date = System.currentTimeMillis()
            )
            val examHistoryFailed = ExamHistory(
                id = "1",
                category = ExamCategory.PNB,
                correctAnswers = 9,
                totalQuestions = 10,
                date = System.currentTimeMillis()
            )

            return Stream.of(
                Arguments.of("test examHistory with status Passed", examHistoryPassed, ExamStatus.Passed),
                Arguments.of("test examHistory with status Failed", examHistoryFailed, ExamStatus.Failed),
            )
        }
    }
}