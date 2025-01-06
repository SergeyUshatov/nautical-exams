package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sergius.core.presentation.designsystem.components.ExamTitle
import com.sergius.core.presentation.designsystem.components.NextQuestionButton
import com.sergius.core.presentation.designsystem.components.QuestionOptionCard
import com.sergius.core.presentation.designsystem.components.QuestionTextBox
import com.sergius.core.presentation.designsystem.components.StopExamButton
import com.sergius.exam.domain.QuestionNumberUiDto
import com.sergius.exam.domain.QuestionUiDto
import com.sergius.exam.presentation.exam.ExamAction
import com.sergius.exam.presentation.getBackgroundColor
import kotlinx.coroutines.launch

@Composable
fun ExamContent(
    subject: String,
    questionsNumbers: List<QuestionNumberUiDto>,
    question: QuestionUiDto,
    isLastQuestion: Boolean = false,
    onAction: (ExamAction) -> Unit
) {
    var mutableQuestionNumber by remember { mutableIntStateOf(question.questionNumber) }
    var isCorrectOptionSelected by remember { mutableStateOf(false) }
    var answered by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Spacer(modifier = Modifier.padding(vertical = 16.dp))
        StopExamButton(
            onClick = { onAction(ExamAction.OnCompleteExamClick) }
        )

        ExamTitle(title = subject)
        Spacer(modifier = Modifier.padding(vertical = 4.dp))

        val scope = rememberCoroutineScope()
        val questionNumbersScrollState = rememberScrollState()
        val maxValue = questionNumbersScrollState.maxValue
        val scrollStep = if (questionsNumbers.isNotEmpty()) {
            maxValue / questionsNumbers.size
        } else 0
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

                // question options
                Spacer(modifier = Modifier.padding(vertical = 8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    var showCorrectOption by remember { mutableStateOf(false) }
                    if (mutableQuestionNumber != question.questionNumber) {
                        answered = false
                        showCorrectOption = false
                    }

                    question.options.forEach { option ->
                        var selected by remember { mutableStateOf(false) }
                        if (mutableQuestionNumber != question.questionNumber) {
                            selected = false
                        }

                        QuestionOptionCard(
                            text = option.optionText,
                            textColor = if ((option.isCorrect && answered) || option.selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.secondary
                            },
                            onClick = {
                                mutableQuestionNumber = question.questionNumber
                                if (!answered) {
                                    questionsNumbers
                                        .find { it.questionNumber == question.questionNumber }
                                        ?.let { qn ->
                                            qn.answered = true
                                            qn.isCorrect = option.isCorrect
                                        }

                                    question.answered = true
                                    selected = !selected
                                    option.selected = selected
                                    if (!option.isCorrect) {
                                        showCorrectOption = true
                                        isCorrectOptionSelected = false
                                    } else {
                                        isCorrectOptionSelected = true
                                    }
                                    onAction(ExamAction.OnQuestionOptionClick)

                                    scope.launch {
                                        mutableScrollAmount += scrollStep
                                        questionNumbersScrollState.animateScrollTo(
                                            mutableScrollAmount
                                        )
                                    }
                                }
                                answered = question.answered
                            },
                            modifier = Modifier
                                .padding(vertical = 8.dp),
                            cardColors = CardDefaults.cardColors(
                                containerColor = option.getBackgroundColor(showCorrectOption),
                            )
                        )
                    }
                }
            }
        }

        if (answered && !isCorrectOptionSelected || (answered && isLastQuestion)) {
            NextQuestionButton(
                modifier = Modifier
                    .weight(0.05f),
                text = if (isLastQuestion) "Finish Exam" else "Next Question",
                onClick = {
                    if (isLastQuestion) {
                        onAction(ExamAction.OnCompleteExamClick)
                    } else {
                        onAction(ExamAction.OnNextQuestionClick)
                    }
                }
            )
        }
        Spacer(modifier = Modifier.padding(vertical = 24.dp))
    }
}