package com.sergius.exam.presentation.exams_by_subject_overview

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamSubModeUi
import com.sergius.exam.domain.ExamSubjectUi
import com.sergius.exam.presentation.exam_by_subject.components.CategorySubjects
import com.sergius.exam.presentation.exam_by_subject.components.ExamCategories
import com.sergius.exam.presentation.exam_by_subject.components.ExamSubModes
import com.sergius.exam.presentation.exams_overview.ExamsNavigationBar
import com.sergius.exam.presentation.exams_overview.util.BottomNavigationAction
import org.koin.androidx.compose.koinViewModel

@Composable
fun TestBySubjectRoot(
    viewModel: ExamsBySubjectOverviewViewModel = koinViewModel(),
    onHomeClick: () -> Unit,
    onTestBySubjectClick: () -> Unit,
    onSimulateTestClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSubjectClick: (String, String) -> Unit
) {
    val categories = viewModel.getCategories().map {
        ExamCategoryUi(
            category = it,
            selected = it == viewModel.selectedCategory,
            onClick = { viewModel.setCurrentCategory(it) }
        )
    }.toList()

    val context = LocalContext.current
    val subModes = ExamSubMode.entries.map {
        ExamSubModeUi(
            mode = it,
            selected = it == viewModel.selectedSubMode,
            onClick = { viewModel.setCurrentSubMode(it) }
        )
    }

    val subjects = viewModel.subjectsStats.map {
        ExamSubjectUi(
            subjectWithStats = it,
            onClick = { viewModel.setSelectedSubject(it.subject) }
        )
    }

    TestBySubject(
        subjects = subjects,
        categories = categories,
        subModes = subModes,
        onAction = { action ->
            when (action) {
                ExamBySubjectOverviewAction.onSubjectClick -> onSubjectClick(viewModel.chosenSubject, viewModel.selectedSubMode.name)
                ExamBySubjectOverviewAction.onCategoryClick -> viewModel.fetchCurrentCategorySubjects()
                ExamBySubjectOverviewAction.onSubModeClick -> {
                    Toast.makeText(context, viewModel.selectedSubMode.mode, Toast.LENGTH_SHORT).show()
                }
                else -> Unit
            }
        },
        onNavAction = { action ->
            when (action) {
                BottomNavigationAction.onHomeClick -> onHomeClick()
                BottomNavigationAction.onTestBySubjectClick -> onTestBySubjectClick()
                BottomNavigationAction.onSimulateTestClick -> onSimulateTestClick()
                BottomNavigationAction.onSettingsClick -> onSettingsClick()
                else -> Unit
            }
        })
}

@Composable
fun TestBySubject(
    subjects: List<ExamSubjectUi>,
    categories: List<ExamCategoryUi>,
    subModes: List<ExamSubModeUi>,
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
            CategorySubjects(
                subjectsWithStats = subjects,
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
        ExamSubjectUi(
            subjectWithStats = SubjectWithStatistics(
                id = "",
                subject = it.title,
                totalQuestions = 12,
                correctAnswers = 5,
                incorrectAnswers = 7,
                unansweredQuestions = 2,
                completionPercentage = 40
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

    NauticalExamsTheme {
        TestBySubject(
            subjects = subjects,
            categories = categories,
            subModes = subModes,
            onNavAction = {},
            onAction = {}
        )
    }
}