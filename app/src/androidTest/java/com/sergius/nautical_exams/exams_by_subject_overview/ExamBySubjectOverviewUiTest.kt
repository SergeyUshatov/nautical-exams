package com.sergius.nautical_exams.exams_by_subject_overview

import com.google.common.truth.Truth
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.nautical_exams.UiTestBase
import com.sergius.nautical_exams.ext.waiUntilQuestionsSynced
import com.sergius.nautical_exams.generators.generateAnswers
import com.sergius.nautical_exams.generators.generateExamResult
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test

class ExamBySubjectOverviewUiTest : UiTestBase() {
    private lateinit var category: ExamCategory
    private lateinit var userId: String
    private val testSubject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE
    private val testSubjects = listOf(ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE, ExamSubject.PNB_PER_MOORING_AND_ANCHORING_ELEMENTS)

    @Before
    fun setUp() {
        runBlocking {
            category = appSettings.getSelectedCategory()
            userId = appSettings.getCurrentUserId()

            settingsScreenRobot = examBySubjectScreenRobot
                .clickOnSettings()

            waiUntilQuestionsSynced(
                dataSource = localDataSource,
                subject = testSubject
            )

            examRepo.resetProgress()
        }
    }

    @Test
    fun testSubjectStatsHasNoAnswersData() = runBlocking<Unit> {
        //arrange
        settingsScreenRobot
            .clickOnExamBySubject()
            .assertAllQuestionsModeButtonIsDisplayed()
            .assertWorkOnMistakesModeDisplayed()
            .assertSelectedCategoryDisplayed(category)
            .assertSelectSubjectIsDisplayed()

        val statistics = examRepo.getQuestionSubjectsWithStatistics(category = category, userId = userId)

        testSubjects.forEach { testSubject ->
            val stat = statistics.find { it.subject == testSubject }
            Truth.assertThat(stat).isNotNull()

            examBySubjectScreenRobot
                .assertSubjectStatsDisplayed(stat!!)
                .assertHasStatTitle(stat)
                .assertHasStatIcon(stat)
                .assertCompletionPercentage(stat)
                .assertUnansweredProgress(stat)
                .assertHasNoCorrectProgress(stat)
                .assertHasNoIncorrectProgress(stat)
        }
    }

    @Test
    fun testSubjectStatsDataCorrectAndIncorrectAnswersData() = runBlocking<Unit> {
        //arrange
        val examResult = generateExamResult(
            userId = userId,
            category = category,
            type = ExamResultType.BySubject
        )
        examRepo.upsertExamResult(examResult)

        val questions = examRepo.getExamQuestionsBySubject(ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE)
        val expectedAnswers = generateAnswers(
            userId = userId,
            questions = questions,
            examResultId = examResult.id!!,
            amountOfCorrectAnswers = 1
        )

        examRepo.upsertAnswers(expectedAnswers)
        val statistics = examRepo.getQuestionSubjectsWithStatistics(category = category, userId = userId)

        // assert
        settingsScreenRobot
            .clickOnExamBySubject()
            .assertAllQuestionsModeButtonIsDisplayed()
            .assertWorkOnMistakesModeDisplayed()
            .assertSelectedCategoryDisplayed(category)
            .assertSelectSubjectIsDisplayed()

        val actualSubjectStat = statistics.find { it.subject == testSubject }
        Truth.assertThat(actualSubjectStat).isNotNull()

        examBySubjectScreenRobot
            .assertSubjectStatsDisplayed(actualSubjectStat!!)
            .assertHasStatTitle(actualSubjectStat)
            .assertHasStatIcon(actualSubjectStat)
            .assertCompletionPercentage(actualSubjectStat)
            .assertCorrectProgress(actualSubjectStat)
            .assertIncorrectProgress(actualSubjectStat)
            .assertHasNoUnansweredProgress(actualSubjectStat)
    }

