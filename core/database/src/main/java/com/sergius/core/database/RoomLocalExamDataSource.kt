package com.sergius.core.database

import android.database.sqlite.SQLiteFullException
import com.sergius.core.database.dao.AnswerDao
import com.sergius.core.database.dao.ExamDao
import com.sergius.core.database.dao.ExamWithQuestionsDao
import com.sergius.core.database.dao.OptionDao
import com.sergius.core.database.dao.QuestionDao
import com.sergius.core.database.dao.QuestionsWithOptionsDao
import com.sergius.core.database.mappers.toAnswerEntity
import com.sergius.core.database.mappers.toExam
import com.sergius.core.database.mappers.toExamEntity
import com.sergius.core.database.mappers.toQuestion
import com.sergius.core.database.mappers.toQuestionAndAnswer
import com.sergius.core.database.mappers.toQuestionCountBySubject
import com.sergius.core.database.mappers.toQuestionEntity
import com.sergius.core.database.mappers.toQuestionOptionEntity
import com.sergius.core.domain.exam.Answer
import com.sergius.core.domain.exam.AnswerId
import com.sergius.core.domain.exam.Exam
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamId
import com.sergius.core.domain.exam.LocalExamDataSource
import com.sergius.core.domain.exam.Question
import com.sergius.core.domain.exam.QuestionAndAnswer
import com.sergius.core.domain.exam.QuestionCountBySubject
import com.sergius.core.domain.util.DataError
import com.sergius.core.domain.util.ResultState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomLocalExamDataSource(
    private val examDao: ExamDao,
    private val questionsDao: QuestionDao,
    private val optionDao: OptionDao,
    private val examWithQuestionsDao: ExamWithQuestionsDao,
    private val questionsWithOptionsDao: QuestionsWithOptionsDao,
    private val answerDao: AnswerDao,
) : LocalExamDataSource {
    override fun getExams(): Flow<List<Exam>> {
        return examDao.getExams()
            .map { examEntities -> examEntities.map { it.toExam() } }
    }

    override suspend fun upsertExam(exam: Exam): ResultState<ExamId, DataError.Local> {
        return try {
            val entity = exam.toExamEntity()
            examDao.upsertExam(entity)
            ResultState.Success(entity.id)
        } catch (_: SQLiteFullException) {
            ResultState.Error(DataError.Local.DISK_FULL)
        }
    }

    override suspend fun upsertExams(exams: List<Exam>): ResultState<List<ExamId>, DataError.Local> {
        return try {
            val examEntities = mutableListOf<String>()

            exams.forEach { exam ->
                val existingExamEntity = examDao.getExam(
                    year = exam.year,
                    month = exam.month,
                    category = exam.category.name,
                    examNumber = exam.examNumber,
                    liberated = exam.liberated
                )
                val examEntity = existingExamEntity ?: exam.toExamEntity()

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

            ResultState.Success(examEntities)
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

    override suspend fun getExamCategories(): List<ExamCategory> {
        return examDao.getExamsCategories()
    }

    override fun getQuestionsBySubject(subject: String): List<Question> {
        return questionsWithOptionsDao.getQuestionsWithOptions(subject)
            .map { it.toQuestion() }
    }

    override suspend fun upsertAnswer(answer: Answer): ResultState<AnswerId, DataError.Local> {
        return try {
            val existingAnswer = answerDao.getAnswerByQuestionId(answer.questionId)
            val entity = existingAnswer?.copy(selectedOption = answer.selectedOption)
                ?: answer.toAnswerEntity()

            answerDao.upsertAnswer(entity)
            ResultState.Success(entity.id)
        } catch (_: SQLiteFullException) {
            ResultState.Error(DataError.Local.DISK_FULL)
        }
    }

    override suspend fun getQuestionsWithAnswers(): List<QuestionAndAnswer> {
        return questionsDao.getQuestionsWithAnswers()
            .map { it.toQuestionAndAnswer() }
    }

    override suspend fun getQuestionsCountBySubject(category: ExamCategory): List<QuestionCountBySubject> {
        return questionsDao.getQuestionsCountBySubject(category)
            .map { it.toQuestionCountBySubject() }
    }

    override fun getQuestionsBySubject(subject: String, limit: Int): List<Question> {
        return questionsWithOptionsDao.getQuestionsWithOptions(subject, limit)
            .map { it.toQuestion() }
    }
}