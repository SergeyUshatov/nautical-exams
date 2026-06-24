package com.sergius.exam.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedCorrectResult
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedIncorrectResult
import com.sergius.core.presentation.ui.displayName
import com.sergius.exam.domain.ExamResultUi
import com.sergius.exam.presentation.R

@Composable
fun ResultBox(
    examResult: ExamResultUi,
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
            },
    ) {
        Spacer(modifier = Modifier.padding(vertical = 4.dp))
        ExamStatus(
            status = examResult.status,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.padding(vertical = 2.dp))
        MistakesBySubject(
            mistakes = examResult.correctBySubject,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.padding(vertical = 2.dp))
        HorizontalDivider(thickness = 2.dp, modifier = Modifier.padding(horizontal = 8.dp))

        Spacer(modifier = Modifier.padding(vertical = 4.dp))
        CorrectAnswers(
            correctAnswers = examResult.correctAnswers,
            totalQuestions = examResult.totalQuestions,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.padding(vertical = 4.dp))
        IncorrectAnswers(
            incorrectAnswers = examResult.incorrectAnswers,
            totalQuestions = examResult.totalQuestions,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        )
        Spacer(modifier = Modifier.padding(vertical = 4.dp))
    }
}

@Composable
private fun MistakesBySubject(
    mistakes: Map<ExamSubject, Int>,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        val items = mistakes.entries.sortedBy { it.key.order }
        items(items) {
            MistakeBySubject(
                subject = it.key,
                mistakes = it.value,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun MistakeBySubject(
    subject: ExamSubject,
    mistakes: Int,
    modifier: Modifier = Modifier
) {
    ResultInfoField(
        modifier = modifier.fillMaxWidth(),
        fieldName = {
            val text = stringResource(R.string.subject_mistakes_result, subject.displayName())
            ResultFieldName(
                text = text,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .semantics { contentDescription = text }
            )
        },
        fieldValue = {
            val text = stringResource(R.string.subject_mistakes, mistakes, subject.questionsAmount)
            ResultFieldValue(
                text = text,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .semantics { contentDescription = text }
            )
        }
    )
}

@Composable
private fun ExamStatus(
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
private fun CorrectAnswers(
    correctAnswers: Int,
    totalQuestions: Int,
    modifier: Modifier = Modifier
) {
    val correctAnswersText = stringResource(R.string.correct_answers)
    ResultInfoField(
        modifier = modifier,
        fieldName = {
            val description = correctAnswersText
            ResultFieldName(
                text = correctAnswersText,
                modifier = Modifier.padding(horizontal = 4.dp)
                    .semantics { contentDescription = description }
            )
        },
        fieldValue = {
            val description = stringResource(R.string.correct_of_total)
            ResultFieldValue(
                text = "${correctAnswers}/${totalQuestions}",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .semantics { contentDescription = description }
            )
        }
    )
}

@Composable
private fun IncorrectAnswers(
    incorrectAnswers: Int,
    totalQuestions: Int,
    modifier: Modifier = Modifier
) {
    ResultInfoField(
        modifier = modifier,
        fieldName = {
            val incorrectAnswersText = stringResource(R.string.incorrect_answers)
            ResultFieldName(
                text = incorrectAnswersText,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .semantics { contentDescription = incorrectAnswersText }
            )
        },
        fieldValue = {
            val description = stringResource(R.string.incorrect_of_total)
            ResultFieldValue(
                text = "${incorrectAnswers}/${totalQuestions}",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .semantics { contentDescription = description }
            )
        }
    )
}