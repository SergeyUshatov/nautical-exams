package com.sergius.exam.presentation.simulate_exam_overview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamHistoryUI
import com.sergius.exam.presentation.components.ExamsNavigationBar
import com.sergius.exam.presentation.components.ResultsHistory
import com.sergius.exam.presentation.mappers.toExamHistoryUI
import com.sergius.exam.presentation.simulate_exam_overview.components.SimulateExamCategories
import org.koin.androidx.compose.koinViewModel

@Composable
fun SimulateExamOverviewRoot(
    viewModel: SimulateExamOverviewViewModel = koinViewModel(),
    bottomBar: @Composable () -> Unit,
    onStartClick: (String) -> Unit,
    onOpenResultClick: (String) -> Unit
) {
    val isLoading = viewModel.isLoading.collectAsStateWithLifecycle()

    val categories = viewModel.categories.map {
        ExamCategoryUi(
            category = it,
            selected = it == viewModel.selectedCategory,
            onClick = { viewModel.setCurrentCategory(it) }
        )
    }.toList()

    val historyResults = if (isLoading.value) {
        CircularProgressIndicator()
        emptyList()
    } else {
        viewModel.history.map {
            it.toExamHistoryUI().copy(
                onClick = { onOpenResultClick(it.id) }
            )
        }
    }

    SimulateExamOverview(
        bottomBar = bottomBar,
        categories = categories,
        historyResults = historyResults,
        onAction = { action ->
            when (action) {
                SimulateExamOverviewAction.OnCategoryClick -> viewModel.getExamsHistory()
                SimulateExamOverviewAction.OnStartClick -> onStartClick(viewModel.selectedCategory.name)
                else -> Unit
            }
        },
    )
}

@Composable
fun SimulateExamOverview(
    bottomBar: @Composable () -> Unit,
    categories: List<ExamCategoryUi>,
    historyResults: List<ExamHistoryUI> = emptyList(),
    onAction: (SimulateExamOverviewAction) -> Unit,
) {
    NauticalExamsScaffold(
        bottomBar = bottomBar
    ) { innerPadding ->
        Spacer(modifier = Modifier.padding(vertical = 8.dp))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.padding(vertical = 16.dp))
            Text(text = "Select Category")

            Spacer(modifier = Modifier.padding(vertical = 8.dp))
            SimulateExamCategories(
                categories = categories,
                onAction = onAction,
            )

            Spacer(modifier = Modifier.padding(vertical = 16.dp))
            OutlinedButton(
                modifier = Modifier
                    .fillMaxWidth(),
                onClick = {
                    onAction(SimulateExamOverviewAction.OnStartClick)
                }
            ) {
                Text(text = "Start", color = MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.padding(vertical = 16.dp))
            ResultsHistory(historyResults)
        }
    }
}

@Preview
@Composable
fun SimulateExamPreview() {
    val categories = ExamCategory.entries
        .map {
            val selected = it == ExamCategory.PER
            ExamCategoryUi(category = it, selected = selected)
        }
        .toList()

    var selectedItemIndex = remember { mutableIntStateOf(2) }
    val bottomBar: @Composable () -> Unit = {
        ExamsNavigationBar(
            selectedItemIndex = selectedItemIndex,
            onAction = { }
        )
    }

    val historyResults: List<ExamHistoryUI> = listOf(
        ExamHistoryUI(
            id = "1",
            date = "05 january 2025 12:15",
            correctAnswers = 10,
            totalQuestions = 45,
            status = ExamStatus.Failed,
            onClick = {}
        ),
        ExamHistoryUI(
            id = "2",
            date = "05 january 2025 13:45",
            correctAnswers = 45,
            totalQuestions = 45,
            status = ExamStatus.Passed,
            onClick = {}
        )
    )

    NauticalExamsTheme {
        SimulateExamOverview(
            bottomBar = bottomBar,
            categories = categories,
            historyResults = historyResults,
            onAction = {},
        )
    }
}