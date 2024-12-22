package com.sergius.core.database

import android.database.sqlite.SQLiteFullException
import com.sergius.core.database.dao.ExamDao
import com.sergius.core.database.dao.ExamWithQuestionsDao
import com.sergius.core.database.dao.OptionDao
import com.sergius.core.database.dao.QuestionDao
import com.sergius.core.database.entities.ExamWithQuestions
import com.sergius.core.database.mappers.toExam
import com.sergius.core.database.mappers.toExamEntity
import com.sergius.core.database.mappers.toQuestionEntity
import com.sergius.core.database.mappers.toQuestionOptionEntity
import com.sergius.core.domain.exam.Exam
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamId
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.LocalExamDataSource
import com.sergius.core.domain.util.DataError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.sergius.core.domain.util.Result
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList

class RoomLocalExamDataSource(
    private val examDao: ExamDao,
    private val questionsDao: QuestionDao,
    private val optionDao: OptionDao,
    private val examWithQuestionsDao: ExamWithQuestionsDao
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
            val examEntities = mutableListOf<String>()

            exams.forEach { exam ->
                val examEntity = exam.toExamEntity()
                examDao.upsertExam(examEntity)
                examEntities.add(examEntity.id)
                exam.questions.forEach { question ->
                    var questionEntity = question.toQuestionEntity().copy(examId = examEntity.id)
                    questionsDao.upsertQuestion(questionEntity)
                    val optionEntities = question.options.map {
                        it.toQuestionOptionEntity().copy(questionId = questionEntity.id)
                    }
                    optionDao.upsertOptions(optionEntities)
                }
            }

            Result.Success(examEntities)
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

    override suspend fun getQuestionSubjects(category: ExamCategory): Flow<List<String>> {
        return examWithQuestionsDao.getExamWithQuestions(category.name)
    }

    override suspend fun getExamCategories(): Flow<List<ExamCategory>> {
        return examDao.getExamsCategories()
    }
}