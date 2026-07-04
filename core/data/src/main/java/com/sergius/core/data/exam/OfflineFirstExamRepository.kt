package com.sergius.core.data.exam

import com.sergius.core.domain.exam.Answer
import com.sergius.core.domain.exam.AnswerId
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamCategorySubjects
import com.sergius.core.domain.exam.ExamHistory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamResult
import com.sergius.core.domain.exam.ExamResultId
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.LocalExamDataSource
import com.sergius.core.domain.exam.Question
import com.sergius.core.domain.exam.QuestionAndAnswer
import com.sergius.core.domain.exam.RemoteExamDataSource
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.core.domain.util.DataError
import com.sergius.core.domain.util.EmptyResult
import com.sergius.core.domain.util.ResultState
import com.sergius.core.domain.util.asEmptyDataResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class OfflineFirstExamRepository(
    private val localExamDataSource: LocalExamDataSource,
    private val firestore: RemoteExamDataSource,
    private val applicationScope: CoroutineScope
) : ExamRepository {
    override suspend fun syncQuestions(): EmptyResult<DataError> {
        return when (val result = firestore.getQuestions()) {
            is ResultState.Error -> result.asEmptyDataResult()
            is ResultState.Success -> {
                applicationScope.async {
                    localExamDataSource.upsertExams(result.data).asEmptyDataResult()
                }.await()
            }
        }
    }

    override suspend fun getQuestionsBySubject(subject: ExamSubject): List<Question> {
        return applicationScope.async {
            localExamDataSource.getQuestionsBySubject(subject)
        }.await()
    }

    override suspend fun getExamQuestionsByCategory(category: ExamCategory): List<Question> {
        return when (category) {
            ExamCategory.PNB -> {
                ExamCategorySubjects.PNB.subjects.map { getExamQuestionsBySubject(it) }
            }

            ExamCategory.PER -> {
                ExamCategorySubjects.PER.subjects.map { getExamQuestionsBySubject(it) }
            }

            ExamCategory.PER_REDUCED -> {
                ExamCategorySubjects.PER_REDUCED.subjects.map { getExamQuestionsBySubject(it) }
            }

            ExamCategory.PY -> {
                ExamCategorySubjects.PY.subjects.map { getExamQuestionsBySubject(it) }
            }

            ExamCategory.CY -> {
                ExamCategorySubjects.CY.subjects.map { getExamQuestionsBySubject(it) }
            }

            else -> emptyList()
        }.flatten()
    }

    override suspend fun getExamQuestionsBySubject(subject: ExamSubject): List<Question> {
        return applicationScope.async {
            localExamDataSource.getQuestionsBySubject(subject, subject.questionsAmount)
        }.await()
    }

    override suspend fun getUnansweredAndIncorrectQuestionsBySubject(subject: ExamSubject, userId: String): List<Question> {
        return applicationScope.async {
            val questionBySubject = localExamDataSource.getQuestionsBySubject(subject)
            val questionsWithAnswers = localExamDataSource.getQuestionsWithAnswers(userId)
            val correctlyAnsweredQuestionIds = questionsWithAnswers
                .filter { q: QuestionAndAnswer ->
                    val correctOption = q.options.find { o -> o.isCorrect }?.answerOption
                    q.question.subject == subject && q.answer.selectedOption == correctOption
                }.map { it.question.id }

            questionBySubject.filterNot { q -> correctlyAnsweredQuestionIds.contains(q.id) }
        }.await()
    }

    override suspend fun upsertAnswer(answer: Answer): ResultState<AnswerId, DataError> {
        return applicationScope.async {
            localExamDataSource.upsertAnswer(answer)
        }.await()
    }

    override suspend fun getQuestionSubjectsWithStatistics(category: ExamCategory, userId: String): List<SubjectWithStatistics> {
        return applicationScope.async {
            val questionsWithAnswers = localExamDataSource.getQuestionsWithAnswers(userId = userId)
            val questionsCountBySubject = if (category == ExamCategory.PNB) {
                localExamDataSource.getQuestionsCountBySubject(category) +
                        localExamDataSource.getQuestionsCountBySubject(ExamCategory.PER)
            } else {
                localExamDataSource.getQuestionsCountBySubject(category)
            }

            questionsCountBySubject.map { questionsBySubject ->
                val answers: List<QuestionAndAnswer> = questionsWithAnswers.filter { qa ->
                    qa.question.subject == questionsBySubject.subject
                }

                val correctAnswers = answers.filter { answer ->
                    answer.answer.selectedOption == answer.options.find { o -> o.isCorrect }?.answerOption
                }

                val incorrectAnswers = answers.filterNot { answer ->
                    answer.answer.selectedOption == answer.options.find { o -> o.isCorrect }?.answerOption
                }

                SubjectWithStatistics(
                    id = "",
                    subject = questionsBySubject.subject,
                    totalQuestions = questionsBySubject.count,
                    correctAnswers = correctAnswers.size,
                    incorrectAnswers = incorrectAnswers.size
                )
            }
        }.await()
    }

    override fun getQuestionSubjectsWithStatisticsAsFlow(
        category: ExamCategory,
        userId: String
    ): Flow<List<SubjectWithStatistics>> {
        val questionsWithAnswersFlow = localExamDataSource.getQuestionsWithAnswersAsFlow(userId = userId)
        val questionsCountBySubjectFlow = localExamDataSource.getQuestionsCountBySubjectByFlow(category)
        return combine(
            questionsWithAnswersFlow,
            questionsCountBySubjectFlow
        ) { questionsWithAnswers, questionsCountBySubject ->
            questionsCountBySubject.map { questionsBySubject ->
                val answers: List<QuestionAndAnswer> = questionsWithAnswers.filter { qa ->
                    qa.question.subject == questionsBySubject.subject
                }

                val correctAnswers = answers.filter { answer ->
                    answer.answer.selectedOption == answer.options.find { o -> o.isCorrect }?.answerOption
                }

                val incorrectAnswers = answers.filterNot { answer ->
                    answer.answer.selectedOption == answer.options.find { o -> o.isCorrect }?.answerOption
                }

                SubjectWithStatistics(
                    id = "",
                    subject = questionsBySubject.subject,
                    totalQuestions = questionsBySubject.count,
                    correctAnswers = correctAnswers.size,
                    incorrectAnswers = incorrectAnswers.size
                )
            }
        }
    }

    override suspend fun upsertExamResult(examResult: ExamResult): String {
        return applicationScope.async {
            val localResult = localExamDataSource.upsertExamResult(examResult)
            if (localResult is ResultState.Success) {
                localResult.data
            } else {
                ""
            }
        }.await()
    }

    override suspend fun getExamResult(examResultId: ExamResultId): ExamResult {
        return applicationScope.async {
            localExamDataSource.getExamResult(examResultId)
        }.await()
    }

    override suspend fun upsertAnswers(answers: List<Answer>): List<Answer> {
        return applicationScope.async {
            val answerIds = localExamDataSource.upsertAnswers(answers)
            if (answerIds is ResultState.Success) {
                answerIds.data
            } else {
                emptyList()
            }
        }.await()
    }

    override suspend fun getExamsHistory(category: ExamCategory): List<ExamHistory> {
        return applicationScope.async {
            localExamDataSource.getExamsHistory(category)
        }.await()
    }

    override suspend fun resetProgress() {
        applicationScope.async {
            localExamDataSource.resetProgress()
        }.await()
    }

    override suspend fun getQuestionsAmount(): Int {
        return applicationScope.async {
            localExamDataSource.countQuestions()
        }.await()
    }

    override fun questionsAmountAsFlow(): Flow<Int> {
        return localExamDataSource.countQuestionsAsFlow()
    }
}