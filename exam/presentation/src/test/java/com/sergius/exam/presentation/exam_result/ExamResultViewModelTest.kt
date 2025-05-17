package com.sergius.exam.presentation.exam_result

import app.cash.turbine.test
import com.sergius.common.test.MainCoroutineExtension
import com.sergius.core.domain.exam.AnswerDetails
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamResult
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.Question
import com.sergius.core.domain.exam.QuestionOption
import com.sergius.core.domain.exam.User
import com.sergius.exam.domain.ExamResultUi
import com.sergius.exam.presentation.mappers.toExamResultUi
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MainCoroutineExtension::class)
class ExamResultViewModelTest {

    private var examRepo: ExamRepository = mockk(relaxed = true)
    private lateinit var viewmodel: ExamResultViewModel

    @BeforeEach
    fun setup() {
        coEvery { examRepo.getUserByExternalId("1") } returns User(id = "1", externalId = "1")
        viewmodel = ExamResultViewModel(examRepo)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `test updates exam result`() = runTest {
        val examResultUi = ExamResultUi()
        val examResult = ExamResult(
            id = "1",
            userId = "1",
            createdAt = System.currentTimeMillis(),
            category = ExamCategory.PER,
            type = ExamResultType.Simulation,
            answers = listOf(
                AnswerDetails(
                    id = "1",
                    answeredAt = System.currentTimeMillis(),
                    questionId = "1",
                    questionNumber = 1,
                    question = Question(
                        id = "1",
                        question = "question",
                        subject = ExamSubject.PER_METEOROLOGY,
                        options = listOf(QuestionOption(id = "1", answerOption = AnswerOption.A, optionText = "A", isCorrect = true)),
                        examId = "1"
                    ),
                    selectedOption = AnswerOption.A,
                    correctOption = AnswerOption.A,
                    isCorrect = true,
                    examResultId = "1",
                )
            )
        )
        coEvery { examRepo.getExamResult(any()) } returns examResult

        viewmodel.examResult.test {
            val item = awaitItem()
            Assertions.assertEquals(item, examResultUi)
            viewmodel.updateExamResult("1")
            val item2 = awaitItem()
            Assertions.assertEquals(item2, examResult.toExamResultUi())
        }
    }
}