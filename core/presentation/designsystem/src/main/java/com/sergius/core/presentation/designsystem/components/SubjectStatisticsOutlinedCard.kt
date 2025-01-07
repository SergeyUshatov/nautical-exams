package com.sergius.core.presentation.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sergius.core.presentation.designsystem.AnchorIcon
import com.sergius.core.presentation.designsystem.NauticalExamsDarkRed
import com.sergius.core.presentation.designsystem.NauticalExamsUnanswered

@Composable
fun SubjectStatisticsOutlinedCard(
    subject: String,
    image: ImageVector,// = AnchorIcon,
    totalQuestions: Int,
    correctAnswers: Int,
    incorrectAnswers: Int,
    unansweredQuestions: Int,
    completionPercentage: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier
    ) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = image,
                contentDescription = subject,
                modifier = Modifier.padding(8.dp)
            )
            Column(
                modifier = Modifier
                    .weight(0.8f)
                    .padding(start = 8.dp)
            ) {
                Text(text = subject)
                Spacer(modifier = Modifier.padding(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (correctAnswers > 0) {
                        val weight = if (completionPercentage.toFloat() / 100.0f > 0.1f) {
                            completionPercentage / 100.0f
                        } else 0.1f
                        ProgressBox(
                            text = "$correctAnswers/$totalQuestions",
                            shape = if (unansweredQuestions > 0 || incorrectAnswers > 0) {
                                RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp)
                            } else {
                                RoundedCornerShape(4.dp)
                            },
                            modifier = Modifier.weight(weight)
                        )
                        Spacer(modifier = Modifier.padding(horizontal = 0.5.dp))
                    }

                    if (unansweredQuestions > 0) {
                        val weight: Float = if (unansweredQuestions.toFloat() / totalQuestions > 0.1f) {
                            unansweredQuestions.toFloat() / totalQuestions
                        } else 0.1f
                        ProgressBox(
                            text = "$unansweredQuestions/$totalQuestions",
                            shape = if (correctAnswers == 0 && incorrectAnswers == 0) {
                                RoundedCornerShape(4.dp)
                            } else if (correctAnswers == 0 && incorrectAnswers > 0) {
                                RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp)
                            } else if (correctAnswers > 0 && incorrectAnswers == 0) {
                                RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp)
                            } else {
                                RectangleShape
                            },
                            backgroundColor = NauticalExamsUnanswered,
                            modifier = Modifier.weight(weight)
                        )
                        Spacer(modifier = Modifier.padding(horizontal = 0.5.dp))
                    }

                    if (incorrectAnswers > 0) {
                        val weight = if (incorrectAnswers.toFloat() / totalQuestions > 0.1f) {
                            incorrectAnswers.toFloat() / totalQuestions
                        } else 0.1f
                        ProgressBox(
                            text = "$incorrectAnswers/$totalQuestions",
                            shape = if (correctAnswers > 0 || unansweredQuestions > 0) {
                                RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp)
                            } else {
                                RoundedCornerShape(4.dp)
                            },
                            backgroundColor = NauticalExamsDarkRed,
                            modifier = Modifier.weight(weight)
                        )
                    }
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
fun SubjectStatisticsOutlinedCardPreview() {
    SubjectStatisticsOutlinedCard(
        subject = "Nautical Nomenclature",
        image = AnchorIcon,
        totalQuestions = 45,
        correctAnswers = 10,
        incorrectAnswers = 20,
        unansweredQuestions = 15,
        completionPercentage = 30,
        onClick = {},
    )
}