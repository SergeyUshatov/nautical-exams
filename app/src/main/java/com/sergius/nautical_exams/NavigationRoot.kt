package com.sergius.nautical_exams

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.sergius.exam.presentation.exam_by_subject.ExamBySubjectRoot
import com.sergius.exam.presentation.exams_by_subject_overview.ExamBySubjectOverviewRoot
import com.sergius.exam.presentation.exams_overview.ExamsOverviewScreenRoot
import com.sergius.exam.presentation.simulate_exam.SimulateExamRoot
import com.sergius.exam.presentation.simulate_exam_overview.SimulateExamOverviewRoot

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
        testBySubjectGraph(navController)
        simulateExam(navController)
    }
}

private fun NavGraphBuilder.mainOverView(navController: NavHostController) {
    navigation(
        startDestination = NavScreen.ExamsOverview.route,
        route = NavScreen.Start.route
    ) {
        composable(route = NavScreen.ExamsOverview.route) {
            val context = LocalContext.current
            ExamsOverviewScreenRoot(
                onHomeClick = { },
                onExamBySubjectClick = {
                        navController.navigate(NavScreen.ExamBySubject.route) {
                            this.popUpTo(NavScreen.ExamsOverview.route) {
                                inclusive = true
                                saveState = true
                            }
                            restoreState = true
                        }
                },
                onSimulateExamClick = {
                        navController.navigate(NavScreen.SimulateExam.route) {
                            this.popUpTo(NavScreen.ExamsOverview.route) {
                                inclusive = true
                                saveState = true
                            }
                            restoreState = true
                        }
                },
                onSettingsClick = {
                    Toast.makeText(context, "Settings Coming soon", Toast.LENGTH_SHORT).show()
//                    navController.navigate(NavScreen.SimulateExamOverView.route)
                },
            )
        }
    }
}

private fun NavGraphBuilder.testBySubjectGraph(navController: NavHostController) {
    navigation(
        startDestination = NavScreen.ExamBySubjectOverview.route,
        route = NavScreen.ExamBySubject.route
    ) {
        composable(route = NavScreen.ExamBySubjectOverview.route) {
            val context = LocalContext.current
            ExamBySubjectOverviewRoot(
                onHomeClick = {

                        navController.navigate(NavScreen.ExamsOverview.route) {
                            this.popUpTo(NavScreen.ExamsOverview.route) {
                                inclusive = true
                                saveState = true
                            }
                            restoreState = true
                        }

                },
                onExamBySubjectClick = { },
                onSimulateExamClick = {

                        navController.navigate(NavScreen.SimulateExam.route) {
                            this.popUpTo(NavScreen.ExamsOverview.route) {
                                inclusive = true
                                saveState = true
                            }
                            restoreState = true
                        }

                },
                onSettingsClick = {
                    Toast.makeText(context, "Settings Coming soon", Toast.LENGTH_SHORT).show()
                },
                onSubjectClick = { subject, mode ->
                    navController.navigate("${NavScreen.ExamBySubject.route}/$subject/$mode") {
                        popUpTo(NavScreen.ExamsOverview.route)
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

private fun NavGraphBuilder.simulateExam(navController: NavHostController) {
    navigation(
        startDestination = NavScreen.SimulateExamOverView.route,
        route = NavScreen.SimulateExam.route
    ) {
        composable(route = NavScreen.SimulateExamOverView.route) {
            val context = LocalContext.current
            SimulateExamOverviewRoot(
                onHomeClick = {
                        navController.navigate(NavScreen.ExamsOverview.route) {
                            this.popUpTo(NavScreen.ExamsOverview.route) {
                                inclusive = true
                                saveState = true
                            }
                            restoreState = true
                        }

                },
                onExamBySubjectClick = {
                        navController.navigate(NavScreen.ExamBySubjectOverview.route) {
                            this.popUpTo(NavScreen.ExamsOverview.route) {
                                inclusive = true
                                saveState = true
                            }
                            restoreState = true
                        }

                },
                onSimulateExamClick = { },
                onSettingsClick = {
                    Toast.makeText(context, "Settings Coming soon", Toast.LENGTH_SHORT).show()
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
                onCompleteExamClick = {
                    navController.navigate(NavScreen.SimulateExamOverView.route)
                }
            )
        }
    }
}