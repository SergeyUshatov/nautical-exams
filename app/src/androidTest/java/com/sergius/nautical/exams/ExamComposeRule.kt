package com.sergius.nautical.exams

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.test.ext.junit.rules.ActivityScenarioRule

typealias ExamComposeRule = AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>

@ExperimentalTestApi
fun ExamComposeRule.waitUntilAtLeastOneExists2(matcher: SemanticsMatcher, timeoutMillis: Long = Constants.TIMEOUT) =
    this.waitUntilAtLeastOneExists(matcher, timeoutMillis)

@ExperimentalTestApi
fun ExamComposeRule.waitUntilExactlyOneExists(matcher: SemanticsMatcher, timeoutMillis: Long = Constants.TIMEOUT) =
    this.waitUntilExactlyOneExists(matcher, timeoutMillis)
