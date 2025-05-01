package com.sergius.nautical_exams

import com.sergius.common.android_test.KoinTestRule
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.LocalExamDataSource
import com.sergius.core.domain.exam.User
import com.sergius.core.domain.util.map
import com.sergius.nautical_exams.di.testAppModule
import com.sergius.nautical_exams.ext.truth.AnswerDetailsSubject
import com.sergius.nautical_exams.ext.truth.ExamHistorySubject
import com.sergius.nautical_exams.ext.truth.ExamResultSubject
import com.sergius.nautical_exams.ext.truth.ExamsHistoryListSubject
import com.sergius.nautical_exams.ext.truth.QuestionsSubject
import com.sergius.nautical_exams.ext.truth.SubjectWithStatisticsListSubject
import com.sergius.nautical_exams.ext.truth.SubjectWithStatisticsSubject
import com.sergius.nautical_exams.ext.truth.UserSubject
import com.sergius.nautical_exams.generators.generateAnswer
import com.sergius.nautical_exams.generators.generateAnswers
import com.sergius.nautical_exams.generators.generateExamResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.koin.test.KoinTest
import org.koin.test.get

@OptIn(ExperimentalCoroutinesApi::class)
class OfflineExamRepoAIT : KoinTest {
    private val testModules = listOf(
        testAppModule,
    )

    @get:Rule
    val koinTestRule = KoinTestRule(testModules)

    private lateinit var offlineRepo: ExamRepository
    private lateinit var appSettings: AppSettings
    private lateinit var localExamDataSource: LocalExamDataSource
    private val externalUserId = "12345"
    private lateinit var userId: String

    @Before
    fun setup() {
        appSettings = get<AppSettings>()
        offlineRepo = get<ExamRepository>()
        localExamDataSource = get<LocalExamDataSource>()

        runBlocking {
            appSettings.saveCurrentUserId(externalUserId)
            localExamDataSource.upsertUser(User(externalId = externalUserId))
                .map { userId = it }
        }
    }

    @Test
    fun testGetQuestionsBySubject() = runTest {
        offlineRepo.getQuestions()
        advanceUntilIdle()

        ExamSubject.entries.forEach {
            val questions = offlineRepo.getQuestionsBySubject(it)
            QuestionsSubject.assertThat(questions)
                .isNotEmpty()
        }
    }

    @Test
    fun testGetExamQuestionsBySubject() = runTest {
        offlineRepo.getQuestions()
        advanceUntilIdle()

        ExamSubject.entries.forEach {
            val questions = offlineRepo.getExamQuestionsBySubject(it)
            QuestionsSubject.assertThat(questions)
                .isNotEmpty()
                .hasSize(it.questionsAmount)
        }
    }

    @Test
    fun testGetQuestionSubjectsWithStatisticsNoQuestionsAnswered() = runTest {
        offlineRepo.getQuestions()
        advanceUntilIdle()

        ExamCategory.entries
            .minus(ExamCategory.UNDEFINED)
            .forEach { category ->
                val questionsStats = offlineRepo.getQuestionSubjectsWithStatistics(category, userId)
                SubjectWithStatisticsListSubject.assertThat(questionsStats)
                    .ofCategory(category)
                    .isNotEmpty()
                questionsStats.forEach {
                    SubjectWithStatisticsSubject.assertThat(it)
                        .hasTotalQuestionsGreaterThan(0)
                        .hasCorrectAnswers(0)
                        .hasIncorrectAnswers(0)
                        .hasUnansweredQuestions(it.totalQuestions)
                        .hasCompletionPercentage(0)
                }
            }
    }

    @Test
    fun testGetUnansweredAndIncorrectQuestionsBySubject() = runTest {
        offlineRepo.getQuestions()
        advanceUntilIdle()

        ExamSubject.entries.forEach { subject ->
            val questions = offlineRepo.getUnansweredAndIncorrectQuestionsBySubject(subject, userId)
            QuestionsSubject.assertThat(questions)
                .isNotEmpty()
        }
    }

