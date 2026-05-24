package com.sergius.nautical.exams

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.sergius.exam.presentation.components.ExamsRailNavigationBar
import com.sergius.exam.presentation.components.NavigationAction.onExamBySubjectClick
import com.sergius.exam.presentation.components.NavigationAction.onSettingsClick
import com.sergius.exam.presentation.components.NavigationAction.onSimulateExamClick
import com.sergius.nautical.exams.navigation.ExamBySubjectOverviewNavKey
import com.sergius.nautical.exams.navigation.SettingsOverviewNavKey
import com.sergius.nautical.exams.navigation.SimulateExamOverviewNavKey

fun getNavigationRail(
    backStack: NavBackStack<NavKey>,
    selectedItemIndex: MutableIntState
): @Composable () -> Unit = {
    ExamsRailNavigationBar(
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