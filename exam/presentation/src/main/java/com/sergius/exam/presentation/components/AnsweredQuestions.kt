package com.sergius.exam.presentation.components


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter.Companion.tint
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sergius.core.presentation.designsystem.KeyboardArrowDownIcon
import com.sergius.core.presentation.designsystem.KeyboardArrowUpIcon
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedCorrectResult
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedIncorrectResult
import com.sergius.exam.domain.AnswerResultUi
import com.sergius.exam.domain.QuestionOptionUiDto
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.components.ext.getResultBorderColor

@Composable
fun AnsweredQuestionsLandscape(
    answeredQuestions: List<AnswerResultUi>,
    modifier: Modifier = Modifier
) {
    val defaultAnswer = AnswerResultUi(id = "", questionId = "", questionNumber = 0)
    var qAnswer by remember { mutableStateOf(defaultAnswer) }
    val containerDescription = stringResource(R.string.answer_results_container)
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 16.dp)
    ) {
        LazyColumn(
            modifier = modifier
                .padding(top = 4.dp)
                .weight(1f)
                .semantics {
                    contentDescription = containerDescription
                },
            verticalArrangement = Arrangement.spacedBy(space = 16.dp)
        ) {
            items(answeredQuestions) { answer ->
                var shouldShowOptions by remember { mutableStateOf(false) }
                val answerResult = stringResource(R.string.answer_result)
                Card(
                    colors = CardDefaults.cardColors().copy(
                        containerColor = getCardContainerColor(shouldShowOptions, answer)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .semantics {
                            contentDescription = answerResult
                        }
                        .clickable(
                            enabled = true,
                            onClick = {
                                shouldShowOptions = !shouldShowOptions
                                if (shouldShowOptions) {
                                    qAnswer = answer
                                } else {
                                    qAnswer = defaultAnswer
                                }
                            }
                        ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            QuestionTextLandscape(answer, shouldShowOptions)
                            Image(
                                imageVector = KeyboardArrowUpIcon,
                                contentDescription = stringResource(R.string.dropdown_icon),
                                modifier = Modifier
                                    .weight(0.1f)
                                    .rotate(if (shouldShowOptions) 90f else 0f),
                                colorFilter = tint(
                                    color = getCollapsedCardContentColor(shouldShowOptions)
                                )
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = modifier
                .padding(top = 4.dp)
                .weight(2f)
        ) {
            qAnswer.question?.options?.forEach { option ->
                Spacer(modifier = Modifier.padding(vertical = 4.dp))
                OptionBox(
                    answer = qAnswer,
                    option = option,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .background(
                            color = getOptionBackgroundColor(option, qAnswer),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = 1.dp,
                            shape = RoundedCornerShape(8.dp),
                            color = option.getResultBorderColor()
                        )
                )
            }
        }
    }
}

@Composable
fun AnsweredQuestions(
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
        items(answeredQuestions) {
            AnsweredQuestion(it)
        }
    }
}

@Composable
private fun AnsweredQuestion(
    answer: AnswerResultUi
) {
    var shouldShowOptions by remember { mutableStateOf(false) }
    val answerResult = stringResource(R.string.answer_result)
    Card(
        colors = CardDefaults.cardColors().copy(
            containerColor = getCardContainerColor(shouldShowOptions, answer)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .semantics {
                contentDescription = answerResult
            }
            .clickable(
                enabled = true,
                onClick = { shouldShowOptions = !shouldShowOptions }
            ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuestionText(
                    answer = answer,
                    shouldShowOptions = shouldShowOptions,
                    modifier = Modifier
                    .weight(9f)
                )

                Image(
                    imageVector = if (shouldShowOptions) KeyboardArrowUpIcon else KeyboardArrowDownIcon,
                    contentDescription = stringResource(R.string.dropdown_icon),
                    modifier = Modifier
                        .weight(1f),
                    colorFilter = tint(
                        color = getCollapsedCardContentColor(shouldShowOptions)
                    )
                )
            }

            if (shouldShowOptions) {
                HorizontalDivider(
                    thickness = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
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
                                color = getOptionBackgroundColor(option, answer),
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

@Composable
private fun getOptionBackgroundColor(
    option: QuestionOptionUiDto,
    answer: AnswerResultUi
): Color = if (option.answerOption == answer.correctOption) {
    NauticalExamsSelectedCorrectResult
} else if (answer.selectedOption != answer.correctOption && option.answerOption == answer.selectedOption) {
    NauticalExamsSelectedIncorrectResult
} else {
    Color.Unspecified
}

@Composable
private fun RowScope.QuestionTextLandscape(
    answer: AnswerResultUi,
    shouldShowOptions: Boolean
) {
    Text(
        text = "${answer.questionNumber}. ${answer.question?.question}",
        modifier = Modifier
            .weight(0.9f)
            .padding(8.dp),
        color = getCollapsedCardContentColor(shouldShowOptions)
    )
}

@Composable
private fun QuestionText(
    answer: AnswerResultUi,
    shouldShowOptions: Boolean,
    modifier: Modifier = Modifier
) {
    Text(
        text = "${answer.questionNumber}. ${answer.question?.question}",
        modifier = modifier
            .padding(8.dp),
        color = getCollapsedCardContentColor(shouldShowOptions)
    )
}

@Composable
private fun getCardContainerColor(shouldShowOptions: Boolean, answer: AnswerResultUi): Color =
    if (shouldShowOptions) {
        Color.Unspecified
    } else {
        if (answer.correctOption == answer.selectedOption) {
            NauticalExamsSelectedCorrectResult
        } else {
            NauticalExamsSelectedIncorrectResult
        }
    }

@Composable
private fun getCollapsedCardContentColor(shouldShowOptions: Boolean): Color = if (shouldShowOptions) {
    MaterialTheme.colorScheme.secondary
} else {
    MaterialTheme.colorScheme.onPrimary
}
