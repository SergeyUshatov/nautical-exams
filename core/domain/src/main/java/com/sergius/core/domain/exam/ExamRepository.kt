package com.sergius.core.domain.exam

import com.sergius.core.domain.util.DataError
import com.sergius.core.domain.util.EmptyResult
import kotlinx.coroutines.flow.Flow

interface ExamRepository {
    fun getExams(): Flow<List<Exam>>
    suspend fun fetchExams(): EmptyResult<DataError>
    suspend fun upsertExam(exam: Exam): EmptyResult<DataError>
    suspend fun deleteExam(id: String)

    suspend fun getQuestions(): EmptyResult<DataError>
    suspend fun getQuestionSubjects(category: ExamCategory): List<ExamSubject>

    suspend fun getExamsCategories(): List<ExamCategory>

    suspend fun getQuestionsBySubject(subject: ExamSubject): List<Question>
    suspend fun getExamQuestionsBySubject(subject: ExamSubject): List<Question>
    suspend fun getQuestionSubjectsWithStatistics(category: ExamCategory, userId: String): List<SubjectWithStatistics>
    suspend fun getUnansweredAndIncorrectQuestionsBySubject(subject: ExamSubject, userId: String): List<Question>

    suspend fun upsertAnswer(answer: Answer, examResultId: ExamResultId): EmptyResult<DataError>
    suspend fun upsertAnswers(answers: List<Answer>): List<Answer>

    suspend fun upsertExamResult(examResult: ExamResult): String
    suspend fun getExamResult(examResultId: ExamResultId): ExamResult

    suspend fun getExamsHistory(category: ExamCategory): List<ExamHistory>
    suspend fun resetProgress()
    suspend fun getUserByExternalId(externalId: String): User
}