    @Test
    fun testUpsertAnswer() = runTest {
        val examResultId = "54321"
        offlineRepo.getQuestions()
        advanceUntilIdle()

        val category = ExamCategory.PER
        val subject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE
        val questionsBeforeAnswer = offlineRepo.getUnansweredAndIncorrectQuestionsBySubject(subject, userId)

        val question = questionsBeforeAnswer.random()
        val correctOption = question.options.first { it.isCorrect }.answerOption

        val answer = generateAnswer(userId = userId, questionId = question.id!!, examResultId = examResultId)
            .copy(selectedOption = correctOption, correctOption = correctOption)

        offlineRepo.upsertAnswer(answer)
        advanceUntilIdle()

        val statsAfterAnswer = offlineRepo.getQuestionSubjectsWithStatistics(category, userId)
        val statsBySubject = statsAfterAnswer.filter { it.subject == subject }

        SubjectWithStatisticsListSubject.assertThat(statsBySubject)
            .ofCategory(category)
            .isNotEmpty()

        statsBySubject.forEach {
            SubjectWithStatisticsSubject.assertThat(it)
                .hasSubject(subject)
                .hasTotalQuestionsGreaterThan(0)
                .hasCorrectAnswers(1)
                .hasIncorrectAnswers(0)
                .hasUnansweredQuestions(it.totalQuestions - 1)
                .hasCompletionPercentage((1 * 100) / it.totalQuestions)
        }

        val questionsAfterAnswer = offlineRepo.getUnansweredAndIncorrectQuestionsBySubject(subject, userId)
        QuestionsSubject.assertThat(questionsAfterAnswer)
            .isNotEmpty()
            .hasSize(questionsBeforeAnswer.size - 1)
    }

    @Test
    fun testUpsertAnswers() = runTest {
        val examResultId = "54321"
        offlineRepo.getQuestions()
        advanceUntilIdle()

        val category = ExamCategory.PER
        val subject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE
        val questionsBeforeAnswer = offlineRepo.getUnansweredAndIncorrectQuestionsBySubject(subject, userId)

        val question1 = questionsBeforeAnswer.random()
        val correctOption1 = question1.options.first { it.isCorrect }.answerOption
        val answer1 = generateAnswer(userId = userId, questionId = question1.id!!, examResultId = examResultId)
            .copy(selectedOption = correctOption1, correctOption = correctOption1)

        val question2 = questionsBeforeAnswer.minus(question1).random()
        val correctOption2 = question2.options.first { it.isCorrect }.answerOption
        val answer2 = generateAnswer(userId = userId, questionId = question2.id!!, examResultId = examResultId)
            .copy(selectedOption = correctOption2, correctOption = correctOption2)

        val answers = listOf(answer1, answer2)
        offlineRepo.upsertAnswers(answers)
        advanceUntilIdle()

        val statsAfterAnswer = offlineRepo.getQuestionSubjectsWithStatistics(category, userId)
        val statsBySubject = statsAfterAnswer.filter { it.subject == subject }

        SubjectWithStatisticsListSubject.assertThat(statsBySubject)
            .ofCategory(category)
            .isNotEmpty()

        statsBySubject.forEach {
            SubjectWithStatisticsSubject.assertThat(it)
                .hasTotalQuestionsGreaterThan(0)
                .hasCorrectAnswers(answers.size)
                .hasIncorrectAnswers(0)
                .hasUnansweredQuestions(it.totalQuestions - answers.size)
                .hasCompletionPercentage((answers.size * 100) / it.totalQuestions)
        }

        val questionsAfterAnswer = offlineRepo.getUnansweredAndIncorrectQuestionsBySubject(subject, userId)
        QuestionsSubject.assertThat(questionsAfterAnswer)
            .isNotEmpty()
            .hasSize(questionsBeforeAnswer.size - answers.size)
    }

