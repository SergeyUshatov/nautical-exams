package com.sergius.nautical_exams

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.sergius.exam.presentation.exams_overview.ExamsOverviewScreenRoot
import com.sergius.exam.presentation.exams_overview.TestBySubjectRoot

@Composable
fun NavigationRoot(
    navController: NavHostController,
    isLoggedIn: Boolean = true
) {
    val startDestination = NavScreen.Start.route
//        if (isLoggedIn) NavScreen.ExamsOverview.route else NavScreen.ExamsOverview.route
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // add here new routes
        mainOverView(navController)
        testBySubject(navController)
    }
}

private fun NavGraphBuilder.mainOverView(navController: NavHostController) {
    navigation(
        startDestination = NavScreen.ExamsOverview.route,
        route = NavScreen.Start.route
    ) {
        composable(route = NavScreen.ExamsOverview.route) {
            ExamsOverviewScreenRoot(
                onHomeClick = { },
                onTestBySubjectClick = {
                    navController.navigate(NavScreen.TestBySubject.route) {
                        popUpTo(NavScreen.ExamsOverview.route) {
                            inclusive = true
                            saveState = true
                        }
                        restoreState = true
                    }
                },
                onSimulateTestClick = { navController.navigate(NavScreen.SimulateTest.route) },
                onStatisticsClick = { navController.navigate(NavScreen.StatisticsOverview.route) },
                onSettingsClick = { navController.navigate(NavScreen.StatisticsOverview.route) },
            )
        }
    }
}

private fun NavGraphBuilder.testBySubject(navController: NavHostController) {
    navigation(
        startDestination = NavScreen.TestBySubjectOverview.route,
        route = NavScreen.TestBySubject.route
    ) {
        composable(route = NavScreen.TestBySubjectOverview.route) {
            TestBySubjectRoot(
                onHomeClick = {
                    navController.navigate(NavScreen.ExamsOverview.route) {
                        popUpTo(NavScreen.ExamsOverview.route) {
                            inclusive = true
                            saveState = true
                        }
                        restoreState = true
                    }
                },
                onTestBySubjectClick = { },
                onSimulateTestClick = { },
                onStatisticsClick = { },
                onSettingsClick = {  },
            )
        }
    }
}