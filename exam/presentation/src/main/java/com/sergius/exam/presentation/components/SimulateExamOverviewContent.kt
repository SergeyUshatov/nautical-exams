package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamHistoryUI
import com.sergius.exam.presentation.simulate_exam_overview.SimulateExamOverviewAction

@Composable
fun SimulateExamOverviewContent(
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