package com.sergius.core.database

import android.database.sqlite.SQLiteFullException
import com.sergius.core.database.dao.AnswerDao
import com.sergius.core.database.dao.ExamDao
import com.sergius.core.database.dao.ExamResultDao
import com.sergius.core.database.dao.ExamResultWithAnswers
import com.sergius.core.database.dao.ExamWithQuestionsDao
import com.sergius.core.database.dao.OptionDao
import com.sergius.core.database.dao.QuestionDao
import com.sergius.core.database.dao.QuestionsWithOptionsDao
import com.sergius.core.database.dao.UserDao
import com.sergius.core.database.mappers.toAnswer
import com.sergius.core.database.mappers.toAnswerEntity
import com.sergius.core.database.mappers.toExam
import com.sergius.core.database.mappers.toExamEntity
import com.sergius.core.database.mappers.toExamHistory
import com.sergius.core.database.mappers.toExamResult
import com.sergius.core.database.mappers.toExamResultEntity
import com.sergius.core.database.mappers.toQuestion
import com.sergius.core.database.mappers.toQuestionAndAnswer
import com.sergius.core.database.mappers.toQuestionCountBySubject
import com.sergius.core.database.mappers.toQuestionEntity
import com.sergius.core.database.mappers.toQuestionOptionEntity
import com.sergius.core.database.mappers.toUser
import com.sergius.core.database.mappers.toUserEntity
import com.sergius.core.database.views.ExamResultHistoryView
import com.sergius.core.domain.exam.Answer
import com.sergius.core.domain.exam.AnswerId
import com.sergius.core.domain.exam.Exam
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamHistory
import com.sergius.core.domain.exam.ExamId
import com.sergius.core.domain.exam.ExamResult
import com.sergius.core.domain.exam.ExamResultId
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.LocalExamDataSource
import com.sergius.core.domain.exam.Question
import com.sergius.core.domain.exam.QuestionAndAnswer
import com.sergius.core.domain.exam.QuestionCountBySubject
import com.sergius.core.domain.exam.User
import com.sergius.core.domain.exam.UserId
import com.sergius.core.domain.util.DataError
import com.sergius.core.domain.util.ResultState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.collections.map

class RoomLocalExamDataSource(
    private val examDao: ExamDao,
    private val userDao: UserDao,
    private val questionsDao: QuestionDao,
    private val optionDao: OptionDao,
    private val examWithQuestionsDao: ExamWithQuestionsDao,
    private val questionsWithOptionsDao: QuestionsWithOptionsDao,
    private val answerDao: AnswerDao,
    private val examResultDao: ExamResultDao,
    private val examResultWithAnswers: ExamResultWithAnswers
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
        } catch (_: SQLiteFullException) {
            ResultState.Error(DataError.Local.DISK_FULL)
        }
    }

    override suspend fun deleteExam(id: String) {
        examDao.deleteExam(id)
    }

    override suspend fun deleteAllExams() {
        examDao.deleteAllExams()
    }

    override suspend fun getQuestionSubjects(category: ExamCategory): List<ExamSubject> {
        return examWithQuestionsDao.getSubjectsByCategory(category)
    }

    override suspend fun getExamCategories(): List<ExamCategory> {
        return examDao.getExamsCategories()
    }

    override fun getQuestionsBySubject(subject: ExamSubject): List<Question> {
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

    override suspend fun upsertAnswer(answer: Answer, examResultId: ExamResultId): ResultState<AnswerId, DataError.Local> {
        return try {
            val existingAnswer = answerDao.getAnswerByQuestionId(answer.questionId, examResultId)
            val entity = existingAnswer?.copy(selectedOption = answer.selectedOption)
                ?: answer.toAnswerEntity()

            answerDao.upsertAnswer(entity)
            ResultState.Success(entity.id)
        } catch (_: SQLiteFullException) {
            ResultState.Error(DataError.Local.DISK_FULL)
        }
    }

    override suspend fun getQuestionsWithAnswers(userId: String): List<QuestionAndAnswer> {
        return questionsDao.getQuestionsWithAnswers(userId = userId)
            .map { it.toQuestionAndAnswer() }
    }

    override suspend fun getQuestionsCountBySubject(category: ExamCategory): List<QuestionCountBySubject> {
        return questionsDao.getQuestionsCountBySubject(category)
            .map { it.toQuestionCountBySubject() }
    }

    override fun getQuestionsBySubject(subject: ExamSubject, limit: Int): List<Question> {
        return questionsWithOptionsDao.getQuestionsWithOptions(subject, limit)
            .map { it.toQuestion() }
    }

    override suspend fun upsertExamResult(examResult: ExamResult): ResultState<ExamResultId, DataError.Local> {
        return try {
            val entity = examResult.toExamResultEntity()
            examResultDao.upsertExamResult(entity)
            ResultState.Success(entity.id)
        } catch (_: SQLiteFullException) {
            ResultState.Error(DataError.Local.DISK_FULL)
        }
    }

    override fun getExamResult(examResultId: ExamResultId): ExamResult {
        val entity = examResultWithAnswers.getExamResultWithAnswers(examResultId)
        val questionIds = entity.answers.map { it.questionId }
        val questionsWithOptions = questionsWithOptionsDao.getQuestionsWithOptions(questionIds)
        return entity.toExamResult(questionsWithOptions)
    }

    override suspend fun upsertAnswers(answers: List<Answer>): ResultState<List<Answer>, DataError.Local> {
        return try {
            val entities = answers.map { it.toAnswerEntity() }
            answerDao.upsertAnswers(entities)
            val resultAnswers = entities.map { it.toAnswer() }
            ResultState.Success(resultAnswers)
        } catch (_: SQLiteFullException) {
            ResultState.Error(DataError.Local.DISK_FULL)
        }
    }

    override suspend fun getExamsHistory(category: ExamCategory): List<ExamHistory> {
        val entities: List<ExamResultHistoryView> = examResultDao.getExamResults(category)
        return entities.map { it.toExamHistory() }
    }

    override suspend fun resetProgress() {
        answerDao.deleteAnswers()
        examResultDao.deleteExams()
    }

    override suspend fun upsertUser(user: User): ResultState<UserId, DataError.Local> {
        return try {
            val userEntity = user.toUserEntity()
            userDao.upsertUser(userEntity)
            ResultState.Success(userEntity.id)
        } catch (_: SQLiteFullException) {
            ResultState.Error(DataError.Local.DISK_FULL)
        }
    }

    override fun getUserByExternalId(externalId: String): User {
        return userDao.getUserByExternalId(externalId).toUser()
    }
}