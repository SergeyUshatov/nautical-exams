package com.sergius.exam.presentation.exam_result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sergius.admob.presentation.BannerAd
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.domain.AnswerResultUi
import com.sergius.exam.domain.ExamResultUi
import com.sergius.exam.domain.QuestionOptionUiDto
import com.sergius.exam.domain.QuestionUiDto
import com.sergius.exam.domain.answeredQuestions
import com.sergius.exam.domain.isValid
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.components.ClickableText
import com.sergius.exam.presentation.components.CategoryTitle
import com.sergius.exam.presentation.components.ExamAnswers
import com.sergius.exam.presentation.components.ResultBox
import com.sergius.exam.presentation.components.ShowHideAnswers
import com.sergius.exam.presentation.document.DocumentScreenAction
import org.koin.androidx.compose.koinViewModel
import kotlin.random.Random

@Composable
fun ExamResultRoot(
    viewModel: ExamResultViewModel = koinViewModel(),
    resultId: String,
    onBackClick: () -> Unit
) {
    viewModel.updateExamResult(resultId)
    val examResult = viewModel.examResult.collectAsState()
    val context = LocalContext.current
    val interstitialAdId = stringResource(R.string.interstitial_test_ad_id)
    ExamResult(
        examResult = examResult.value,
        onAction = { action ->
            when (action) {
                ExamResultAction.OnBackClick -> {
                    viewModel.incrementAppEngagement()
                    viewModel.incrementAdOpportunity()
                    viewModel.loadAndShowInterstitialAd(context = context, interstitialAdId = interstitialAdId)
                    onBackClick()
                }
            }
        }
    )
}

@Composable
fun ExamResult(
    examResult: ExamResultUi,
    onAction: (ExamResultAction) -> Unit
) {
    NauticalExamsScaffold { innerPadding ->
        var shouldShowDetails by remember { mutableStateOf(true) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .weight(1f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClickableText(
                        modifier = Modifier
                            .padding(top = 20.dp, start = 20.dp),
                        text = stringResource(R.string.go_back),
                        onClick = { onAction(ExamResultAction.OnBackClick) }
                    )
                }

                if (examResult.isValid()) {
                    Spacer(modifier = Modifier.padding(vertical = 4.dp))
                    CategoryTitle(
                        text = examResult.category.name,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.padding(vertical = 8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        ResultBox(examResult = examResult)

                        Spacer(modifier = Modifier.padding(vertical = 1.dp))
                        ShowHideAnswers(
                            shouldShowDetails = shouldShowDetails,
                            modifier = Modifier
                                .fillMaxWidth(),
                            onClick = {
                                shouldShowDetails = !shouldShowDetails
                            },
                        )

                        if (shouldShowDetails) {
                            ExamAnswers(
                                answeredQuestions = examResult.answeredQuestions(),
                                modifier = Modifier
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.padding(vertical = 4.dp))
            BannerAd(adUnitId = stringResource(R.string.banner_test_ad_id))
        }

    }
}

@Preview
@Composable
private fun ExamResultPreview() {
    val optionText = "option 1"
    val questionUi = AnswerResultUi(
        id = "1",
        questionId = "1",
        questionNumber = 1,
        question = QuestionUiDto(
            id = "1",
            question = "question 1",
            answered = true,
            options = listOf(
                QuestionOptionUiDto(
                    id = "1",
                    answerOption = AnswerOption.A,
                    optionText = optionText,
                    isCorrect = true,
                    selected = true
                ),
                QuestionOptionUiDto(
                    id = "1",
                    answerOption = AnswerOption.B,
                    optionText = optionText,
                    isCorrect = false,
                    selected = true
                ),
                QuestionOptionUiDto(
                    id = "1",
                    answerOption = AnswerOption.C,
                    optionText = optionText,
                    isCorrect = false,
                    selected = false
                ),
                QuestionOptionUiDto(
                    id = "1",
                    answerOption = AnswerOption.D,
                    optionText = optionText,
                    isCorrect = false,
                    selected = false
                )
            ),
        ),
        selectedOption = AnswerOption.A,
        correctOption = AnswerOption.A,
        isCorrect = true,
        examResultId = "1",
    )

    val examResult = ExamResultUi(
        id = "1",
        createdAt = "12-12-2023 12:12:12",
        category = ExamCategory.PER,
        type = ExamResultType.Simulation,
        correctAnswers = 20,
        incorrectAnswers = 25,
        totalQuestions = 45,
        correctBySubject = ExamSubject.entries.take(5).associate { it to Random.nextInt(0, it.questionsAmount) },
        status = ExamStatus.Passed,
        answers = listOf(questionUi)
    )

    NauticalExamsTheme {
        ExamResult(
            examResult = examResult,
            onAction = {}
        )
    }
}
