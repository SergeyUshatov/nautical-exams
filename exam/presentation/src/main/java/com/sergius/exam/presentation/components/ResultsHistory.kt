package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedCorrectResult
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedIncorrectResult
import com.sergius.exam.domain.ExamHistoryUI
import com.sergius.exam.presentation.R

@Composable
fun ResultsHistory(
    historyResults: List<ExamHistoryUI>,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
    ) {
        items(historyResults) {
            val itemDescription = stringResource(R.string.exam_results_history_item)
            OutlinedCard(
                onClick = { it.onClick() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .semantics {
                        contentDescription = itemDescription
                    },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val color = MaterialTheme.colorScheme.secondary
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .weight(0.75f)
                    ) {
                        Text(
                            text = stringResource(R.string.correct_answers_result, it.correctAnswers, it.totalQuestions),
                            color = color,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            text = it.date,
                            color = color,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Text(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .weight(0.25f),
                        text = it.status.name,
                        textAlign = TextAlign.Center,
                        color = if (it.status == ExamStatus.Passed) {
                            NauticalExamsSelectedCorrectResult
                        } else {
                            NauticalExamsSelectedIncorrectResult
                        }
                    )
                }
            }
        }
    }
}