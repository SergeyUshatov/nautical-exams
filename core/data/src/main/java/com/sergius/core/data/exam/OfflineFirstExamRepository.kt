package com.sergius.core.data.exam

import com.sergius.core.domain.exam.Answer
import com.sergius.core.domain.exam.Exam
import com.sergius.core.domain.exam.ExamCategory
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

class OfflineFirstExamRepository(
    private val localExamDataSource: LocalExamDataSource,
    private val remoteExamDataSource: RemoteExamDataSource,
    private val applicationScope: CoroutineScope
) : ExamRepository {
    override fun getExams(): Flow<List<Exam>> {
        return localExamDataSource.getExams()
    }

    override suspend fun fetchExams(): EmptyResult<DataError> {
        return when (val result = remoteExamDataSource.getExams()) {
            is ResultState.Error -> result.asEmptyDataResult()
            is ResultState.Success -> {
                applicationScope.async {
                    localExamDataSource.upsertExams(result.data).asEmptyDataResult()
                }.await()
            }
        }
    }

    override suspend fun upsertExam(exam: Exam): EmptyResult<DataError> {
        val localResult = localExamDataSource.upsertExam(exam)
        if (localResult !is ResultState.Success) {
            return localResult.asEmptyDataResult()
        }

        val examWithId = exam.copy(id = localResult.data)
        val remoteResult = remoteExamDataSource.postExam(exam = examWithId)

        return when (remoteResult) {
            is ResultState.Error -> {
                ResultState.Success(Unit)
            }

            is ResultState.Success -> {
                applicationScope.async {
                    localExamDataSource.upsertExam(remoteResult.data).asEmptyDataResult()
                }.await()
            }
        }
    }

    override suspend fun deleteExam(id: String) {
        localExamDataSource.deleteExam(id)
        applicationScope.async {
            remoteExamDataSource.deleteExam(id)
        }.await()
    }

    override suspend fun getQuestions(): EmptyResult<DataError> {
        return when (val result = remoteExamDataSource.getQuestions()) {
            is ResultState.Error -> result.asEmptyDataResult()
            is ResultState.Success -> {
                applicationScope.async {
                    localExamDataSource.upsertExams(result.data).asEmptyDataResult()
                }.await()
            }

            else -> result.asEmptyDataResult()
        }
    }

    override suspend fun getQuestionSubjects(category: ExamCategory): List<ExamSubject> {
        return applicationScope.async {
            localExamDataSource.getQuestionSubjects(category)
        }.await()
    }

    override suspend fun getExamsCategories(): List<ExamCategory> {
        return applicationScope.async {
            localExamDataSource.getExamCategories()
        }.await()
    }

    override suspend fun getQuestionsBySubject(subject: ExamSubject): List<Question> {
        return applicationScope.async {
            localExamDataSource.getQuestionsBySubject(subject)
        }.await()
    }

    override suspend fun getExamQuestionsBySubject(subject: ExamSubject): List<Question> {
        return return applicationScope.async {
            localExamDataSource.getQuestionsBySubject(subject, subject.questionsAmount)
        }.await()
    }

    override suspend fun getUnansweredAndIncorrectQuestionsBySubject(subject: ExamSubject): List<Question> {
        return applicationScope.async {
            val questionBySubject = localExamDataSource.getQuestionsBySubject(subject)
            val questionsWithAnswers = localExamDataSource.getQuestionsWithAnswers()
            val correctlyAnsweredQuestionIds = questionsWithAnswers
                .filter { q: QuestionAndAnswer ->
                    val correctOption = q.options.find { o -> o.isCorrect }?.answerOption
                    q.question.subject == subject && q.answer.selectedOption == correctOption
                }.map { it.question.id }

            questionBySubject.filterNot { q -> correctlyAnsweredQuestionIds.contains(q.id) }
        }.await()
    }

//    override suspend fun upsertAnswer(answer: Answer): EmptyResult<DataError> {
//        return applicationScope.async {
//            val answerId = localExamDataSource.upsertAnswer(answer)
//            if (answerId !is ResultState.Success) {
//                answerId.asEmptyDataResult()
//            } else {
//                ResultState.Success(Unit)
//            }
//        }.await()
//    }

    override suspend fun upsertAnswer(answer: Answer, examResultId: ExamResultId
    ): EmptyResult<DataError> {
        return applicationScope.async {
            val answerId = localExamDataSource.upsertAnswer(answer, examResultId)
            if (answerId !is ResultState.Success) {
                answerId.asEmptyDataResult()
            } else {
                ResultState.Success(Unit)
            }
        }.await()
    }

    override suspend fun getQuestionSubjectsWithStatistics(category: ExamCategory): List<SubjectWithStatistics> {
        return applicationScope.async {
            val questionsWithAnswers = localExamDataSource.getQuestionsWithAnswers()
            val questionsCountBySubject = localExamDataSource.getQuestionsCountBySubject(category)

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
}