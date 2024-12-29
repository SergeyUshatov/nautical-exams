package com.sergius.core.domain.exam

import com.sergius.core.domain.util.DataError
import com.sergius.core.domain.util.ResultState
import kotlinx.coroutines.flow.Flow

typealias ExamId = String
typealias AnswerId = String

interface LocalExamDataSource {
    fun getExams(): Flow<List<Exam>>
    suspend fun upsertExam(exam: Exam): ResultState<ExamId, DataError.Local>
    suspend fun upsertExams(exams: List<Exam>): ResultState<List<ExamId>, DataError.Local>
    suspend fun deleteExam(id: String)
    suspend fun deleteAllExams()
    suspend fun getQuestionSubjects(category: ExamCategory): Flow<List<String>>
    suspend fun getExamCategories(): List<ExamCategory>
    fun getQuestionsBySubject(subject: String): List<Question>
    fun getQuestionsBySubject(subject: String, limit: Int): List<Question>
    suspend fun upsertAnswer(answer: Answer): ResultState<AnswerId, DataError.Local>
    suspend fun getQuestionsWithAnswers(): List<QuestionAndAnswer>
    suspend fun getQuestionsCountBySubject(category: ExamCategory): List<QuestionCountBySubject>
}