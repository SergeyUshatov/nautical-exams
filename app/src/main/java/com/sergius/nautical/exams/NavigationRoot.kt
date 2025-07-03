package com.sergius.nautical.exams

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
import com.sergius.auth.presentation.IntroScreenRoot
import com.sergius.exam.presentation.document.DocumentScreenRoot
import com.sergius.exam.presentation.exam_by_subject.ExamBySubjectRoot
import com.sergius.exam.presentation.exam_result.ExamResultRoot
import com.sergius.exam.presentation.exams_by_subject_overview.ExamBySubjectOverviewRoot
import com.sergius.exam.presentation.settings.SettingOverviewRoot
import com.sergius.exam.presentation.simulate_exam.SimulateExamRoot
import com.sergius.exam.presentation.simulate_exam_overview.SimulateExamOverviewRoot

@Composable
fun NavigationRoot(
    navController: NavHostController,
    isLoggedIn: Boolean = false
) {
    val startDestination = if (isLoggedIn) NavScreen.Start.route else NavScreen.Authorize.route
    var selectedItemIndex = remember { mutableIntStateOf(0) }
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        val bottomBar = getBottomBar(navController, selectedItemIndex)

        // add here new routes
        authGraph(navController = navController)
        testBySubjectGraph(navController = navController, bottomBar = bottomBar)
        simulateExam(navController = navController, bottomBar = bottomBar)
        settingsOverview(navController = navController, bottomBar = bottomBar)
        documentScreen(navController = navController)
    }
}

private fun NavGraphBuilder.authGraph(navController: NavHostController) {
    navigation(
        startDestination = NavScreen.Intro.route,
        route = NavScreen.Authorize.route
    ) {
        composable(route = NavScreen.Intro.route) {
            IntroScreenRoot(
                onSignInSuccessful = {
                    navController.navigate(NavScreen.Start.route)
                }
            )
        }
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
                onSubjectClick = { subject, mode ->
                    navController.navigate("${NavScreen.ExamBySubject.route}/$subject/$mode") {
                        popUpTo(NavScreen.ExamBySubjectOverview.route)
                    }
                },
            )
        }

        composable(
            route = "${NavScreen.ExamBySubject.route}/{subject}/{mode}",
            arguments = listOf(
                navArgument("subject") { type = NavType.StringType },
                navArgument("mode") { type = NavType.StringType }
            )
        ) {
            val subject = it.arguments?.getString("subject") ?: ""
            val mode = it.arguments?.getString("mode") ?: ""
            ExamBySubjectRoot(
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
        route = NavScreen.SimulateExamRoot.route
    ) {
        composable(route = NavScreen.SimulateExamOverView.route) {
            SimulateExamOverviewRoot(
                bottomBar = bottomBar,
                onStartClick = {
                    navController.navigate(NavScreen.SimulateExam.route) {
                        popUpTo(NavScreen.SimulateExamOverView.route)
                    }
                },
                onOpenResultClick = { resultId ->
                    navController.navigate("${NavScreen.ExamResult.route}/$resultId")
                }
            )
        }

        composable(route = NavScreen.SimulateExam.route) {
            SimulateExamRoot(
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
                bottomBar = bottomBar,
                onSignOutClick = {
                    navController.navigate(NavScreen.Authorize.route)
                },
                onDeleteAccountClick = {
                    navController.navigate(NavScreen.Authorize.route)
                },
                onPrivacyPolicyClick = { document ->
                    navController.navigate("${NavScreen.DocumentScreen.route}/$document")
                },
                onTermsAndConditionsClick = { document ->
                    navController.navigate("${NavScreen.DocumentScreen.route}/$document")
                },
            )
        }
    }
}

private fun NavGraphBuilder.documentScreen(navController: NavHostController) {
    navigation(
        startDestination = NavScreen.Document.route,
        route = NavScreen.DocumentScreen.route
    ) {
        composable(
            route = "${NavScreen.DocumentScreen.route}/{documentType}",
            arguments = listOf(
                navArgument("documentType") { type = NavType.StringType }
            )
        ) {
            val documentType = it.arguments?.getString("documentType") ?: ""
            DocumentScreenRoot(
                documentType = documentType,
                onBackClick = {
                    navController.navigateUp()
                }
            )
        }
    }
}