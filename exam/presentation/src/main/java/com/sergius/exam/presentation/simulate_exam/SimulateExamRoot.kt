package com.sergius.exam.presentation.simulate_exam

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergius.admob.presentation.AdManagerBannerContainer
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.QuestionOption
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.domain.QuestionNumberUiDto
import com.sergius.exam.domain.QuestionUiDto
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.actions.ExamAction
import com.sergius.exam.presentation.components.ExamContent
import com.sergius.exam.presentation.components.LoadingScreen
import com.sergius.exam.presentation.mappers.toQuestionOptionUiDto
import org.koin.androidx.compose.koinViewModel

@Composable
fun SimulateExamRoot(
    viewModel: SimulateExamViewModel = koinViewModel(),
    onCompleteExamClick: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    if (state.isLoading) {
        LoadingScreen()
    } else {
        val context = LocalContext.current
        val adId = stringResource(R.string.rewarded_test_ad_id)
        SimulateExam(
            subject = state.selectedCategory.name,
            questionsNumbers = state.questionsNumbers,
            question = state.currentQuestion,
            isLastQuestion = state.isLastQuestion(),
            showAds = !state.isPremiumUser,
            onAction = { action ->
                when (action) {
                    ExamAction.OnQuestionOptionClick -> {
                        viewModel.incrementAppEngagement()
                        viewModel.incrementAdOpportunity()
                        viewModel.loadAndShowAd(context = context, adId = adId)
                        viewModel.saveAnswer(onError = {
                            Toast.makeText(context, "Failed to save answer", Toast.LENGTH_SHORT).show()
                        })
                        if (viewModel.isSelectedOptionCorrect()) {
                            viewModel.wait {
                                viewModel.proceedToTheNextQuestion()
                            }
                        }
                    }

                    ExamAction.OnNextQuestionClick -> {
                        viewModel.incrementAppEngagement()
                        viewModel.incrementAdOpportunity()
                        viewModel.loadAndShowAd(context = context, adId = adId)
                        viewModel.proceedToTheNextQuestion()
                    }

                    ExamAction.OnCompleteExamClick -> {
                        viewModel.incrementAppEngagement()
                        viewModel.incrementAdOpportunity()
                        viewModel.loadAndShowAd(context = context, adId = adId)
                        onCompleteExamClick()
                    }
                }
            }
        )
    }
}

@Composable
private fun SimulateExam(
    subject: String,
    questionsNumbers: List<QuestionNumberUiDto>,
    question: QuestionUiDto,
    showAds: Boolean,
    isLastQuestion: Boolean = false,
    onAction: (ExamAction) -> Unit,
) {
    NauticalExamsScaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            ExamContent(
                subject = subject,
                questionsNumbers = questionsNumbers,
                question = question,
                isLastQuestion = isLastQuestion,
                onAction = onAction,
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            )

            if (showAds) {
                Spacer(modifier = Modifier.padding(vertical = 4.dp))
                AdManagerBannerContainer(adUnitId = stringResource(R.string.banner_test_ad_id))
            }
        }
    }
}

@Preview
@Composable
private fun SimulateExamPreview() {
    val questionNumbers = (1..10).map {
        when (it) {
            1 -> QuestionNumberUiDto(answered = true, isCorrect = true, questionNumber = it)
            2 -> QuestionNumberUiDto(answered = true, isCorrect = false, questionNumber = it)
            else -> QuestionNumberUiDto(questionNumber = it)
        }
    }

    val option =
        QuestionOption(
            id = "test",
            answerOption = AnswerOption.A,
            optionText = "option 1",
            isCorrect = true
        )
            .toQuestionOptionUiDto()

    val question = QuestionUiDto(
        id = "1",
        userId = "",
        questionNumber = 3,
        question = "Question 1 Question 1 Question 1 Question 1 Question 1 Question 1 ",
        options = listOf(
            option.copy(selected = true),
            option.copy(optionText = "option 2", selected = true, isCorrect = false),
            option.copy(optionText = "option 3"),
            option.copy(optionText = "option 4 option 4 option 4 option 4 option 4 option 4 option 4 option 4 "),
        ),
        answered = false,
    )

    NauticalExamsTheme {
        SimulateExam(
            subject = "My subject",
            questionsNumbers = questionNumbers,
            question = question,
            isLastQuestion = false,
            showAds = false,
            onAction = {}
        )
    }
}