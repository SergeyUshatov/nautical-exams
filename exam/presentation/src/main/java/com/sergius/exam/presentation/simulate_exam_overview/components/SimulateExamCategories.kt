package com.sergius.exam.presentation.simulate_exam_overview.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.presentation.simulate_exam_overview.SimulateExamOverviewAction

@Composable
fun SimulateExamCategories(
    categories: List<ExamCategoryUi>,
    onAction: (SimulateExamOverviewAction) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier
            .padding(horizontal = 8.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        items(categories) { item ->
            OutlinedButton(
                onClick = {
                    item.onClick()
                    onAction(SimulateExamOverviewAction.OnCategoryClick)
                },
                modifier = Modifier
                    .padding(horizontal = 4.dp),
                border = if (item.selected) {
                    BorderStroke(width = 1.dp, color = Color.Green)
                } else {
                    BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            ) {
                Text(text = item.category.name, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}