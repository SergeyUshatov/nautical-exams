package com.sergius.exam.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sergius.core.domain.exam.ExamResultId
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.presentation.exams_overview.ExamsNavigationBar
import com.sergius.exam.presentation.exams_overview.util.BottomNavigationAction
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingOverviewRoot(
    viewmodel: SettingsViewModel = koinViewModel(),
    selectedItemIndex: Int,
    onHomeClick: () -> Unit,
    onExamBySubjectClick: () -> Unit,
    onSimulateExamClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onGetResultClick: (ExamResultId) -> Unit
) {
    // todo fo instance/ to remove in the future
    val resultId = "677a7acbe054455382518530"
    SettingOverview(
        selectedItemIndex = selectedItemIndex,
        onAction = { action ->
            when (action) {
                SettingOverviewAction.OnSyncQuestionsClick -> viewmodel.syncQuestions()
                SettingOverviewAction.OnGetExamResultClick -> {
                    onGetResultClick(resultId)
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
fun SettingOverview(
    selectedItemIndex: Int,
    onAction: (SettingOverviewAction) -> Unit,
    onNavAction: (BottomNavigationAction) -> Unit
) {
    NauticalExamsScaffold(
        bottomBar = {
        ExamsNavigationBar(
            selectedItemIndex = selectedItemIndex,
            onAction = onNavAction
        )
    }
    ) { innerPadding ->
        Column (
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            OutlinedButton(
                onClick = { onAction(SettingOverviewAction.OnSyncQuestionsClick) }
            ) {
                Text(
                    text = "Sync Questions",
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.padding(vertical = 16.dp))

            OutlinedButton(
                onClick = { onAction(SettingOverviewAction.OnGetExamResultClick) }
            ) {
                Text(
                    text = "Get Result",
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview
@Composable
fun SettingOverviewPreview() {
    NauticalExamsTheme {
        SettingOverview(
            selectedItemIndex = 3,
            onAction = {},
            onNavAction = {}
        )
    }
}