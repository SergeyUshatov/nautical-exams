package com.sergius.exam.presentation.exam_by_subject

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.QuestionOption
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.ExamTitle
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.core.presentation.designsystem.components.NextQuestionButton
import com.sergius.core.presentation.designsystem.components.QuestionNumberBox
import com.sergius.core.presentation.designsystem.components.QuestionOptionCard
import com.sergius.core.presentation.designsystem.components.QuestionTextBox
import com.sergius.core.presentation.designsystem.components.StopExamButton
import com.sergius.core.presentation.ui.QuestionNumberUiDto
import com.sergius.core.presentation.ui.QuestionUiDto
import com.sergius.exam.presentation.getBackgroundColor
import com.sergius.exam.presentation.mappers.toQuestionOptionUiDto
import com.sergius.exam.presentation.questionNumberBackgroundColor
import com.sergius.exam.presentation.questionNumberBorderColor
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun ExamBySubjectRoot(
    viewmodel: ExamBySubjectViewModel = koinViewModel(),
    subject: String,
    mode: String,
    onStopTestClick: () -> Unit
) {
    viewmodel.updateMode(mode)
    viewmodel.updateSubject(subject)
    val currentQuestion = viewmodel.currentQuestion.collectAsStateWithLifecycle()
    val questionsNumbers = viewmodel.getQuestionsNumbers()

    TestBySubject(
        subject = subject,
        questionsNumbers = questionsNumbers,
        question = currentQuestion.value,
        isLastQuestion = viewmodel.isLastQuestion(),
        onAction = { action ->
            when (action) {
                ExamBySubjectAction.onQuestionOptionClick -> {
                    viewmodel.saveAnswer()
                    val selectedOption = currentQuestion.value.options.first { it.selected }
                    if (selectedOption.isCorrect) {
                        viewmodel.wait {
                            viewmodel.proceedToTheNextQuestion()
                        }
                    }
                }

                ExamBySubjectAction.onNextQuestionClick -> viewmodel.proceedToTheNextQuestion()
                ExamBySubjectAction.onCompleteTestClick -> onStopTestClick()
                else -> Unit
            }
        })
}

@Composable
fun TestBySubject(
    subject: String,
    questionsNumbers: List<QuestionNumberUiDto>,
    question: QuestionUiDto,
    isLastQuestion: Boolean = false,
    onAction: (ExamBySubjectAction) -> Unit
) {
    NauticalExamsScaffold {
        var mutableQuestionNumber by remember { mutableIntStateOf(question.questionNumber) }
        var isCorrectOptionSelected by remember { mutableStateOf(false) }
        var answered by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Spacer(modifier = Modifier.padding(vertical = 16.dp))
            StopExamButton(
                onClick = { onAction(ExamBySubjectAction.onCompleteTestClick) }
            )

            ExamTitle(title = subject)
            Spacer(modifier = Modifier.padding(vertical = 4.dp))

            val scope = rememberCoroutineScope()
            val questionNumbersScrollState = rememberScrollState()
            val maxValue = questionNumbersScrollState.maxValue
            val scrollStep = if (!questionsNumbers.isEmpty()) {
                maxValue / questionsNumbers.size
            } else 0
            var mutableScrollAmount by remember { mutableIntStateOf(scrollStep) }
            Row(
                modifier = Modifier
                    .horizontalScroll(questionNumbersScrollState)
                    .padding(horizontal = 8.dp)
            ) {
                questionsNumbers.forEach {
                    QuestionNumberBox(
                        questionNumber = it.questionNumber,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .background(
                                color = it.questionNumberBackgroundColor(),
                                shape = RoundedCornerShape(8.dp)
                            ),
                        borderColor = it.questionNumberBorderColor(question)
                    )
                }
            }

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
                        text = question.question,
                        modifier = Modifier.fillMaxWidth()
                    )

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
                                        onAction(ExamBySubjectAction.onQuestionOptionClick)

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
                                colors = CardDefaults.cardColors(
                                    containerColor = option.getBackgroundColor(showCorrectOption)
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
                            onAction(ExamBySubjectAction.onCompleteTestClick)
                        } else {
                            onAction(ExamBySubjectAction.onNextQuestionClick)
                        }
                    }
                )
            }
            Spacer(modifier = Modifier.padding(vertical = 24.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExamRunPreview() {
    val questionNumbers = (1..10).map {
        if (it == 1)
            QuestionNumberUiDto(answered = true, isCorrect = true, questionNumber = it)
        else if (it == 2) {
            QuestionNumberUiDto(answered = true, isCorrect = false, questionNumber = it)
        } else {
            QuestionNumberUiDto(questionNumber = it)
        }
    }

    val option =
        QuestionOption(id ="test", answerOption = AnswerOption.A, optionText = "option 1", isCorrect = true)
            .toQuestionOptionUiDto()

    val question = QuestionUiDto(
        id = "1",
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
        TestBySubject(
            subject = ExamSubject.NAVIGATION_THEORY.title,
            questionsNumbers = questionNumbers,
            question = question,
            onAction = {},
        )
    }
}
