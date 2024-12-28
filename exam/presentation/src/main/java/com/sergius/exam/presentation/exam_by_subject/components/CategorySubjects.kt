package com.sergius.exam.presentation.exam_by_subject.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sergius.core.presentation.designsystem.components.SubjectOutlinedCard
import com.sergius.exam.domain.ExamSubjectUi
import com.sergius.exam.presentation.exams_by_subject_overview.ExamBySubjectOverviewAction

@Composable
fun CategorySubjects(
    subjectsWithStats: List<ExamSubjectUi>,
    onAction: (ExamBySubjectOverviewAction) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp)
    ) {
        items(subjectsWithStats) {
            SubjectOutlinedCard(
                subject = it.subjectWithStats.subject,
                correctAnswers = it.subjectWithStats.correctAnswers,
                incorrectAnswers = it.subjectWithStats.incorrectAnswers,
                unansweredQuestions = it.subjectWithStats.unansweredQuestions,
                totalQuestions = it.subjectWithStats.totalQuestions,
                completionPercentage = it.subjectWithStats.completionPercentage,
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