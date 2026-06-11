package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamHistoryUI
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