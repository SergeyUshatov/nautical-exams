package com.sergius.exam.fakes

import com.sergius.core.domain.exam.Answer
import com.sergius.core.domain.exam.AnswerDetails
import com.sergius.core.domain.exam.AnswerId
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamCategorySubjects
import com.sergius.core.domain.exam.ExamHistory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamResult
import com.sergius.core.domain.exam.ExamResultId
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.Question
import com.sergius.core.domain.exam.QuestionOption
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.core.domain.util.DataError
import com.sergius.core.domain.util.EmptyResult
import com.sergius.core.domain.util.ResultState
import com.sergius.exam.domain.ExamHistoryUI
import com.sergius.exam.generators.generateQuestions
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ExamRepositoryFake : ExamRepository {
    var statistics: List<SubjectWithStatistics> = defaultStats()

    private val examResult1 = ExamResult(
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

    private val testSubject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE
    val testListOfQuestion = mutableListOf(
        Question(
            id = "1",
            question = "test",
            subject = testSubject,
            options = listOf(
                QuestionOption(id = "1", answerOption = AnswerOption.A, optionText = "test", isCorrect = true),
                QuestionOption(id = "2", answerOption = AnswerOption.B, optionText = "test", isCorrect = false),
            )
        ),
        Question(
            id = "2",
            question = "test2",
            subject = testSubject,
            options = listOf(
                QuestionOption(id = "3", answerOption = AnswerOption.A, optionText = "test", isCorrect = true),
                QuestionOption(id = "4", answerOption = AnswerOption.B, optionText = "test", isCorrect = false),
            )
        )
    )

    private val examResults = mutableListOf(examResult1)

    private val history: MutableList<ExamHistory> = mutableListOf()

    override suspend fun syncQuestions(): EmptyResult<DataError> {
        testListOfQuestion.clear()
        testListOfQuestion.addAll(generateQuestions())
        return ResultState.Success(Unit)
    }

    override suspend fun getQuestionsBySubject(subject: ExamSubject): List<Question> {
        return testListOfQuestion
    }

    override suspend fun getExamQuestionsByCategory(category: ExamCategory): List<Question> {
        val subjects = when (category) {
            ExamCategory.PNB -> ExamCategorySubjects.PNB.subjects
            ExamCategory.PER -> ExamCategorySubjects.PER.subjects
            ExamCategory.PY -> ExamCategorySubjects.PY.subjects
            ExamCategory.CY -> ExamCategorySubjects.CY.subjects
            ExamCategory.PER_REDUCED -> ExamCategorySubjects.PER_REDUCED.subjects
            else -> emptyList()
        }

        return subjects.flatMap {
            getExamQuestionsBySubject(it)
                .take(it.questionsAmount)
        }
    }

    override suspend fun getExamQuestionsBySubject(subject: ExamSubject): List<Question> {
        return testListOfQuestion
            .filter { it.subject == subject }
    }

    private fun defaultStats(): List<SubjectWithStatistics> {
        val id = "1"
        val totalQuestions = 10
        val correctAnswers = 6
        val incorrectAnswers = 3
        return ExamCategorySubjects.PER.subjects.map {
            SubjectWithStatistics(id, it, totalQuestions, correctAnswers, incorrectAnswers)
        }
    }

    override suspend fun getQuestionSubjectsWithStatistics(
        category: ExamCategory,
        userId: String
    ): List<SubjectWithStatistics> {
        return statistics
    }

    override suspend fun getUnansweredAndIncorrectQuestionsBySubject(
        subject: ExamSubject,
        userId: String
    ): List<Question> {
        return testListOfQuestion
    }

    override suspend fun upsertAnswer(answer: Answer): ResultState<AnswerId, DataError> {
        return ResultState.Success("1")
    }

    override suspend fun upsertAnswers(answers: List<Answer>): List<Answer> {
        TODO("Not yet implemented")
    }

    override suspend fun upsertExamResult(examResult: ExamResult): String {
        if (examResults.any { it.id == examResult.id }) {
            examResults.removeIf { it.id == examResult.id }
        }

        val examRes = if (examResult.id == null) {
            examResult.copy(id = UUID.randomUUID().toString())
        } else {
            examResult
        }

        examResults.add(examRes)
        return examRes.id!!
    }

    override suspend fun getExamResult(examResultId: ExamResultId): ExamResult {
        return examResults.first { it.id == examResultId }
    }

    override suspend fun getExamsHistory(category: ExamCategory): List<ExamHistory> {
        return history
    }

    override suspend fun resetProgress() {
        TODO("Not yet implemented")
    }

    fun addExamHistory(elementHistory: ExamHistory) {
        history.add(elementHistory)
    }

    override fun getQuestionSubjectsWithStatisticsAsFlow(
        category: ExamCategory,
        userId: String
    ): Flow<List<SubjectWithStatistics>> {
        TODO("Not yet implemented")
    }

    override fun questionsAmountAsFlow(): Flow<Int> {
        TODO("Not yet implemented")
    }
}