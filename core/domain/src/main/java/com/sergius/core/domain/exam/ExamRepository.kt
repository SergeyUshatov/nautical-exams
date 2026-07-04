package com.sergius.core.domain.exam

import com.sergius.core.domain.util.DataError
import com.sergius.core.domain.util.EmptyResult
import com.sergius.core.domain.util.ResultState
import kotlinx.coroutines.flow.Flow

interface ExamRepository {
    suspend fun syncQuestions(): EmptyResult<DataError>
    suspend fun getQuestionsBySubject(subject: ExamSubject): List<Question>
    suspend fun getExamQuestionsByCategory(category: ExamCategory): List<Question>
    suspend fun getExamQuestionsBySubject(subject: ExamSubject): List<Question>
    suspend fun getQuestionSubjectsWithStatistics(category: ExamCategory, userId: String): List<SubjectWithStatistics>
    fun getQuestionSubjectsWithStatisticsAsFlow(category: ExamCategory, userId: String): Flow<List<SubjectWithStatistics>>
    suspend fun getUnansweredAndIncorrectQuestionsBySubject(subject: ExamSubject, userId: String): List<Question>

    suspend fun upsertAnswer(answer: Answer): ResultState<AnswerId, DataError>
    suspend fun upsertAnswers(answers: List<Answer>): List<Answer>

    suspend fun upsertExamResult(examResult: ExamResult): String
    suspend fun getExamResult(examResultId: ExamResultId): ExamResult

    suspend fun getExamsHistory(category: ExamCategory): List<ExamHistory>
    suspend fun resetProgress()
    suspend fun getQuestionsAmount(): Int
    fun questionsAmountAsFlow(): Flow<Int>
}