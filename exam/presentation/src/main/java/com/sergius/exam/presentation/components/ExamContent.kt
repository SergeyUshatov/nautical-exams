package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sergius.core.presentation.designsystem.components.ExamTitle
import com.sergius.core.presentation.designsystem.components.NextQuestionButton
import com.sergius.core.presentation.designsystem.components.QuestionTextBox
import com.sergius.core.presentation.designsystem.components.StopExamButton
import com.sergius.exam.domain.QuestionNumberUiDto
import com.sergius.exam.domain.QuestionUiDto
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.actions.ExamAction
import com.sergius.exam.presentation.components.ext.getAnsweredTextColor
import com.sergius.exam.presentation.components.ext.getBackgroundColor
import kotlinx.coroutines.launch
import timber.log.Timber

@Composable
fun ExamContentPortrait(
    subject: String,
    questionsNumbers: List<QuestionNumberUiDto>,
    question: QuestionUiDto,
    modifier: Modifier = Modifier,
    isLastQuestion: Boolean = false,
    onAction: (ExamAction) -> Unit
) {
    var mutableQuestionNumber by remember { mutableIntStateOf(question.questionNumber) }
    var isCorrectOptionSelected by remember { mutableStateOf(false) }
    var answered by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        StopExamButton(
            onClick = { onAction(ExamAction.OnCompleteExamClick) }
        )

        ExamTitle(title = subject)
        Spacer(modifier = Modifier.padding(vertical = 4.dp))

        val scope = rememberCoroutineScope()
        val lazyListState = rememberLazyListState()
        QuestionNumbersRow(
            questionsNumbers = questionsNumbers,
            question = question,
            state = lazyListState,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.padding(vertical = 16.dp))

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .weight(1f)
        ) {
            if (question.questionNumber > 0) {
                Spacer(modifier = Modifier.padding(vertical = 8.dp))
                QuestionTextBox(
                    text = question.question!!, modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.padding(vertical = 8.dp))
                QuestionOptions(
                    options = question.options,
                    onQuestionChanged = {
                        val isQuestionChanged = mutableQuestionNumber != question.questionNumber
                        Timber.i("Question Changed mutableQuestionNumber = $mutableQuestionNumber, questionNumber = ${question.questionNumber}")
                        if (isQuestionChanged) {
                            answered = false
                        }
                        isQuestionChanged
                    },
                    backgroundColor = { option, showCorrectOption ->
                        option.getBackgroundColor(showCorrectOption.value)
                    },
                    textColor = { option -> option.getAnsweredTextColor(answered) },
                    onOptionClick = { option ->
                        mutableQuestionNumber = question.questionNumber
                        questionsNumbers
                            .find { it.questionNumber == question.questionNumber }
                            ?.let {
                                it.answered = true
                                it.isCorrect = option.isCorrect
                            }

                        question.answered = true
                        isCorrectOptionSelected = option.isCorrect
                        onAction(ExamAction.OnQuestionOptionClick)

                        scope.launch {
                            if (question.questionNumber < questionsNumbers.size) {
                                scrollToActiveItem(lazyListState, question.questionNumber)
                            }
                        }
                        answered = question.answered
                    }
                )
            }
        }

        val buttonText = getButtonText(isLastQuestion)
        val correctlyAnswered = answered && !isCorrectOptionSelected
        val lastQuestionAnswered = answered && isLastQuestion

        Spacer(modifier = Modifier.padding(vertical = 4.dp))
        ExamActionButton(
            correctlyAnswered = correctlyAnswered,
            lastQuestionAnswered = lastQuestionAnswered,
            text = buttonText,
            onClick = {
                if (isLastQuestion) {
                    onAction(ExamAction.OnCompleteExamClick)
                    Timber.i("Finishing Exam")
                } else {
                    onAction(ExamAction.OnNextQuestionClick)
                }
            },
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

@Composable
fun ExamContentLandscape(
    subject: String,
    questionsNumbers: List<QuestionNumberUiDto>,
    question: QuestionUiDto,
    modifier: Modifier = Modifier,
    isLastQuestion: Boolean = false,
    onAction: (ExamAction) -> Unit
) {
    var mutableQuestionNumber by remember { mutableIntStateOf(question.questionNumber) }
    var isCorrectOptionSelected by remember { mutableStateOf(false) }
    var answered by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .weight(1f),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Top
        ) {
            StopExamButton(
                onClick = { onAction(ExamAction.OnCompleteExamClick) })
            Spacer(modifier = Modifier.padding(vertical = 32.dp))
            QuestionTextBox(
                text = question.question!!, modifier = Modifier.fillMaxWidth()
            )
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .weight(3f),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Top
        ) {
            ExamTitle(title = subject)
            Spacer(modifier = Modifier.padding(vertical = 4.dp))

            val scope = rememberCoroutineScope()
            val lazyListState = rememberLazyListState()
            QuestionNumbersRow(
                questionsNumbers = questionsNumbers,
                question = question,
                state = lazyListState,
                modifier = Modifier
                    .fillMaxWidth()
            )
            Spacer(modifier = Modifier.padding(vertical = 16.dp))
            if (question.questionNumber > 0) {
                Spacer(modifier = Modifier.padding(vertical = 8.dp))
                QuestionOptions(
                    options = question.options,
                    onQuestionChanged = {
                        val isQuestionChanged = mutableQuestionNumber != question.questionNumber
                        Timber.i("Question Changed mutableQuestionNumber = $mutableQuestionNumber, questionNumber = ${question.questionNumber}")
                        if (isQuestionChanged) {
                            answered = false
                        }
                        isQuestionChanged
                    },
                    backgroundColor = { option, showCorrectOption -> option.getBackgroundColor(showCorrectOption.value) },
                    textColor = { option -> option.getAnsweredTextColor(answered) },
                    onOptionClick = { option ->
                        mutableQuestionNumber = question.questionNumber
                        questionsNumbers
                            .find { it.questionNumber == question.questionNumber }
                            ?.let {
                                it.answered = true
                                it.isCorrect = option.isCorrect
                            }

                        question.answered = true
                        isCorrectOptionSelected = option.isCorrect
                        onAction(ExamAction.OnQuestionOptionClick)

                        scope.launch {
                            if (question.questionNumber < questionsNumbers.size) {
                                scrollToActiveItem(lazyListState, question.questionNumber)
                            }
                        }
                        answered = question.answered
                    })
            }

            val buttonText = getButtonText(isLastQuestion)
            val correctlyAnswered = answered && !isCorrectOptionSelected
            val lastQuestionAnswered = answered && isLastQuestion

            Spacer(modifier = Modifier.padding(vertical = 4.dp))
            ExamActionButton(
                correctlyAnswered = correctlyAnswered,
                lastQuestionAnswered = lastQuestionAnswered,
                text = buttonText,
                onClick = {
                    if (isLastQuestion) {
                        onAction(ExamAction.OnCompleteExamClick)
                        Timber.i("Finishing Exam")
                    } else {
                        onAction(ExamAction.OnNextQuestionClick)
                    }
                },
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}

private suspend fun scrollToActiveItem(state: LazyListState, activeIndex: Int) {
    var activeItemInfo = state.layoutInfo.visibleItemsInfo.find { it.index == activeIndex }
    if (activeItemInfo == null) {
        state.animateScrollToItem(activeIndex, 0)
        activeItemInfo = state.layoutInfo.visibleItemsInfo.find { it.index == activeIndex }
    }

    if (activeItemInfo == null) return

    val viewportWidth = state.layoutInfo.viewportSize.width
    val itemWidth = activeItemInfo.size
    val centeredOffset = (viewportWidth / 2) - (itemWidth / 2)
    state.animateScrollToItem(activeIndex, -centeredOffset)
}

@Composable
private fun getButtonText(isLastQuestion: Boolean): String =
    if (isLastQuestion) stringResource(R.string.finish_exam) else stringResource(R.string.next_question)

@Composable
private fun ExamActionButton(
    text: String, correctlyAnswered: Boolean, lastQuestionAnswered: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit = {}
) {
    if (correctlyAnswered || lastQuestionAnswered) {
        NextQuestionButton(
            modifier = modifier, text = text, onClick = onClick
        )
    }
}