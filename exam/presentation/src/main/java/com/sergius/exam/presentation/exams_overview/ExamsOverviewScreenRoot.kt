@file:OptIn(ExperimentalMaterial3Api::class)

package com.sergius.exam.presentation.exams_overview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamSubjectStatisticsUi
import com.sergius.exam.presentation.components.CategorySubjectsStatistics
import com.sergius.exam.presentation.components.ExamCategories
import com.sergius.exam.presentation.exams_overview.util.BottomNavigationAction
import com.sergius.exam.presentation.exams_overview.util.ExamOverviewAction
import org.koin.androidx.compose.koinViewModel

@Composable
fun ExamsOverviewScreenRoot(
    viewModel: ExamsOverviewViewModel = koinViewModel(),
    selectedItemIndex: Int,
    onHomeClick: () -> Unit,
    onExamBySubjectClick: () -> Unit,
    onSimulateExamClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val isLoading = viewModel.isLoading.collectAsStateWithLifecycle()
    val subjectStatistics = if (isLoading.value) {
        CircularProgressIndicator()
        emptyList()
    } else {
         viewModel.getStatistics()
    }
    ExamsOverviewScreen(
            selectedItemIndex = selectedItemIndex,
            categories = viewModel.getCategoriesUi(),
            subjectStatistics = subjectStatistics,
            onAction = { action ->
                when (action) {
                    ExamOverviewAction.onSyncQuestionsClick -> {
                        viewModel.fetchQuestions()
                    }

                else -> Unit
            }
        },
        onBottomNavAction = { action ->
            when (action) {
                BottomNavigationAction.onHomeClick -> onHomeClick()
                BottomNavigationAction.onExamBySubjectClick -> onExamBySubjectClick()
                BottomNavigationAction.onSimulateExamClick -> onSimulateExamClick()
                BottomNavigationAction.onSettingsClick -> onSettingsClick()
                else -> Unit
            }
        }
    )
}

@Composable
fun ExamsOverviewScreen(
    selectedItemIndex: Int,
    categories: List<ExamCategoryUi>,
    subjectStatistics: List<ExamSubjectStatisticsUi>,
    onAction: (ExamOverviewAction) -> Unit,
    onBottomNavAction: (BottomNavigationAction) -> Unit
) {
    NauticalExamsScaffold(
        bottomBar = {
            ExamsNavigationBar(
                selectedItemIndex = selectedItemIndex,
                onAction = onBottomNavAction)
        }

    ) { innerPadding ->
        Spacer(modifier = Modifier.padding(vertical = 16.dp))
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
                    onAction(ExamOverviewAction.onCategoryClick)
                },
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.padding(vertical = 8.dp))
            CategorySubjectsStatistics(
                subjects = subjectStatistics,
                modifier = Modifier.weight(0.25f)
            )
            Spacer(modifier = Modifier.padding(vertical = 16.dp))

//            ExamOutlinedButton(
//                text = "Sync Exams",
//                imageVector = Icons.Filled.Home,
//                contentDescription = "Sync Exams",
//                onClick = {
//                    onExamOverviewAction(ExamOverviewAction.onSyncQuestionsClick)
//                },
//                modifier = Modifier
//                    .fillMaxWidth()
//            )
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

    val subjectsStats = ExamSubject.entries.map {
        ExamSubjectStatisticsUi(
            subjectWithStats = SubjectWithStatistics(
                id = "",
                subject = it.title,
                totalQuestions = 12,
                correctAnswers = 5,
                incorrectAnswers = 7,
                unansweredQuestions = 2,
                completionPercentage = 40
            ),
        )
    }

    NauticalExamsTheme {
        ExamsOverviewScreen(
            selectedItemIndex = 0,
            categories = categories,
            subjectStatistics = subjectsStats,
            onAction = {},
            onBottomNavAction = {},
        )
    }
}