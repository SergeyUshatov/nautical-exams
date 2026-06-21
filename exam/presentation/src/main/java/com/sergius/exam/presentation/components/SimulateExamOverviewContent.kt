package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.Arrangement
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
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamHistoryUI
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.components.ext.textValue
import com.sergius.exam.presentation.simulate_exam_overview.SimulateExamOverviewAction

@Composable
fun SimulateExamOverviewContentPortrait(
    category: ExamCategoryUi,
    modifier: Modifier = Modifier,
    historyResults: List<ExamHistoryUI> = emptyList(),
    onAction: (SimulateExamOverviewAction) -> Unit,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        CategoryTitle(
            text = category.category.name,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        StartExamButton(onClick = {
            onAction(SimulateExamOverviewAction.OnStartClick)
        })

        ResultsHistory(historyResults = historyResults, onAction = onAction)
    }
}

@Composable
fun SimulateExamOverviewContentLandscape(
    category: ExamCategoryUi,
    modifier: Modifier = Modifier,
    historyResults: List<ExamHistoryUI> = emptyList(),
    onAction: (SimulateExamOverviewAction) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxSize(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier
                .padding(
                    horizontal = 16.dp,
                    vertical = 32.dp
                )
                .fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Top
        ) {
            CategoryTitle(
                text = category.category.name,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .padding(
                            horizontal = 16.dp,
                            vertical = 16.dp
                        )
                        .weight(1f),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Top
                ) {
                    StartExamButton(onClick = {
                        onAction(SimulateExamOverviewAction.OnStartClick)
                    })
                }

                Column(
                    modifier = Modifier
                        .padding(
                            horizontal = 32.dp,
                            vertical = 16.dp
                        )
                        .weight(3f),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Top
                ) {
                    ResultsHistory(historyResults = historyResults, onAction = onAction)
                }
            }
        }
    }
}

@Composable
private fun ResultsHistory(
    onAction: (SimulateExamOverviewAction) -> Unit,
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
                onClick = {
                    it.onClick()
                    onAction(SimulateExamOverviewAction.OnOpenResultClick)
                },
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
                    HistoryItemSummary(
                        correctAnswers = it.correctAnswers,
                        totalQuestions = it.totalQuestions,
                        date = it.date,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .weight(2f)
                    )

                    ExamHistoryItemStatus(
                        status = it.status,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryItemSummary(
    correctAnswers: Int,
    totalQuestions: Int,
    date: String,
    modifier: Modifier = Modifier
) {
    val color = MaterialTheme.colorScheme.secondary
    Column(modifier = modifier) {
        val correctAnswersDescription = stringResource(R.string.history_item_correct_answers)
        Text(
            text = stringResource(R.string.correct_answers_result, correctAnswers, totalQuestions),
            color = color,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .semantics {
                    contentDescription = correctAnswersDescription
                }
        )

        val dateDescription = stringResource(R.string.history_item_date)
        Spacer(modifier = Modifier.padding(vertical = 4.dp))
        Text(
            text = date,
            color = color,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .semantics {
                    contentDescription = dateDescription
                }
        )
    }
}

@Composable
private fun ExamHistoryItemStatus(
    status: ExamStatus,
    modifier: Modifier = Modifier
) {
    val description = stringResource(R.string.exam_status)
    Text(
        modifier = modifier
            .semantics {
                contentDescription = description
            },
        text = status.textValue(),
        textAlign = TextAlign.Center,
        color = if (status == ExamStatus.Passed) {
            NauticalExamsSelectedCorrectResult
        } else {
            NauticalExamsSelectedIncorrectResult
        }
    )
}