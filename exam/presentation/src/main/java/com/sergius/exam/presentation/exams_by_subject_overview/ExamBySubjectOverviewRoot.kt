package com.sergius.exam.presentation.exams_by_subject_overview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergius.core.domain.exam.CategoryId
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamModeId
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.SubjectId
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamSubModeUi
import com.sergius.exam.domain.ExamSubjectStatisticsUi
import com.sergius.exam.presentation.components.CategorySubjectsStatistics
import com.sergius.exam.presentation.components.ExamCategories
import com.sergius.exam.presentation.components.ExamSubModes
import com.sergius.exam.presentation.components.ExamsNavigationBar
import org.koin.androidx.compose.koinViewModel



@Composable
fun ExamBySubjectOverviewRoot(
    viewModel: ExamsBySubjectOverviewViewModel = koinViewModel(),
    bottomBar: @Composable () -> Unit,
    onSubjectClick: (CategoryId, SubjectId, ExamModeId) -> Unit
) {
    val categories = viewModel.getCategoriesUi()
    val subModes = viewModel.getSubModes()
//    val subjects = viewModel.getSubjects()

    val isLoading = viewModel.isLoading.collectAsStateWithLifecycle()
    val subjectStatistics = if (isLoading.value) {
        CircularProgressIndicator()
        emptyList()
    } else {
        viewModel.getStatistics()
    }

    ExamBySubjectOverview(
        bottomBar = bottomBar,
        subjectsWithStats = subjectStatistics,
        categories = categories,
        subModes = subModes,
        onAction = { action ->
            when (action) {
                ExamBySubjectOverviewAction.onSubjectClick -> onSubjectClick(
                    viewModel.selectedCategory.name,
                    viewModel.chosenSubject,
                    viewModel.selectedSubMode.name
                )
                ExamBySubjectOverviewAction.onCategoryClick -> viewModel.fetchCurrentCategorySubjects()
                else -> Unit
            }
        },
    )
}

@Composable
fun ExamBySubjectOverview(
    bottomBar: @Composable () -> Unit,
    subjectsWithStats: List<ExamSubjectStatisticsUi>,
    categories: List<ExamCategoryUi>,
    subModes: List<ExamSubModeUi>,
    onAction: (ExamBySubjectOverviewAction) -> Unit,
) {
    NauticalExamsScaffold(bottomBar = bottomBar
    ) { innerPadding ->
        Spacer(modifier = Modifier.padding(vertical = 8.dp))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.padding(vertical = 16.dp))
            Text(text = "Select Category")

            Spacer(modifier = Modifier.padding(vertical = 8.dp))
            ExamCategories(
                categories = categories,
                onCategoryClick = {
                    onAction(ExamBySubjectOverviewAction.onCategoryClick)
                },
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.padding(vertical = 8.dp))
            ExamSubModes(
                subModes = subModes,
                onAction = onAction,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.padding(vertical = 8.dp))
            Text(text = "Select Subject")

            Spacer(modifier = Modifier.padding(vertical = 8.dp))
            CategorySubjectsStatistics(
                subjects = subjectsWithStats,
                onAction = onAction,
                modifier = Modifier.weight(0.25f)
            )
            Spacer(modifier = Modifier.padding(vertical = 16.dp))
        }
    }
}

@Preview
@Composable
private fun RunOverviewScreenPreview() {
    val categories = ExamCategory.entries
        .map {
            val selected = it == ExamCategory.PER
            ExamCategoryUi(category = it, selected = selected)
        }
        .toList()

    val subjects = ExamSubject.perSubjects().map {
        ExamSubjectStatisticsUi(
            subjectWithStats = SubjectWithStatistics(
                id = "1",
                subject = it,
                totalQuestions = 10,
                correctAnswers = 5,
                incorrectAnswers = 5,
                unansweredQuestions = 5
            ),
            onClick = { }
        )
    }

    val subModes = ExamSubMode.entries.map {
        ExamSubModeUi(
            mode = it,
            selected = it == ExamSubMode.ALL_QUESTIONS,
            onClick = { }
        )
    }

    var selectedItemIndex = remember { mutableIntStateOf(1) }
    val bottomBar: @Composable () -> Unit = {
        ExamsNavigationBar(
            selectedItemIndex = selectedItemIndex,
            onAction = { }
        )
    }

    NauticalExamsTheme {
        ExamBySubjectOverview(
            bottomBar = bottomBar,
            subjectsWithStats = subjects,
            categories = categories,
            subModes = subModes,
            onAction = {}
        )
    }
}