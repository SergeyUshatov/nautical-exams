package com.sergius.nautical.exams.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.rememberSceneSetupNavEntryDecorator
import com.sergius.auth.presentation.SignInScreenRoot
import com.sergius.exam.presentation.document.DocumentScreenRoot
import com.sergius.exam.presentation.exam_by_subject.ExamBySubjectRoot
import com.sergius.exam.presentation.exam_result.ExamResultRoot
import com.sergius.exam.presentation.exams_by_subject_overview.ExamBySubjectOverviewRoot
import com.sergius.exam.presentation.settings.SettingOverviewRoot
import com.sergius.exam.presentation.simulate_exam.SimulateExamRoot
import com.sergius.exam.presentation.simulate_exam_overview.SimulateExamOverviewRoot
import com.sergius.nautical.exams.getBottomBar

@Composable
fun NavigationRoot(
    isLoggedIn: Boolean
) {
    val initialNavKey = if (isLoggedIn) ExamBySubjectOverviewNavKey else AuthorizeNavKey
    val backStack = rememberNavBackStack(initialNavKey)
    val selectedItemIndex = remember { mutableIntStateOf(0) }
    val bottomBar = getBottomBar(backStack = backStack, selectedItemIndex = selectedItemIndex)
    val context = LocalContext.current
    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf(
            rememberSavedStateNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
            rememberSceneSetupNavEntryDecorator()
        ),
        entryProvider = { key ->
            when (key) {
                is AuthorizeNavKey -> {
                    NavEntry(key = key) {
                        SignInScreenRoot(
                            onSignInSuccessful = {
                                backStack.clear()
                                backStack.add(ExamBySubjectOverviewNavKey)
                            }
                        )
                    }
                }

                is ExamBySubjectOverviewNavKey -> {
                    NavEntry(key = key) {
                        ExamBySubjectOverviewRoot(
                            bottomBar = bottomBar,
                            onSubjectClick = { subject, mode ->
                                backStack.add(ExamBySubjectNavKey(subject = subject, mode = mode))
                            },
                        )
                    }
                }

                is ExamBySubjectNavKey -> {
                    NavEntry(key = key) {
                        ExamBySubjectRoot(
                            subject = key.subject,
                            mode = key.mode,
                            onCompleteExamClick = {
                                backStack.removeAll { it == key }
                            }
                        )
                    }
                }

                is SimulateExamOverviewNavKey -> {
                    NavEntry(key = key) {
                        SimulateExamOverviewRoot(
                            bottomBar = bottomBar,
                            onStartClick = {
                                backStack.removeAll { it is SimulateExamNavKey }
                                backStack.add(SimulateExamNavKey)
                            },
                            onOpenResultClick = { resultId ->
                                backStack.removeAll { it is ExamResultNavKey }
                                backStack.add(ExamResultNavKey(id = resultId))
                            }
                        )
                    }
                }

                is SimulateExamNavKey -> {
                    NavEntry(key = key) {
                        SimulateExamRoot(
                            onCompleteExamClick = { resultId ->
                                backStack.removeAll { it == key }
                                backStack.add(ExamResultNavKey(id = resultId))
                            }
                        )
                    }
                }

                is ExamResultNavKey -> {
                    NavEntry(key = key) {
                        ExamResultRoot(
                            resultId = key.id,
                            onBackClick = {
                                backStack.removeAll { it is SimulateExamOverviewNavKey || it is ExamResultNavKey }
                                backStack.add(SimulateExamOverviewNavKey)
                            }
                        )
                    }
                }

                is SettingsOverviewNavKey -> {
                    NavEntry(key = key) {
                        SettingOverviewRoot(
                            bottomBar = bottomBar,
                            onSignOutClick = {
                                backStack.clear()
                                backStack.add(AuthorizeNavKey)
                                selectedItemIndex.intValue = 0
                            },
                            onDeleteAccountClick = {
                                backStack.clear()
                                backStack.add(AuthorizeNavKey)
                                selectedItemIndex.intValue = 0
                            },
                            onPrivacyPolicyClick = { documentType ->
                                backStack.removeAll { it is DocumentScreenNavKey }
                                backStack.add(DocumentScreenNavKey(documentType = documentType))
                            },
                            onTermsAndConditionsClick = { documentType ->
                                backStack.removeAll { it is DocumentScreenNavKey }
                                backStack.add(DocumentScreenNavKey(documentType = documentType))
                            },
                        )
                    }
                }

                is DocumentScreenNavKey -> {
                    NavEntry(key = key) {
                        DocumentScreenRoot(
                            documentType = key.documentType,
                            onBackClick = {
                                backStack.removeAll { it == key }
                            }
                        )
                    }
                }

                else -> {
                    Toast.makeText(context,"Unknown navigation key: $key", Toast.LENGTH_SHORT).show()
                    NavEntry(key = key) {}
                }
            }
        }
    )
}