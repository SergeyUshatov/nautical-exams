package com.sergius.exam.presentation.simulate_exam

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.QuestionOption
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.domain.QuestionNumberUiDto
import com.sergius.exam.domain.QuestionUiDto
import com.sergius.exam.presentation.components.ExamContent
import com.sergius.exam.presentation.exam.ExamAction
import com.sergius.exam.presentation.mappers.toQuestionOptionUiDto
import org.koin.androidx.compose.koinViewModel

@Composable
fun SimulateExamRoot(
    viewmodel: SimulateExamViewModel = koinViewModel(),
    onCompleteExamClick: (String) -> Unit,
) {
    SimulateExam(
        subject = viewmodel.category.name,
        questionsNumbers = viewmodel.questionsNumbers,
        question = viewmodel.currentQuestion.value,
        isLastQuestion = viewmodel.isLastQuestion(),
        onAction = { action ->
            when (action) {
                ExamAction.OnQuestionOptionClick -> {
                    viewmodel.saveAnswer()
                    viewmodel.isSelectedOptionCorrect()
                    if (viewmodel.isSelectedOptionCorrect()) {
                        viewmodel.wait {
                            viewmodel.proceedToTheNextQuestion()
                        }
                    }
                }

                ExamAction.OnNextQuestionClick -> viewmodel.proceedToTheNextQuestion()
                ExamAction.OnCompleteExamClick -> onCompleteExamClick(viewmodel.examId)
                else -> Unit
            }
        }
    )
}

@Composable
fun SimulateExam(
    subject: String,
    questionsNumbers: List<QuestionNumberUiDto>,
    question: QuestionUiDto,
    isLastQuestion: Boolean = false,
    onAction: (ExamAction) -> Unit,
) {
    NauticalExamsScaffold {
        ExamContent(
            subject = subject,
            questionsNumbers = questionsNumbers,
            question = question,
            isLastQuestion = isLastQuestion,
            onAction = onAction,
            modifier = Modifier.padding(top = 48.dp)
        )
    }
}

@Preview
@Composable
fun SimulateExamPreview() {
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
            onAction = {}
        )
    }
}