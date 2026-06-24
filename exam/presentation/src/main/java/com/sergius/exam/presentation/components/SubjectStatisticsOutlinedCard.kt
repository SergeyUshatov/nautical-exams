package com.sergius.exam.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.core.presentation.designsystem.NauticalExamsDarkRed
import com.sergius.core.presentation.designsystem.NauticalExamsUnanswered
import com.sergius.core.presentation.designsystem.components.ProgressBox
import com.sergius.core.presentation.ui.displayName
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.model.getSubjectImage

@Composable
private fun calculateMinProgressValue(totalQuestions: Int) = if (totalQuestions > 100) 0.18f else 0.15f

@Composable
private fun defineCorrectProgressShape(unansweredQuestions: Int, incorrectAnswers: Int) =
    if (unansweredQuestions > 0 || incorrectAnswers > 0) {
        RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp)
    } else {
        RoundedCornerShape(4.dp)
    }

@Composable
fun calculateCorrectProgress(completionPercentage: Int, minProgressValue: Float): Float {
    val correctlyAnswered = completionPercentage / 100.0f
    return if (correctlyAnswered > minProgressValue) correctlyAnswered else minProgressValue
}

@Composable
private fun CorrectAnswersProgress(
    correctAnswers: Int,
    incorrectAnswers: Int,
    unansweredQuestions: Int,
    totalQuestions: Int,
    modifier: Modifier = Modifier
) {
    if (correctAnswers > 0) {
        val description = stringResource(R.string.correct_answers_stat)
        ProgressBox(
            text = "$correctAnswers/$totalQuestions",
            shape = defineCorrectProgressShape(unansweredQuestions, incorrectAnswers),
            modifier = modifier.semantics {
                contentDescription = description
            }
        )
        Spacer(modifier = Modifier.padding(horizontal = 0.5.dp))
    }
}

@Composable
private fun calculateUnansweredProgress(unansweredPercentage: Float, minProgressValue: Float) =
    if (unansweredPercentage > minProgressValue) unansweredPercentage else minProgressValue


@Composable
private fun UnansweredAnswersProgress(
    correctAnswers: Int,
    unansweredQuestions: Int,
    incorrectAnswers: Int,
    totalQuestions: Int,
    modifier: Modifier = Modifier
) {
    if (unansweredQuestions > 0) {
        val description = stringResource(R.string.unanswered_stat)
        ProgressBox(
            text = "$unansweredQuestions/$totalQuestions",
            shape = when {
                correctAnswers == 0 && incorrectAnswers == 0 -> RoundedCornerShape(4.dp)
                correctAnswers == 0 && incorrectAnswers > 0 -> RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp)
                correctAnswers > 0 && incorrectAnswers == 0 -> RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp)
                else -> RectangleShape
            },
            backgroundColor = NauticalExamsUnanswered,
            modifier = modifier.semantics {
                contentDescription = description
            }
        )
        Spacer(modifier = Modifier.padding(horizontal = 0.5.dp))
    }
}

@Composable
private fun calculateIncorrectProgress(incorrectAnswersPercentage: Float, minProgressValue: Float) =
    if (incorrectAnswersPercentage > minProgressValue) incorrectAnswersPercentage else minProgressValue

@Composable
private fun IncorrectAnswersProgress(
    correctAnswers: Int,
    unansweredQuestions: Int,
    incorrectAnswers: Int,
    totalQuestions: Int,
    modifier: Modifier = Modifier
) {
    if (incorrectAnswers > 0) {
        val description = stringResource(R.string.incorrect_answers_stat)
        ProgressBox(
            text = "$incorrectAnswers/$totalQuestions",
            shape = if (correctAnswers > 0 || unansweredQuestions > 0) {
                RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp)
            } else {
                RoundedCornerShape(4.dp)
            },
            backgroundColor = NauticalExamsDarkRed,
            modifier = modifier.semantics {
                contentDescription = description
            }
        )
    }
}

@Composable
fun SubjectStatisticsOutlinedCard(
    subjectWithStats: SubjectWithStatistics,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors().copy(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        ),
        border = BorderStroke(1.dp, Color.Transparent)
    ) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val description = subjectWithStats.subject.displayName()
            Icon(
                imageVector = subjectWithStats.subject.getSubjectImage(),
                contentDescription = stringResource(R.string.subject_statistics_icon),
                modifier = Modifier.padding(8.dp)
            )

            val completionPercentage = subjectWithStats.completionPercentage
            Column(
                modifier = Modifier
                    .weight(0.8f)
                    .padding(start = 8.dp)
            ) {
                Text(text = description)
                Spacer(modifier = Modifier.padding(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val correctAnswers = subjectWithStats.correctAnswers
                    val totalQuestions = subjectWithStats.totalQuestions
                    val unansweredQuestions = subjectWithStats.unansweredQuestions
                    val incorrectAnswers = subjectWithStats.incorrectAnswers
                    val minProgressValue = calculateMinProgressValue(totalQuestions)
                    CorrectAnswersProgress(
                        correctAnswers = correctAnswers,
                        totalQuestions = totalQuestions,
                        unansweredQuestions = unansweredQuestions,
                        incorrectAnswers = incorrectAnswers,
                        modifier = Modifier.weight(calculateCorrectProgress(completionPercentage, minProgressValue))
                    )

                    val unansweredPercentage = unansweredQuestions.toFloat() / totalQuestions
                    UnansweredAnswersProgress(
                        totalQuestions = totalQuestions,
                        unansweredQuestions = unansweredQuestions,
                        correctAnswers = correctAnswers,
                        incorrectAnswers = incorrectAnswers,
                        modifier = Modifier
                            .weight(calculateUnansweredProgress(unansweredPercentage, minProgressValue))
                    )

                    val incorrectAnswersPercentage = incorrectAnswers.toFloat() / totalQuestions
                    IncorrectAnswersProgress(
                        correctAnswers = correctAnswers,
                        unansweredQuestions = unansweredQuestions,
                        incorrectAnswers = incorrectAnswers,
                        totalQuestions = totalQuestions,
                        modifier = Modifier.weight(calculateIncorrectProgress(incorrectAnswersPercentage, minProgressValue))
                    )
                }
            }
            Box(
                modifier = Modifier.weight(0.2f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$completionPercentage %",
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview
@Composable
private fun SubjectStatisticsOutlinedCardPreview() {
    val statistics = SubjectWithStatistics(
        id = "1",
        subject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE,
        totalQuestions = 45,
        correctAnswers = 10,
        incorrectAnswers = 20,
        unansweredQuestions = 15,
        completionPercentage = 30,
    )
    SubjectStatisticsOutlinedCard(
        subjectWithStats = statistics,
        onClick = {}
    )
}