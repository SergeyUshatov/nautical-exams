package com.sergius.core.domain.exam

import com.sergius.core.domain.util.DataError
import com.sergius.core.domain.util.ResultState
import kotlinx.coroutines.flow.Flow

typealias ExamId = String
typealias AnswerId = String
typealias QuestionId = String
typealias ExamResultId = String
typealias SubjectId = String
typealias ExamModeId = String
typealias UserId = String

interface LocalExamDataSource {
    fun getExams(): Flow<List<Exam>>
    suspend fun upsertExam(exam: Exam): ResultState<ExamId, DataError.Local>
    suspend fun upsertExams(exams: List<Exam>): ResultState<List<ExamId>, DataError.Local>
    suspend fun deleteExam(id: String)
    suspend fun deleteAllExams()

    suspend fun getQuestionSubjects(category: ExamCategory): List<ExamSubject>
    suspend fun getExamCategories(): List<ExamCategory>
    suspend fun getQuestionsCountBySubject(category: ExamCategory): List<QuestionCountBySubject>
    fun getQuestionsBySubject(subject: ExamSubject): List<Question>
    fun getQuestionsBySubject(subject: ExamSubject, limit: Int): List<Question>

    suspend fun upsertAnswer(answer: Answer): ResultState<AnswerId, DataError.Local>
//    suspend fun upsertAnswer(answer: Answer, examResultId: ExamResultId): ResultState<AnswerId, DataError.Local>
    suspend fun getQuestionsWithAnswers(userId: String): List<QuestionAndAnswer>
    suspend fun upsertAnswers(answers: List<Answer>): ResultState<List<Answer>, DataError.Local>

    suspend fun upsertExamResult(examResult: ExamResult): ResultState<ExamResultId, DataError.Local>
    fun getExamResult(examResultId: ExamResultId): ExamResult

    suspend fun getExamsHistory(category: ExamCategory): List<ExamHistory>
    suspend fun resetProgress()
    suspend fun upsertUser(user: User): ResultState<UserId, DataError.Local>
    fun getUserByExternalId(externalId: String): User
}