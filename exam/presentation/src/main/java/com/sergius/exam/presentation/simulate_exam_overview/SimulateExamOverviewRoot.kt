package com.sergius.exam.presentation.simulate_exam_overview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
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
import com.sergius.exam.presentation.components.CategoryTitle
import com.sergius.exam.presentation.components.ExamsNavigationBar
import com.sergius.exam.presentation.components.ResultsHistory
import com.sergius.exam.presentation.components.StartExamButton
import com.sergius.exam.presentation.mappers.toExamHistoryUI
import org.koin.androidx.compose.koinViewModel

@Composable
fun SimulateExamOverviewRoot(
    viewModel: SimulateExamOverviewViewModel = koinViewModel(),
    bottomBar: @Composable () -> Unit,
    onStartClick: (String) -> Unit,
    onOpenResultClick: (String) -> Unit
) {
    val isLoading = viewModel.isLoading.collectAsStateWithLifecycle()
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
        category = viewModel.getCategoryUi(),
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
    category: ExamCategoryUi,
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
            CategoryTitle(
                text = category.category.name,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            StartExamButton(onClick = {
                onAction(SimulateExamOverviewAction.OnStartClick)
            })

            ResultsHistory(historyResults)
        }
    }
}

@Preview
@Composable
fun SimulateExamPreview() {
    val category = ExamCategoryUi(
        category = ExamCategory.PER,
        selected = true
    )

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
            category = category,
            historyResults = historyResults,
            onAction = {},
        )
    }
}