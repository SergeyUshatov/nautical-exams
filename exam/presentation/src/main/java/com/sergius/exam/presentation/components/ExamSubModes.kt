package com.sergius.exam.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sergius.exam.domain.ExamSubModeUi
import com.sergius.exam.presentation.components.ext.textValue
import com.sergius.exam.presentation.exams_by_subject_overview.ExamBySubjectOverviewAction

@Composable
fun ExamSubModes(
    subModes: List<ExamSubModeUi>,
    onAction: (ExamBySubjectOverviewAction) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        items(subModes) { item ->
            OutlinedButton(
                onClick = {
                    item.onClick()
                    onAction(ExamBySubjectOverviewAction.onSubModeClick)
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
                val itemText = item.textValue()
                Text(
                    text = itemText,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.semantics {
                        contentDescription = itemText
                    })
            }
        }
    }

    Spacer(modifier = Modifier.padding(vertical = 8.dp))
}