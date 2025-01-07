package com.sergius.exam.presentation.exam_result

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedCorrectResult
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedIncorrectResult
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.domain.AnswerResultUi
import com.sergius.exam.domain.ExamResultUi
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.exam.domain.QuestionOptionUiDto
import com.sergius.exam.domain.QuestionUiDto
import com.sergius.exam.domain.isValid
import com.sergius.exam.presentation.components.ResultBox
import com.sergius.exam.presentation.getResultBorderColor
import org.koin.androidx.compose.koinViewModel

@Composable
fun ExamResultRoot(
    viewmodel: ExamResultViewModel = koinViewModel(),
    resultId: String,
    onBackClick: () -> Unit
) {
    viewmodel.updateExamResult(resultId)
    val examResult = viewmodel.examResult.collectAsState()
    ExamResult(
        examResult = examResult.value,
        onAction = { action ->
            when (action) {
                ExamResultAction.OnBackClick -> onBackClick()
                else -> Unit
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
        ) {
            Spacer(modifier = Modifier.padding(vertical = 2.dp))
            Text(
                text = "Go Back",
                textAlign = TextAlign.Start,
                textDecoration = TextDecoration.Underline,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp,
                modifier = Modifier
                    .padding(top = 16.dp, start = 16.dp)
                    .clickable(
                        enabled = true,
                        onClick = { onAction(ExamResultAction.OnBackClick) }
                    )
            )
            if (examResult.isValid()) {
                Spacer(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    text = examResult.category!!.name,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )

                Spacer(modifier = Modifier.padding(vertical = 8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .weight(0.9f),
                ) {
                    ResultBox(
                        correctAnswers = examResult.correctAnswers,
                        incorrectAnswers = examResult.incorrectAnswers,
                        totalQuestions = examResult.totalQuestions,
                        status = examResult.status,
                    )

                    Spacer(modifier = Modifier.padding(vertical = 1.dp))
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        onClick = {
                            shouldShowDetails = !shouldShowDetails
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        Text(
                            text = if (shouldShowDetails) "Hide answers" else "Show answers",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.primary,
                            textDecoration = TextDecoration.Underline
                        )
                    }

                    if (shouldShowDetails) {
                        val answeredQuestions = examResult.answers.filter { it.selectedOption != null }
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(space = 16.dp)
                        ) {
                            items(answeredQuestions) { answer ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .padding(4.dp)
                                    ) {
                                        val question = answer.question
                                        Box {
                                            Text(
                                                text = "${answer.questionNumber}. ${question?.question!!}",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(8.dp),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Spacer(modifier = Modifier.padding(vertical = 8.dp))
                                        val options = question?.options
                                        options?.forEach { option ->
                                            Spacer(modifier = Modifier.padding(vertical = 2.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        color = if (option.answerOption == answer.correctOption) {
                                                            NauticalExamsSelectedCorrectResult
                                                        } else if (answer.selectedOption != answer.correctOption && option.answerOption == answer.selectedOption) {
                                                            NauticalExamsSelectedIncorrectResult
                                                        } else {
                                                            Color.Unspecified
                                                        },
                                                        shape = RoundedCornerShape(8.dp)
                                                    )
                                                    .border(
                                                        width = 1.dp,
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = option.getResultBorderColor()
                                                    ),

                                                ) {
                                                Text(
                                                    text = option.optionText,
                                                    color = if (option.answerOption == answer.correctOption || option.answerOption == answer.selectedOption) {
                                                        MaterialTheme.colorScheme.onPrimary
                                                    } else {
                                                        MaterialTheme.colorScheme.secondary
                                                    },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ExamResultPreview() {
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
                    optionText = "option 1",
                    isCorrect = true,
                    selected = true
                ),
                QuestionOptionUiDto(
                    id = "1",
                    answerOption = AnswerOption.B,
                    optionText = "option 1",
                    isCorrect = false,
                    selected = true
                ),
                QuestionOptionUiDto(
                    id = "1",
                    answerOption = AnswerOption.C,
                    optionText = "option 1",
                    isCorrect = false,
                    selected = false
                ),
                QuestionOptionUiDto(
                    id = "1",
                    answerOption = AnswerOption.D,
                    optionText = "option 1",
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
