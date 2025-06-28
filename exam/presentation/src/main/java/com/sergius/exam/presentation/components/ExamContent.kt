package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.android.gms.ads.AdView
import com.sergius.core.presentation.designsystem.components.ExamTitle
import com.sergius.core.presentation.designsystem.components.NextQuestionButton
import com.sergius.core.presentation.designsystem.components.QuestionTextBox
import com.sergius.core.presentation.designsystem.components.StopExamButton
import com.sergius.exam.domain.QuestionNumberUiDto
import com.sergius.exam.domain.QuestionUiDto
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.actions.ExamAction
import com.sergius.exam.presentation.getAnsweredTextColor
import com.sergius.exam.presentation.getBackgroundColor
import kotlinx.coroutines.launch
import timber.log.Timber

private fun getScrollStep(questionsNumbers: List<QuestionNumberUiDto>, maxScrollValue: Int): Int {
    return if (questionsNumbers.isNotEmpty()) {
        maxScrollValue / questionsNumbers.size
    } else 0
}

@Composable
fun ExamContent(
    subject: String,
    questionsNumbers: List<QuestionNumberUiDto>,
    question: QuestionUiDto,
    modifier: Modifier = Modifier,
    banner: AdView? = null,
    isLastQuestion: Boolean = false,
    onAction: (ExamAction) -> Unit
) {
    var mutableQuestionNumber by remember { mutableIntStateOf(question.questionNumber) }
    var isCorrectOptionSelected by remember { mutableStateOf(false) }
    var answered = remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        StopExamButton(
            onClick = { onAction(ExamAction.OnCompleteExamClick) }
        )

        ExamTitle(title = subject)
        Spacer(modifier = Modifier.padding(vertical = 4.dp))

        val scope = rememberCoroutineScope()
        val questionNumbersScrollState = rememberScrollState()
        val scrollStep = getScrollStep(questionsNumbers, questionNumbersScrollState.maxValue)
        var mutableScrollAmount by remember { mutableIntStateOf(scrollStep) }
        QuestionNumbersRow(
            questionsNumbers = questionsNumbers,
            question = question,
            scrollState = questionNumbersScrollState,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.padding(vertical = 16.dp))

        val questionScrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .verticalScroll(questionScrollState)
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .weight(0.95f)
        ) {
            if (question.questionNumber > 0) {
                Spacer(modifier = Modifier.padding(vertical = 8.dp))
                QuestionTextBox(
                    text = question.question!!,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.padding(vertical = 8.dp))
                QuestionOptions(
                    options = question.options,
                    onQuestionChanged = {
                        val isQuestionChanged = mutableQuestionNumber != question.questionNumber
                        Timber.e("Question Changed mutableQuestionNumber = $mutableQuestionNumber, questionNumber = ${question.questionNumber}")
                        if (isQuestionChanged) {
                            Timber.i("Question Changed")
                            answered.value = false
                        }
                        isQuestionChanged
                    },
                    backgroundColor = { option, showCorrectOption -> option.getBackgroundColor(showCorrectOption.value) },
                    textColor = { option -> option.getAnsweredTextColor(answered) },
                    onOptionClick = { option ->
                        mutableQuestionNumber = question.questionNumber
                        questionsNumbers
                            .find { it.questionNumber == question.questionNumber }
                            ?.let { qn ->
                                qn.answered = true
                                qn.isCorrect = option.isCorrect
                            }

                        question.answered = true
                        isCorrectOptionSelected = option.isCorrect
                        onAction(ExamAction.OnQuestionOptionClick)

                        scope.launch {
                            mutableScrollAmount += scrollStep
                            questionNumbersScrollState.animateScrollTo(
                                mutableScrollAmount
                            )
                        }
                        answered.value = question.answered
                    }
                )
            }
        }

        val buttonText = getButtonText(isLastQuestion)
        val correctlyAnswered = answered.value && !isCorrectOptionSelected
        val lastQuestionAnswered = answered.value && isLastQuestion
        val clickAction = {
            if (isLastQuestion) {
                onAction(ExamAction.OnCompleteExamClick)
                Timber.i("Finishing Exam")
            } else {
                onAction(ExamAction.OnNextQuestionClick)
            }
        }

        ExamActionButton(
            correctlyAnswered = correctlyAnswered,
            lastQuestionAnswered = lastQuestionAnswered,
            text = buttonText,
            onClick = clickAction,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .weight(0.05f)
        )
    }
}

@Composable
private fun getButtonText(isLastQuestion: Boolean): String =
    if (isLastQuestion) stringResource(R.string.finish_exam) else stringResource(R.string.next_question)

@Composable
fun ExamActionButton(
    text: String,
    correctlyAnswered: Boolean,
    lastQuestionAnswered: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    if (correctlyAnswered || lastQuestionAnswered) {
        NextQuestionButton(
            modifier = modifier,
            text = text,
            onClick = onClick
        )
    }
    Spacer(modifier = Modifier.padding(vertical = 24.dp))
}