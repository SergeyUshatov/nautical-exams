package com.sergius.exam.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedCorrectResult
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedIncorrectResult
import com.sergius.exam.domain.AnswerResultUi
import com.sergius.exam.domain.QuestionOptionUiDto
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.components.ext.getResultBorderColor

@Composable
fun ExamAnswers(
    answeredQuestions: List<AnswerResultUi>,
    modifier: Modifier = Modifier
) {
    val containerDescription = stringResource(R.string.answer_results_container)
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .semantics {
                contentDescription = containerDescription
            },
        verticalArrangement = Arrangement.spacedBy(space = 16.dp)
    ) {
        items(answeredQuestions) { answer ->
            val answerDescription = stringResource(R.string.answer_result_item)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .semantics {
                        contentDescription = answerDescription
                    },
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(4.dp)
                ) {
                    QuestionBox(
                        answer = answer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    )

                    Spacer(modifier = Modifier.padding(vertical = 2.dp))
                    val options = answer.question?.options
                    options?.forEach { option ->
                        Spacer(modifier = Modifier.padding(vertical = 4.dp))
                        OptionBox(
                            answer = answer,
                            option = option,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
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
                                )
                        )
                    }
                    Spacer(modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }
    }
}

@Composable
private fun QuestionBox(
    answer: AnswerResultUi,
    modifier: Modifier = Modifier
) {
    Box {
        Text(
            text = "${answer.questionNumber}. ${answer.question?.question!!}",
            modifier = modifier,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun OptionBox(
    answer: AnswerResultUi,
    option: QuestionOptionUiDto,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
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