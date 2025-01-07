package com.sergius.nautical_exams

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.sergius.exam.presentation.exam_by_subject.ExamBySubjectRoot
import com.sergius.exam.presentation.exam_result.ExamResultRoot
import com.sergius.exam.presentation.exams_by_subject_overview.ExamBySubjectOverviewRoot
import com.sergius.exam.presentation.settings.SettingOverviewRoot
import com.sergius.exam.presentation.simulate_exam.SimulateExamRoot
import com.sergius.exam.presentation.simulate_exam_overview.SimulateExamOverviewRoot

@Composable
fun NavigationRoot(
    navController: NavHostController,
    isLoggedIn: Boolean = true
) {
    val startDestination = NavScreen.Start.route
    var selectedItemIndex = remember { mutableIntStateOf(0) }
//        if (isLoggedIn) NavScreen.ExamsOverview.route else NavScreen.ExamsOverview.route
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        val bottomBar = getBottomBar(navController, selectedItemIndex)

        // add here new routes
        testBySubjectGraph(navController = navController, bottomBar = bottomBar)
        simulateExam(navController = navController, bottomBar = bottomBar)
        settingsOverview(navController = navController, bottomBar = bottomBar)
    }
}

private fun NavGraphBuilder.testBySubjectGraph(navController: NavHostController, bottomBar: @Composable () -> Unit) {
    navigation(
        startDestination = NavScreen.ExamBySubjectOverview.route,
        route = NavScreen.Start.route
    ) {
        composable(route = NavScreen.ExamBySubjectOverview.route) {
            ExamBySubjectOverviewRoot(
                bottomBar = bottomBar,
                onSubjectClick = { category, subject, mode ->
                    navController.navigate("${NavScreen.ExamBySubject.route}/$category/$subject/$mode") {
                        popUpTo(NavScreen.ExamBySubjectOverview.route)
                    }
                },
            )
        }

        composable(
            route = "${NavScreen.ExamBySubject.route}/{category}/{subject}/{mode}",
            arguments = listOf(
                navArgument("category") { type = NavType.StringType },
                navArgument("subject") { type = NavType.StringType },
                navArgument("mode") { type = NavType.StringType }
            )
        ) {
            val category = it.arguments?.getString("category") ?: ""
            val subject = it.arguments?.getString("subject") ?: ""
            val mode = it.arguments?.getString("mode") ?: ""
            ExamBySubjectRoot(
                category = category,
                subject = subject,
                mode = mode,
                onCompleteExamClick = {
                    navController.navigate(NavScreen.ExamBySubjectOverview.route)
                }
            )
        }
    }
}

private fun NavGraphBuilder.simulateExam(navController: NavHostController, bottomBar: @Composable () -> Unit) {
    navigation(
        startDestination = NavScreen.SimulateExamOverView.route,
        route = NavScreen.SimulateExam.route
    ) {
        composable(route = NavScreen.SimulateExamOverView.route) {
            SimulateExamOverviewRoot(
                bottomBar = bottomBar,
                onStartClick = { category ->
                    navController.navigate("${NavScreen.SimulateExam.route}/$category") {
                        popUpTo(NavScreen.SimulateExamOverView.route)
                    }
                },
                onOpenResultClick = { resultId ->
                    navController.navigate("${NavScreen.ExamResult.route}/$resultId")
                }
            )
        }

        composable(
            route = "${NavScreen.SimulateExam.route}/{category}",
            arguments = listOf(
                navArgument("category") { type = NavType.StringType }
            )
        ) {
            val category = it.arguments?.getString("category") ?: ""
            SimulateExamRoot(
                category = category,
                onCompleteExamClick = { resultId ->
                    navController.navigate("${NavScreen.ExamResult.route}/$resultId")
                }
            )
        }

        composable(
            route = "${NavScreen.ExamResult.route}/{resultId}",
            arguments = listOf(
                navArgument("resultId") { type = NavType.StringType }
            )
        ) {
            val resultId = it.arguments?.getString("resultId") ?: ""
            ExamResultRoot(
                resultId = resultId,
                onBackClick = {
                    navController.navigate(NavScreen.SimulateExamOverView.route)
                }
            )
        }
    }
}

private fun NavGraphBuilder.settingsOverview(navController: NavHostController, bottomBar: @Composable () -> Unit) {
    navigation(
        startDestination = NavScreen.SettingsOverview.route,
        route = NavScreen.Settings.route
    ) {
        composable(route = NavScreen.SettingsOverview.route) {
            SettingOverviewRoot(
                bottomBar = bottomBar
            )
        }
    }
}