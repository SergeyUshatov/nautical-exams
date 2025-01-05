package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sergius.core.presentation.designsystem.components.SubjectOutlinedCard
import com.sergius.exam.presentation.exams_by_subject_overview.ExamBySubjectOverviewAction
import com.sergius.exam.presentation.model.ExamSubjectUi
import com.sergius.exam.presentation.model.getSubjectImage

@Composable
fun CategorySubjects(
    subjects: List<ExamSubjectUi>,
    onAction: (ExamBySubjectOverviewAction) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp)
    ) {
        items(subjects) {
            SubjectOutlinedCard(
                subject = it.subject.title,
                image = it.subject.getSubjectImage(),
                onClick = {
                    it.onClick()
                    onAction(ExamBySubjectOverviewAction.onSubjectClick)
                },
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .fillMaxWidth()
            )
        }
    }
}