package com.sergius.nautical_exams

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.navigation.NavHostController
import com.sergius.exam.presentation.components.ExamsNavigationBar
import com.sergius.exam.presentation.components.BottomNavigationAction.onExamBySubjectClick
import com.sergius.exam.presentation.components.BottomNavigationAction.onSettingsClick
import com.sergius.exam.presentation.components.BottomNavigationAction.onSimulateExamClick
import com.sergius.nautical_exams.NavScreen.SettingsOverview

fun getBottomBar(
    navController: NavHostController, selectedItemIndex: MutableIntState
): @Composable () -> Unit = {
    ExamsNavigationBar(selectedItemIndex = selectedItemIndex, onAction = { action ->
        when (action) {

            onExamBySubjectClick -> {
                navigateTo(
                    navController = navController,
                    destination = NavScreen.ExamBySubjectOverview.route,
                    popUpTo = NavScreen.Start.route,
                )
            }

            onSimulateExamClick -> {
                navigateTo(
                    navController = navController,
                    destination = NavScreen.SimulateExamOverView.route,
                    popUpTo = NavScreen.ExamBySubjectOverview.route,
                )
            }

            onSettingsClick -> {
                navigateTo(
                    navController = navController,
                    destination = SettingsOverview.route,
                    popUpTo = NavScreen.ExamBySubjectOverview.route,
                )
            }

            else -> Unit
        }
    })
}

fun navigateTo(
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