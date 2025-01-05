package com.sergius.nautical_exams

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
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
import com.sergius.exam.presentation.exams_overview.ExamsOverviewScreenRoot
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
        // add here new routes
        mainOverView(navController = navController, selectedItemIndex = selectedItemIndex)
        testBySubjectGraph(navController = navController, selectedItemIndex = selectedItemIndex)
        simulateExam(navController = navController, selectedItemIndex = selectedItemIndex)
        settingsOverview(navController = navController, selectedItemIndex = selectedItemIndex)
    }
}

private fun NavGraphBuilder.mainOverView(navController: NavHostController, selectedItemIndex: MutableIntState) {
    navigation(
        startDestination = NavScreen.ExamsOverview.route,
        route = NavScreen.Start.route
    ) {
        composable(route = NavScreen.ExamsOverview.route) {
            ExamsOverviewScreenRoot(
                selectedItemIndex = selectedItemIndex.intValue,
                onHomeClick = {
                    selectedItemIndex.intValue = 0
                },
                onExamBySubjectClick = {
                    selectedItemIndex.intValue = 1
                    navController.navigate(NavScreen.ExamBySubject.route) {
                        this.popUpTo(NavScreen.ExamsOverview.route) {
                            inclusive = true
                            saveState = true
                        }
                        restoreState = true
                    }
                },
                onSimulateExamClick = {
                    selectedItemIndex.intValue = 2
                    navController.navigate(NavScreen.SimulateExam.route) {
                        this.popUpTo(NavScreen.ExamsOverview.route) {
                            inclusive = true
                            saveState = true
                        }
                        restoreState = true
                    }
                },
                onSettingsClick = {
                    selectedItemIndex.intValue = 3
                    navController.navigate(NavScreen.SettingsOverview.route) {
                        this.popUpTo(NavScreen.ExamsOverview.route) {
                            inclusive = true
                            saveState = true
                        }
                        restoreState = true
                    }
                },
            )
        }
    }
}

private fun NavGraphBuilder.testBySubjectGraph(navController: NavHostController, selectedItemIndex: MutableIntState) {
    navigation(
        startDestination = NavScreen.ExamBySubjectOverview.route,
        route = NavScreen.ExamBySubject.route
    ) {
        composable(route = NavScreen.ExamBySubjectOverview.route) {
            ExamBySubjectOverviewRoot(
                selectedItemIndex = selectedItemIndex.intValue,
                onHomeClick = {
                    selectedItemIndex.intValue = 0
                    navController.navigate(NavScreen.ExamsOverview.route) {
                        this.popUpTo(NavScreen.ExamsOverview.route) {
                            inclusive = true
                            saveState = true
                        }
                        restoreState = true
                    }

                },
                onExamBySubjectClick = {
                    selectedItemIndex.intValue = 1
                },
                onSimulateExamClick = {
                    selectedItemIndex.intValue = 2
                    navController.navigate(NavScreen.SimulateExam.route) {
                        this.popUpTo(NavScreen.ExamsOverview.route) {
                            inclusive = true
                            saveState = true
                        }
                        restoreState = true
                    }

                },
                onSettingsClick = {
                    selectedItemIndex.intValue = 3
                    navController.navigate(NavScreen.SettingsOverview.route) {
                        this.popUpTo(NavScreen.ExamsOverview.route) {
                            inclusive = true
                            saveState = true
                        }
                        restoreState = true
                    }
                },
                onSubjectClick = { category, subject, mode ->
                    navController.navigate("${NavScreen.ExamBySubject.route}/$category/$subject/$mode") {
                        popUpTo(NavScreen.ExamsOverview.route)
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

private fun NavGraphBuilder.simulateExam(navController: NavHostController, selectedItemIndex: MutableIntState) {
    navigation(
        startDestination = NavScreen.SimulateExamOverView.route,
        route = NavScreen.SimulateExam.route
    ) {
        composable(route = NavScreen.SimulateExamOverView.route) {
            SimulateExamOverviewRoot(
                selectedItemIndex = selectedItemIndex.intValue,
                onHomeClick = {
                    selectedItemIndex.intValue = 0
                    navController.navigate(NavScreen.ExamsOverview.route) {
                        this.popUpTo(NavScreen.ExamsOverview.route) {
                            inclusive = true
                            saveState = true
                        }
                        restoreState = true
                    }
                },
                onExamBySubjectClick = {
                    selectedItemIndex.intValue = 1
                    navController.navigate(NavScreen.ExamBySubjectOverview.route) {
                        this.popUpTo(NavScreen.ExamsOverview.route) {
                            inclusive = true
                            saveState = true
                        }
                        restoreState = true
                    }
                },
                onSimulateExamClick = {
                    selectedItemIndex.intValue = 2
                },
                onSettingsClick = {
                    selectedItemIndex.intValue = 3
                    navController.navigate(NavScreen.SettingsOverview.route) {
                        this.popUpTo(NavScreen.ExamsOverview.route) {
                            inclusive = true
                            saveState = true
                        }
                        restoreState = true
                    }
                },
                onStartClick = { category ->
                    navController.navigate("${NavScreen.SimulateExam.route}/$category") {
                        popUpTo(NavScreen.ExamsOverview.route)
                    }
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

private fun NavGraphBuilder.settingsOverview(navController: NavHostController, selectedItemIndex: MutableIntState) {
    navigation(
        startDestination = NavScreen.SettingsOverview.route,
        route = NavScreen.Settings.route
    ) {
        composable(route = NavScreen.SettingsOverview.route) {
            SettingOverviewRoot(
                selectedItemIndex = selectedItemIndex.intValue,
                onHomeClick = {
                    selectedItemIndex.intValue = 0
                    navController.navigate(NavScreen.ExamsOverview.route) {
                        this.popUpTo(NavScreen.ExamsOverview.route) {
                            inclusive = true
                            saveState = true
                        }
                        restoreState = true
                    }
                },
                onExamBySubjectClick = {
                    selectedItemIndex.intValue = 1
                    navController.navigate(NavScreen.ExamBySubject.route) {
                        this.popUpTo(NavScreen.ExamsOverview.route) {
                            inclusive = true
                            saveState = true
                        }
                        restoreState = true
                    }
                },
                onSimulateExamClick = {
                    selectedItemIndex.intValue = 2
                    navController.navigate(NavScreen.SimulateExam.route) {
                        this.popUpTo(NavScreen.ExamsOverview.route) {
                            inclusive = true
                            saveState = true
                        }
                        restoreState = true
                    }
                },
                onSettingsClick = {
                    selectedItemIndex.intValue = 3
                },

                onGetResultClick = { resultId ->
                    navController.navigate("${NavScreen.ExamResult.route}/$resultId")
                }
            )
        }
    }
}