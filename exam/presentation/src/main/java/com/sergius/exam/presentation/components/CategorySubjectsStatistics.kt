package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.core.presentation.ui.displayName
import com.sergius.exam.domain.ExamSubjectStatisticsUi
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.exams_by_subject_overview.ExamBySubjectOverviewAction

@Composable
fun CategorySubjectsStatistics(
    subjects: List<ExamSubjectStatisticsUi>,
    onAction: (ExamBySubjectOverviewAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val description = stringResource(R.string.category_subjects_statistics)
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp)
            .semantics {
                contentDescription = description
            }
    ) {
        items(subjects) {
            val subjectWithStats: SubjectWithStatistics = it.subjectWithStats
            val subjectStatDescription = stringResource(R.string.card_subject_statistics, subjectWithStats.subject.displayName())
            SubjectStatisticsOutlinedCard(
                subjectWithStats = subjectWithStats,
                onClick = {
                    it.onClick()
                    onAction(ExamBySubjectOverviewAction.OnSubjectClick)
                },
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = subjectStatDescription
                    }
            )
        }
    }
}