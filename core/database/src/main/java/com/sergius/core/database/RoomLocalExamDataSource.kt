package com.sergius.core.database

import android.database.sqlite.SQLiteFullException
import com.sergius.core.database.dao.ExamDao
import com.sergius.core.domain.exam.Exam
import com.sergius.core.domain.exam.ExamId
import com.sergius.core.domain.exam.LocalExamDataSource
import com.sergius.core.domain.util.DataError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.sergius.core.domain.util.Result

class RoomLocalExamDataSource(
    private val examDao: ExamDao
) : LocalExamDataSource {
    override fun getExams(): Flow<List<Exam>> {
        return examDao.getExams()
            .map { examEntities -> examEntities.map { it.toExam() } }
    }

    override suspend fun upsertExam(exam: Exam): Result<ExamId, DataError.Local> {
        return try {
            val entity = exam.toExamEntity()
            examDao.upsertExam(entity)
            Result.Success(entity.id)
        } catch (_: SQLiteFullException) {
            Result.Error(DataError.Local.DISK_FULL)
        }
    }

    override suspend fun upsertExams(exams: List<Exam>): Result<List<ExamId>, DataError.Local> {
        return try {
            val entities = exams.map { it.toExamEntity() }
            examDao.upsertExams(entities)
            Result.Success(entities.map { it.id })
        } catch (e: Exception) {
            TODO("Not yet implemented")
        }
    }

    override suspend fun deleteExam(id: String) {
        examDao.deleteExam(id)
    }

    override suspend fun deleteAllExams() {
        examDao.deleteAllExams()
    }
}