    @Test
    fun testUpsertExamResult() = runTest {
        offlineRepo.getQuestions()
        advanceUntilIdle()

        val questions = offlineRepo.getExamQuestionsBySubject(ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE)
        val category = ExamCategory.PER
        val examType = ExamResultType.Simulation
        val examResult = generateExamResult(
            userId = userId,
            category = category,
            type = examType
        )

        val upsertExamResultId = offlineRepo.upsertExamResult(examResult)
        advanceUntilIdle()

        val expectedAnswers = generateAnswers(
            userId = userId,
            questionIds = questions.map { it.id!! },
            examResultId = upsertExamResultId
        )
        offlineRepo.upsertAnswers(expectedAnswers)
        advanceUntilIdle()

        val actualResult = offlineRepo.getExamResult(upsertExamResultId)
        ExamResultSubject.assertThat(actualResult)
            .hasId(examResult.id!!)
            .hasCreatedAt(examResult.createdAt!!)
            .hasCategory(examResult.category)
            .hasType(examResult.type)
            .hasUserId(examResult.userId)
            .hasAnswersSize(expectedAnswers.size)

        examResult.answers.forEach { actualAnswer ->
            val expectedAnswer = expectedAnswers.first { it.questionId == actualAnswer.questionId }
            AnswerDetailsSubject.assertThat(actualAnswer)
                .hasId(expectedAnswer.id!!)
                .hasAnsweredAt(expectedAnswer.answeredAt)
                .hasQuestionId(expectedAnswer.questionId)
                .hasQuestionNumber(expectedAnswer.questionNumber)
                .hasSelectedOption(expectedAnswer.selectedOption!!)
                .hasCorrectOption(expectedAnswer.correctOption!!)
                .isCorrect(expectedAnswer.selectedOption == expectedAnswer.correctOption)
                .hasExamResultId(expectedAnswer.examResultId!!)
        }
    }

    @Test
    fun testGetExamHistory() = runTest {
        offlineRepo.getQuestions()
        advanceUntilIdle()

        val questions = offlineRepo.getExamQuestionsBySubject(ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE)
        val category = ExamCategory.PER
        val examType = ExamResultType.Simulation
        val examResult = generateExamResult(
            userId = userId,
            category = category,
            type = examType
        )

        val upsertExamResultId = offlineRepo.upsertExamResult(examResult)
        advanceUntilIdle()

        val expectedAnswers = generateAnswers(
            userId = userId,
            questionIds = questions.map { it.id!! },
            examResultId = upsertExamResultId
        )
        val expectedCorrectAnswers = expectedAnswers.filter { it.correctOption == it.selectedOption }.size
        offlineRepo.upsertAnswers(expectedAnswers)

        val actualHistory = offlineRepo.getExamsHistory(category)
        advanceUntilIdle()

        ExamsHistoryListSubject.assertThat(actualHistory)
            .isNotEmpty()
            .hasSize(1)

        ExamHistorySubject.assertThat(actualHistory.first())
            .hasId()
            .hasDate()
            .hasCategory(category)
            .hasTotalQuestions(questions.size)
            .hasCorrectAnswers(expectedCorrectAnswers)
    }

    @Test
    fun testResetProgress() = runTest {
        offlineRepo.getQuestions()
        advanceUntilIdle()

        val questions = offlineRepo.getExamQuestionsBySubject(ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE)
        val category = ExamCategory.PER
        val examType = ExamResultType.Simulation
        val examResult = generateExamResult(
            userId = userId,
            category = category,
            type = examType
        )

        val upsertExamResultId = offlineRepo.upsertExamResult(examResult)
        advanceUntilIdle()

        val expectedAnswers = generateAnswers(
            userId = userId,
            questionIds = questions.map { it.id!! },
            examResultId = upsertExamResultId
        )
        offlineRepo.upsertAnswers(expectedAnswers)

        val historyBeforeReset = offlineRepo.getExamsHistory(category)
        offlineRepo.resetProgress()
        advanceUntilIdle()
        val historyAfterReset = offlineRepo.getExamsHistory(category)

        ExamsHistoryListSubject.assertThat(historyBeforeReset).isNotEmpty()
        ExamsHistoryListSubject.assertThat(historyAfterReset).isEmpty()
    }

    @Test
    fun testGetUserByExternalId() = runTest {
        val actualUser = offlineRepo.getUserByExternalId(externalUserId)
        UserSubject.assertThat(actualUser)
            .hasId()
            .hasExternalId(externalUserId)
    }
}