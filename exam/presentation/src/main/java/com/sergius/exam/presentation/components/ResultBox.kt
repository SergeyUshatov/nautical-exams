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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedCorrectResult
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedIncorrectResult
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.exam.presentation.R

@Composable
fun ResultBox(
    correctAnswers: Int,
    incorrectAnswers: Int,
    totalQuestions: Int,
    status: ExamStatus,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surface
            ),
    ) {
        Spacer(modifier = Modifier.padding(vertical = 2.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.correct_answers),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
                    .weight(0.8f),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Start
            )

            Text(
                text = "${correctAnswers}/${totalQuestions}",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
                    .weight(0.2f),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.padding(vertical = 2.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.incorrect_answers),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .weight(0.8f),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Start
            )

            Text(
                text = "${incorrectAnswers}/${totalQuestions}",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .weight(0.2f),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.padding(vertical = 2.dp))

        Text(
            text = stringResource(R.string.exam, status),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            color = if (status == ExamStatus.Passed) NauticalExamsSelectedCorrectResult else NauticalExamsSelectedIncorrectResult,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.padding(vertical = 2.dp))
    }
}