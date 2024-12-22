package com.sergius.exam.presentation.exams_overview

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.ExamOutlinedButton
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.presentation.exams_overview.util.ExamsOverviewAction
import org.koin.androidx.compose.koinViewModel

@Composable
fun TestBySubjectRoot(
    viewModel: TestBySubjectViewModel = koinViewModel(),
    onHomeClick: () -> Unit,
    onTestBySubjectClick: () -> Unit,
    onSimulateTestClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val categories = viewModel.categories.map {
        ExamCategoryUi(
            category = it,
            selected = it == viewModel.selectedCategory,
            onClick = {
                viewModel.setCurrentCategory(it)
                viewModel.fetchCurrentCategorySubjects()
            }
        )
    }
        .toList()

    TestBySubject(
        subjects = viewModel.subjects,
        categories = categories,
        onAction = { action ->
            when (action) {
                ExamsOverviewAction.onHomeClick -> onHomeClick()
                ExamsOverviewAction.onTestBySubjectClick -> onTestBySubjectClick()
                ExamsOverviewAction.onSimulateTestClick -> onSimulateTestClick()
                ExamsOverviewAction.onStatisticsClick -> onStatisticsClick()
                ExamsOverviewAction.onSettingsClick -> onSettingsClick()
                else -> Unit
            }
        })
}

@Composable
fun TestBySubject(
    subjects: List<String>,
    categories: List<ExamCategoryUi>,
    onAction: (ExamsOverviewAction) -> Unit
) {
    NauticalExamsScaffold(bottomBar = {
        ExamsNavigationBar(onAction = onAction)
    }

    ) { innerPadding ->
        val context = LocalContext.current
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

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                items(categories) { item ->

                    OutlinedButton(
                        onClick = { item.onClick() },
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .weight(0.25f),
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

            Spacer(modifier = Modifier.padding(vertical = 16.dp))
            Text(text = "Select Subject")
            Spacer(modifier = Modifier.padding(vertical = 8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(0.6f)
            ) {
                items(subjects) {
                    ExamOutlinedButton(
                        text = it,
                        imageVector = Icons.Filled.Home,
                        contentDescription = it,
                        onClick = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() },
                        modifier = Modifier
                            .padding(vertical = 8.dp)
                            .fillMaxWidth()
                    )
                }
            }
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

    NauticalExamsTheme {
        TestBySubject(
            subjects = ExamSubject.perSubjects().map { it.name },
            categories = categories,
            onAction = {})
    }
}