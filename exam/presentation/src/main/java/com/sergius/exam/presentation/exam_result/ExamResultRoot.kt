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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sergius.admob.presentation.AdManagerBannerContainer
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsLayout
import com.sergius.core.presentation.designsystem.isLandscape
import com.sergius.exam.domain.AnswerResultUi
import com.sergius.exam.domain.ExamResultUi
import com.sergius.exam.domain.QuestionOptionUiDto
import com.sergius.exam.domain.QuestionUiDto
import com.sergius.exam.domain.answeredQuestions
import com.sergius.exam.domain.isValid
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.components.AnsweredQuestions
import com.sergius.exam.presentation.components.AnsweredQuestionsLandscape
import com.sergius.exam.presentation.components.CategoryTitle
import com.sergius.exam.presentation.components.ClickableText
import com.sergius.exam.presentation.components.ExamsRailNavigationBar
import org.koin.androidx.compose.koinViewModel
import kotlin.random.Random

@Composable
fun ExamResultRoot(
    viewModel: ExamResultViewModel = koinViewModel(),
    navigationBar: @Composable () -> Unit,
    onBackClick: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val adId = stringResource(R.string.rewarded_test_ad_id)
    ExamResult(
        navigationBar = navigationBar,
        examResult = state.examResult,
        isLandscape = isLandscape(),
        showAds = !state.isPremiumUser,
        onAction = { action ->
            when (action) {
                ExamResultAction.OnBackClick -> {
                    viewModel.incrementAppEngagement()
                    viewModel.incrementAdOpportunity()
                    viewModel.loadAndShowAd(context = context, adId = adId)
                    onBackClick()
                }
            }
        }
    )
}

@Composable
private fun ExamResult(
    navigationBar: @Composable () -> Unit,
    examResult: ExamResultUi,
    isLandscape: Boolean,
    showAds: Boolean,
    onAction: (ExamResultAction) -> Unit
) {
    NauticalExamsLayout(
        isLandscape = isLandscape,
        navigationBar = navigationBar
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            if (isLandscape) {
                ScreenContentLandscape(
                    examResult = examResult,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .weight(1f)
                )
            } else {
                ScreenContentPortrait(
                    onAction = onAction,
                    examResult = examResult,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .weight(1f)
                )
            }

            if (showAds) {
                Spacer(modifier = Modifier.padding(vertical = 4.dp))
                AdManagerBannerContainer(adUnitId = stringResource(R.string.banner_test_ad_id))
            }
        }
    }
}

@Composable
private fun ScreenContentLandscape(
    examResult: ExamResultUi,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Top
        ) {
            if (examResult.isValid()) {
                Spacer(modifier = Modifier.padding(vertical = 4.dp))
                CategoryTitle(
                    text = examResult.category.name,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.padding(vertical = 8.dp))
                AnsweredQuestionsLandscape(
                    answeredQuestions = examResult.answeredQuestions(),
                    modifier = Modifier
                )
            }
        }
    }
}

@Composable
private fun ScreenContentPortrait(
    onAction: (ExamResultAction) -> Unit,
    examResult: ExamResultUi,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GoBackText(onAction)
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
                AnsweredQuestions(
                    answeredQuestions = examResult.answeredQuestions(),
                    modifier = Modifier
                )
            }
        }
    }
}

@Composable
private fun GoBackText(onAction: (ExamResultAction) -> Unit) {
    ClickableText(
        modifier = Modifier
            .padding(top = 20.dp, start = 20.dp),
        text = stringResource(R.string.go_back),
        onClick = { onAction(ExamResultAction.OnBackClick) }
    )
}

@Preview(
    showBackground = true,
    name = "Tablet Landscape",
    device = Devices.PIXEL_TABLET
)
@Composable
private fun ExamResultLandscapePreview() {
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
                    selected = false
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

    val questionUi2 = AnswerResultUi(
        id = "2",
        questionId = "2",
        questionNumber = 2,
        question = QuestionUiDto(
            id = "2",
            question = "question 2",
            answered = true,
            options = listOf(
                QuestionOptionUiDto(
                    id = "1",
                    answerOption = AnswerOption.A,
                    optionText = optionText,
                    isCorrect = true,
                    selected = false
                ),
                QuestionOptionUiDto(
                    id = "1",
                    answerOption = AnswerOption.B,
                    optionText = optionText,
                    isCorrect = false,
                    selected = true
                )
            ),
        ),
        selectedOption = AnswerOption.B,
        correctOption = AnswerOption.A,
        isCorrect = false,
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
        answers = listOf(questionUi, questionUi2)
    )

    val selectedItemIndex = remember { mutableIntStateOf(1) }
    val navigationBar: @Composable () -> Unit = {
        ExamsRailNavigationBar(
            selectedItemIndex = selectedItemIndex,
            onAction = { }
        )
    }

    NauticalExamsTheme {
        ExamResult(
            navigationBar = navigationBar,
            examResult = examResult,
            isLandscape = true,
            showAds = false,
            onAction = {}
        )
    }
}

@Preview(
    showBackground = true,
    name = "Phone Portrait",
    device = Devices.PIXEL_9_PRO
)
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
                    selected = false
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

    val questionUi2 = AnswerResultUi(
        id = "2",
        questionId = "2",
        questionNumber = 2,
        question = QuestionUiDto(
            id = "2",
            question = "question 2",
            answered = true,
            options = listOf(
                QuestionOptionUiDto(
                    id = "1",
                    answerOption = AnswerOption.A,
                    optionText = optionText,
                    isCorrect = true,
                    selected = false
                ),
                QuestionOptionUiDto(
                    id = "1",
                    answerOption = AnswerOption.B,
                    optionText = optionText,
                    isCorrect = false,
                    selected = true
                )
            ),
        ),
        selectedOption = AnswerOption.B,
        correctOption = AnswerOption.A,
        isCorrect = false,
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
        answers = listOf(questionUi, questionUi2)
    )

    NauticalExamsTheme {
        ExamResult(
            navigationBar = {},
            examResult = examResult,
            isLandscape = false,
            showAds = false,
            onAction = {}
        )
    }
}
