package com.sergius.nautical.exams

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.sergius.exam.presentation.components.BottomNavigationAction.onExamBySubjectClick
import com.sergius.exam.presentation.components.BottomNavigationAction.onSettingsClick
import com.sergius.exam.presentation.components.BottomNavigationAction.onSimulateExamClick
import com.sergius.exam.presentation.components.ExamsNavigationBar
import com.sergius.nautical.exams.navigation.ExamBySubjectOverviewNavKey
import com.sergius.nautical.exams.navigation.SettingsOverviewNavKey
import com.sergius.nautical.exams.navigation.SimulateExamOverviewNavKey

fun getBottomBar(
    backStack: NavBackStack<NavKey>,
    selectedItemIndex: MutableIntState
): @Composable () -> Unit = {
    ExamsNavigationBar(
        selectedItemIndex = selectedItemIndex,
        onAction = { action ->
            when (action) {
                onExamBySubjectClick -> backStack.add(ExamBySubjectOverviewNavKey)
                onSimulateExamClick -> backStack.add(SimulateExamOverviewNavKey)
                onSettingsClick -> backStack.add(SettingsOverviewNavKey)
            }
        }
    )
}