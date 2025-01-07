package com.sergius.exam.presentation.exam_by_subject

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.ExamSubject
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
fun ExamBySubjectRoot(
    viewmodel: ExamBySubjectViewModel = koinViewModel(),
    category: String,
    subject: String,
    mode: String,
    onCompleteExamClick: () -> Unit
) {
    viewmodel.updateCategory(category)
    viewmodel.updateMode(mode)
    viewmodel.updateSubject(subject)
    val currentQuestion = viewmodel.currentQuestion.collectAsStateWithLifecycle()

    ExamBySubject(
        subject = subject,
        questionsNumbers = viewmodel.questionsNumbers,
        question = currentQuestion.value,
        isLastQuestion = viewmodel.isLastQuestion(),
        onAction = { action ->
            when (action) {
                ExamAction.OnQuestionOptionClick -> {
                    viewmodel.saveAnswer()
                    if (viewmodel.isSelectedOptionCorrect()) {
                        viewmodel.wait {
                            viewmodel.proceedToTheNextQuestion()
                        }
                    }
                }

                ExamAction.OnNextQuestionClick -> viewmodel.proceedToTheNextQuestion()
                ExamAction.OnCompleteExamClick -> onCompleteExamClick()
                else -> Unit
            }
        }
    )
}

@Composable
fun ExamBySubject(
    subject: String,
    questionsNumbers: List<QuestionNumberUiDto>,
    question: QuestionUiDto,
    isLastQuestion: Boolean = false,
    onAction: (ExamAction) -> Unit
) {
    NauticalExamsScaffold {
        ExamContent(
            subject = subject,
            questionsNumbers = questionsNumbers,
            question = question,
            isLastQuestion = isLastQuestion,
            onAction = onAction
        )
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
        QuestionOption(id = "test", answerOption = AnswerOption.A, optionText = "option 1", isCorrect = true)
            .toQuestionOptionUiDto()

    val question = QuestionUiDto(
        id = "1",
        questionNumber = 3,
        question = "Question 1 Question 1 Question 1 Question 1 Question 1 Question 1 ",
        options = listOf(
            option.copy(selected = true),
            option.copy(optionText = "option 2", selected = true, isCorrect = false),
            option.copy(optionText = "option 3", selected = false, isCorrect = false),
            option.copy(
                optionText = "option 4 option 4 option 4 option 4 option 4 option 4 option 4 option 4 ",
                selected = false,
                isCorrect = false
            ),
        ),
        answered = false,
    )

    NauticalExamsTheme {
        ExamBySubject(
            subject = ExamSubject.PER_NAVIGATION_THEORY.title,
            questionsNumbers = questionNumbers,
            question = question,
            onAction = {},
        )
    }
}