    @Test
    fun testSubjectStatsHasAllIncorrectAnswersData() = runBlocking<Unit> {
        //arrange
        val examResult = generateExamResult(
            userId = userId,
            category = category,
            type = ExamResultType.BySubject
        )
        examRepo.upsertExamResult(examResult)

        val questions = examRepo.getExamQuestionsBySubject(ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE)
        val expectedAnswers = generateAnswers(
            userId = userId,
            questions = questions,
            examResultId = examResult.id!!,
            amountOfCorrectAnswers = 0
        )

        examRepo.upsertAnswers(expectedAnswers)
        val statistics = examRepo.getQuestionSubjectsWithStatistics(category = category, userId = userId)

        // assert
        settingsScreenRobot
            .clickOnExamBySubject()
            .assertAllQuestionsModeButtonIsDisplayed()
            .assertWorkOnMistakesModeDisplayed()
            .assertSelectedCategoryDisplayed(category)
            .assertSelectSubjectIsDisplayed()

        val actualSubjectStat = statistics.find { it.subject == testSubject }
        Truth.assertThat(actualSubjectStat).isNotNull()

        examBySubjectScreenRobot
            .assertSubjectStatsDisplayed(actualSubjectStat!!)
            .assertHasStatTitle(actualSubjectStat)
            .assertHasStatIcon(actualSubjectStat)
            .assertCompletionPercentage(actualSubjectStat)
            .assertIncorrectProgress(actualSubjectStat)
            .assertHasNoCorrectProgress(actualSubjectStat)
            .assertHasNoUnansweredProgress(actualSubjectStat)
    }

    @Test
    fun testSubjectStatsHasAllCorrectAnswersData() = runBlocking<Unit> {
        //arrange
        val examResult = generateExamResult(
            userId = userId,
            category = category,
            type = ExamResultType.BySubject
        )
        examRepo.upsertExamResult(examResult)

        val questions = examRepo.getExamQuestionsBySubject(ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE)
        val expectedAnswers = generateAnswers(
            userId = userId,
            questions = questions,
            examResultId = examResult.id!!,
            amountOfCorrectAnswers = questions.size
        )

        examRepo.upsertAnswers(expectedAnswers)
        val statistics = examRepo.getQuestionSubjectsWithStatistics(category = category, userId = userId)

        // assert
        settingsScreenRobot
            .clickOnExamBySubject()
            .assertAllQuestionsModeButtonIsDisplayed()
            .assertWorkOnMistakesModeDisplayed()
            .assertSelectedCategoryDisplayed(category)
            .assertSelectSubjectIsDisplayed()

        val actualSubjectStat = statistics.find { it.subject == testSubject }
        Truth.assertThat(actualSubjectStat).isNotNull()

        examBySubjectScreenRobot
            .assertSubjectStatsDisplayed(actualSubjectStat!!)
            .assertHasStatTitle(actualSubjectStat)
            .assertHasStatIcon(actualSubjectStat)
            .assertCompletionPercentage(actualSubjectStat)
            .assertCorrectProgress(actualSubjectStat)
            .assertHasNoIncorrectProgress(actualSubjectStat)
            .assertHasNoUnansweredProgress(actualSubjectStat)
    }

    @Test
    fun testSubjectStatsHasCorrectIncorrectUnansweredData() = runBlocking<Unit> {
        //arrange
        val examResult = generateExamResult(
            userId = userId,
            category = category,
            type = ExamResultType.BySubject
        )
        examRepo.upsertExamResult(examResult)

        val questions = examRepo.getExamQuestionsBySubject(ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE)
        val expectedAnswers = generateAnswers(
            userId = userId,
            questions = questions.drop(1),
            examResultId = examResult.id!!,
            amountOfCorrectAnswers = 1
        )

        examRepo.upsertAnswers(expectedAnswers)
        val statistics = examRepo.getQuestionSubjectsWithStatistics(category = category, userId = userId)

        // assert
        settingsScreenRobot
            .clickOnExamBySubject()
            .assertAllQuestionsModeButtonIsDisplayed()
            .assertWorkOnMistakesModeDisplayed()
            .assertSelectedCategoryDisplayed(category)
            .assertSelectSubjectIsDisplayed()

        val actualSubjectStat = statistics.find { it.subject == testSubject }
        Truth.assertThat(actualSubjectStat).isNotNull()

        examBySubjectScreenRobot
            .assertSubjectStatsDisplayed(actualSubjectStat!!)
            .assertHasStatTitle(actualSubjectStat)
            .assertHasStatIcon(actualSubjectStat)
            .assertCompletionPercentage(actualSubjectStat)
            .assertCorrectProgress(actualSubjectStat)
            .assertIncorrectProgress(actualSubjectStat)
            .assertUnansweredProgress(actualSubjectStat)
    }

    @Test
    fun testExamBySubjectCanBeStarted() = runBlocking<Unit> {
        settingsScreenRobot
            .clickOnExamBySubject()
            .clickOnSubject(subject = testSubject)
            .assertStopExamIsDisplayed()
            .assertStopExamPosition()
            .assertStopExamSize()
            .assertSubjectIsDisplayed(subject = testSubject)
            .assertQuestionNumbersContainerIsDisplayed()
            .assertQuestionTextIsDisplayed()
            .assertQuestionOptionsAreDisplayed(optionsAmount)
    }
}