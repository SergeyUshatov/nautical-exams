package com.sergius.core.domain.exam

import com.sergius.core.domain.util.DataError
import com.sergius.core.domain.util.Result
import kotlinx.coroutines.flow.Flow

typealias ExamId = String

interface LocalExamDataSource {
    fun getExams(): Flow<List<Exam>>
    suspend fun upsertExam(exam: Exam): Result<ExamId, DataError.Local>
    suspend fun upsertExams(exams: List<Exam>): Result<List<ExamId>, DataError.Local>
    suspend fun deleteExam(id: String)
    suspend fun deleteAllExams()
    suspend fun getQuestionSubjects(category: ExamCategory): Flow<List<String>>
    suspend fun getExamCategories(): Flow<List<ExamCategory>>
}