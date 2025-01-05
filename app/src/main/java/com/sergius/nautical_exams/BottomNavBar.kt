package com.sergius.nautical_exams

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.navigation.NavHostController
import com.sergius.exam.presentation.exams_overview.ExamsNavigationBar
import com.sergius.exam.presentation.exams_overview.util.BottomNavigationAction.onExamBySubjectClick
import com.sergius.exam.presentation.exams_overview.util.BottomNavigationAction.onHomeClick
import com.sergius.exam.presentation.exams_overview.util.BottomNavigationAction.onSettingsClick
import com.sergius.exam.presentation.exams_overview.util.BottomNavigationAction.onSimulateExamClick
import com.sergius.nautical_exams.NavScreen.ExamBySubject
import com.sergius.nautical_exams.NavScreen.ExamsOverview
import com.sergius.nautical_exams.NavScreen.SettingsOverview
import com.sergius.nautical_exams.NavScreen.SimulateExam

fun getBottomBar(
    navController: NavHostController, selectedItemIndex: MutableIntState
): @Composable () -> Unit = {
    ExamsNavigationBar(selectedItemIndex = selectedItemIndex, onAction = { action ->
        when (action) {
            onHomeClick -> {
                navigateTo(
                    navController = navController,
                    destination = ExamsOverview.route,
                    popUpTo = ExamsOverview.route,
                )
            }

            onExamBySubjectClick -> {
                navigateTo(
                    navController = navController,
                    destination = ExamBySubject.route,
                    popUpTo = ExamsOverview.route,
                )
            }

            onSimulateExamClick -> {
                navigateTo(
                    navController = navController,
                    destination = SimulateExam.route,
                    popUpTo = ExamsOverview.route,
                )
            }

            onSettingsClick -> {
                navigateTo(
                    navController = navController,
                    destination = SettingsOverview.route,
                    popUpTo = ExamsOverview.route,
                )
            }

            else -> Unit
        }
    })
}

private fun navigateTo(
    navController: NavHostController,
    destination: String,
    popUpTo: String,
) {
    navController.navigate(destination) {
        this.popUpTo(popUpTo) {
            inclusive = true
            saveState = true
        }
        restoreState = true
    }
}