package com.sergius.exam.presentation.simulate_exam_overview

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.presentation.exams_overview.ExamsNavigationBar
import com.sergius.exam.presentation.exams_overview.util.BottomNavigationAction
import com.sergius.exam.presentation.simulate_exam_overview.components.SimulateExamCategories
import org.koin.androidx.compose.koinViewModel

@Composable
fun SimulateExamOverviewRoot(
    viewModel: SimulateExamOverviewViewModel = koinViewModel(),
    selectedItemIndex: Int,
    onHomeClick: () -> Unit,
    onExamBySubjectClick: () -> Unit,
    onSimulateExamClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onStartClick: (String) -> Unit
) {
    val categories = viewModel.categories.map {
        ExamCategoryUi(
            category = it,
            selected = it == viewModel.selectedCategory,
            onClick = { viewModel.setCurrentCategory(it) }
        )
    }.toList()

    val context = LocalContext.current

    SimulateExamOverview(
        selectedItemIndex = selectedItemIndex,
        categories = categories,
        onAction = { action ->
            when (action) {
                SimulateExamOverviewAction.OnCategoryClick -> {
                    Toast.makeText(context, "Category ${viewModel.selectedCategory.name}", Toast.LENGTH_SHORT).show()
                }
                SimulateExamOverviewAction.OnStartClick -> {
                    Toast.makeText(context, "Started ${viewModel.selectedCategory.name}", Toast.LENGTH_SHORT).show()
                    onStartClick(viewModel.selectedCategory.name)
                }
                else -> Unit
            }
        },
        onNavAction = { action ->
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
fun SimulateExamOverview(
    selectedItemIndex: Int,
    categories: List<ExamCategoryUi>,
    onAction: (SimulateExamOverviewAction) -> Unit,
    onNavAction: (BottomNavigationAction) -> Unit
) {
    NauticalExamsScaffold(
        bottomBar = {
            ExamsNavigationBar(
                selectedItemIndex = selectedItemIndex,
                onAction = onNavAction
            )
        }) { innerPadding ->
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
            SimulateExamCategories(
                categories = categories,
                onAction = onAction,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.padding(vertical = 48.dp))
            OutlinedButton(
                onClick = {
                    onAction(SimulateExamOverviewAction.OnStartClick)
                }
            ) {
                Text(text = "Start", color = MaterialTheme.colorScheme.primary)
            }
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

    NauticalExamsTheme {
        SimulateExamOverview(
            selectedItemIndex = 2,
            categories = categories,
            onAction = {},
            onNavAction = {}
        )
    }
}