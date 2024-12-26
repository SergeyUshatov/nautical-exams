package com.sergius.exam.presentation.exams_by_subject_overview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.ExamOutlinedButton
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamSubjectUi
import com.sergius.exam.presentation.exams_overview.ExamsNavigationBar
import com.sergius.exam.presentation.exams_overview.util.BottomNavigationAction
import org.koin.androidx.compose.koinViewModel

@Composable
fun TestBySubjectRoot(
    viewModel: ExamsBySubjectOverviewViewModel = koinViewModel(),
    onHomeClick: () -> Unit,
    onTestBySubjectClick: () -> Unit,
    onSimulateTestClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSubjectClick: (String) -> Unit
) {
    val categories = viewModel.getCategories().map {
        ExamCategoryUi(
            category = it,
            selected = it == viewModel.selectedCategory,
            onClick = { viewModel.setCurrentCategory(it) }
        )
    }.toList()

    val subjects = viewModel.subjects.map {
        ExamSubjectUi(
            subject = it,
            onClick = { viewModel.setSelectedSubject(it) }
        )
    }

    TestBySubject(
        subjects = subjects,
        categories = categories,
        onAction = { action ->
            when (action) {
                ExamBySubjectOverviewAction.onSubjectClick -> onSubjectClick(viewModel.chosenSubject)
                ExamBySubjectOverviewAction.onCategoryClick -> viewModel.fetchCurrentCategorySubjects()
                else -> Unit
            }
        },
        onNavAction = { action ->
            when (action) {
                BottomNavigationAction.onHomeClick -> onHomeClick()
                BottomNavigationAction.onTestBySubjectClick -> onTestBySubjectClick()
                BottomNavigationAction.onSimulateTestClick -> onSimulateTestClick()
                BottomNavigationAction.onStatisticsClick -> onStatisticsClick()
                BottomNavigationAction.onSettingsClick -> onSettingsClick()
                else -> Unit
            }
        })
}

@Composable
fun TestBySubject(
    subjects: List<ExamSubjectUi>,
    categories: List<ExamCategoryUi>,
    onAction: (ExamBySubjectOverviewAction) -> Unit,
    onNavAction: (BottomNavigationAction) -> Unit
) {
    NauticalExamsScaffold(bottomBar = {
        ExamsNavigationBar(onAction = onNavAction)
    }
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
                onAction = onAction,
                modifier = Modifier.weight(0.25f)
            )
            Spacer(modifier = Modifier.padding(vertical = 8.dp))

            Text(text = "Select Subject")
            Spacer(modifier = Modifier.padding(vertical = 8.dp))

            CategorySubjects(
                subjects = subjects,
                onAction = onAction,
                modifier = Modifier.weight(0.25f)
            )
            Spacer(modifier = Modifier.padding(vertical = 16.dp))
        }
    }
}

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
            ExamOutlinedButton(
                text = it.subject,
                imageVector = Icons.Filled.Home,
                contentDescription = it.subject,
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

@Composable
fun ExamCategories(
    categories: List<ExamCategoryUi>,
    onAction: (ExamBySubjectOverviewAction) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        items(categories) { item ->
            OutlinedButton(
                onClick = {
                    item.onClick()
                    onAction(ExamBySubjectOverviewAction.onCategoryClick)
                },
                modifier = modifier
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
        ExamSubjectUi(
            subject = it.name,
            onClick = { }
        )
    }

    NauticalExamsTheme {
        TestBySubject(
            subjects = subjects,
            categories = categories,
            onNavAction = {},
            onAction = {}
        )
    }
}