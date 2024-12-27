@file:OptIn(ExperimentalMaterial3Api::class)

package com.sergius.exam.presentation.exams_overview

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.ExamOutlinedButton
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.presentation.exams_overview.util.BottomNavigationAction
import com.sergius.exam.presentation.exams_overview.util.ExamOverviewAction
import org.koin.androidx.compose.koinViewModel

@Composable
fun ExamsOverviewScreenRoot(
    viewModel: ExamsOverviewViewModel = koinViewModel(),
    onHomeClick: () -> Unit,
    onTestBySubjectClick: () -> Unit,
    onSimulateTestClick: () -> Unit,
    onStatisticsClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    ExamsOverviewScreen(
        onExamOverviewAction = { action ->
            when (action) {
                ExamOverviewAction.onSyncQuestionsClick -> { viewModel.fetchQuestions() }
                else -> Unit
            }
        },
        onBottomNavAction = { action ->
            when (action) {
                BottomNavigationAction.onHomeClick -> onHomeClick()
                BottomNavigationAction.onTestBySubjectClick -> onTestBySubjectClick()
                BottomNavigationAction.onSimulateTestClick -> onSimulateTestClick()
                BottomNavigationAction.onStatisticsClick -> onStatisticsClick()
                BottomNavigationAction.onSettingsClick -> onSettingsClick()
                else -> Unit
            }
        }
    )
}

@Composable
fun ExamsOverviewScreen(
    onExamOverviewAction: (ExamOverviewAction) -> Unit,
    onBottomNavAction: (BottomNavigationAction) -> Unit
) {
    NauticalExamsScaffold(
        bottomBar = {
            ExamsNavigationBar(onAction = onBottomNavAction)
        }

    ) { padding ->
        Spacer(modifier = Modifier.padding(vertical = 16.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            val context = LocalContext.current
            ExamOutlinedButton(
                text = "Sync Exams",
                imageVector = Icons.Filled.Home,
                contentDescription = "Sync Exams",
                onClick = {
                    onExamOverviewAction(ExamOverviewAction.onSyncQuestionsClick)
                },
                modifier = Modifier
                    .fillMaxWidth()
            )
            Spacer(modifier = Modifier.padding(8.dp))

            ExamOutlinedButton(
                text = "Fetch Subjects by category",
                imageVector = Icons.Filled.Favorite,
                contentDescription = "Fetch Subjects by category",
                onClick = { Toast.makeText(context, "Fetch Subjects by category", Toast.LENGTH_SHORT).show() },
                modifier = Modifier
                    .fillMaxWidth()
            )

            Spacer(modifier = Modifier.padding(8.dp))

            ExamOutlinedButton(
                text = "Statistics",
                imageVector = Icons.Filled.Favorite,
                contentDescription = "Statistics",
                onClick = { Toast.makeText(context, "Statistics", Toast.LENGTH_SHORT).show() },
                modifier = Modifier
                    .fillMaxWidth()
            )
        }
    }
}

@Preview
@Composable
private fun RunOverviewScreenPreview() {
    NauticalExamsTheme {
        ExamsOverviewScreen(
            onBottomNavAction = {},
            onExamOverviewAction = {}
        )
    }
}