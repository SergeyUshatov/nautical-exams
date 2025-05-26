package com.sergius.exam.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedCorrectResult
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedIncorrectResult
import com.sergius.exam.presentation.R

@Composable
fun ResultBox(
    correctAnswers: Int,
    incorrectAnswers: Int,
    totalQuestions: Int,
    status: ExamStatus,
    modifier: Modifier = Modifier
) {
    val description = stringResource(R.string.exam_result_box)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surface
            )
            .semantics {
                contentDescription = description
            }
        ,
    ) {
        Spacer(modifier = Modifier.padding(vertical = 4.dp))
        ExamStatus(
            status = status,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.padding(vertical = 2.dp))
        CorrectAnswers(
            correctAnswers = correctAnswers,
            totalQuestions = totalQuestions,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.padding(vertical = 4.dp))
        IncorrectAnswers(
            incorrectAnswers = incorrectAnswers,
            totalQuestions = totalQuestions,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.padding(vertical = 4.dp))
    }
}

@Composable
fun ExamStatus(
    status: ExamStatus,
    modifier: Modifier = Modifier
) {
    val description = stringResource(R.string.exam_status)
    Text(
        text = stringResource(R.string.exam, status),
        modifier = modifier
            .semantics {
                contentDescription = description
            },
        color = if (status == ExamStatus.Passed) NauticalExamsSelectedCorrectResult else NauticalExamsSelectedIncorrectResult,
        textAlign = TextAlign.Center
    )
}

@Composable
fun CorrectAnswers(
    correctAnswers: Int,
    totalQuestions: Int,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        val correctAnswersText = stringResource(R.string.correct_answers)
        Answers(
            text = correctAnswersText,
            description = correctAnswersText,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
                .weight(0.8f)
        )

        OfTotalQuestions(
            text = "${correctAnswers}/${totalQuestions}",
            description = stringResource(R.string.correct_of_total),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
                .weight(0.2f)
        )
    }
}

@Composable
fun IncorrectAnswers(
    incorrectAnswers: Int,
    totalQuestions: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
    ) {
        val incorrectAnswersText = stringResource(R.string.incorrect_answers)
        Answers(
            text = incorrectAnswersText,
            description = incorrectAnswersText,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
                .weight(0.8f)
        )

        OfTotalQuestions(
            text = "${incorrectAnswers}/${totalQuestions}",
            description = stringResource(R.string.incorrect_of_total),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
                .weight(0.2f)
        )
    }
}

@Composable
fun Answers(
    text: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier
            .semantics {
                contentDescription = description
            },
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Start
    )
}

@Composable
fun OfTotalQuestions(
    text: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier
            .semantics {
                contentDescription = description
            },
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center
    )
}