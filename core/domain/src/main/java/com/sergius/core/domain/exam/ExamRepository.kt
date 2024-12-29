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
    suspend fun getQuestionSubjects(category: ExamCategory): Flow<List<String>>
    suspend fun getExamsCategories(): List<ExamCategory>
    suspend fun getQuestionsBySubject(subject: String): List<Question>
    suspend fun getExamQuestionsBySubject(subject: ExamSubject): List<Question>
    suspend fun upsertAnswer(answer: Answer): EmptyResult<DataError>
    suspend fun getQuestionSubjectsWithStatistics(category: ExamCategory): List<SubjectWithStatistics>
    suspend fun getUnansweredAndIncorrectQuestionsBySubject(subject: String): List<Question>
}