package com.sergius.exam.presentation.exams_by_subject_overview

import android.Manifest
import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergius.admob.presentation.AdManagerBannerContainer
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamCategorySubjects
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.SubjectWithStatistics
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamSubModeUi
import com.sergius.exam.domain.ExamSubjectStatisticsUi
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.components.CategorySubjectsStatistics
import com.sergius.exam.presentation.components.CategoryTitle
import com.sergius.exam.presentation.components.ExamSubModes
import com.sergius.exam.presentation.components.ExamsNavigationBar
import com.sergius.exam.presentation.components.SelectSubjectText
import org.koin.androidx.compose.koinViewModel

@RequiresPermission(Manifest.permission.INTERNET)
@Composable
fun ExamBySubjectOverviewRoot(
    bottomBar: @Composable (() -> Unit),
    onSubjectClick: () -> Unit,
    viewModel: ExamsBySubjectOverviewViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val subjectStatistics = if (state.isLoading) {
        emptyList()
    } else {
        state.subjectsStats
    }

    val context = LocalActivity.current as Activity
    val interstitialAdId = stringResource(R.string.interstitial_test_ad_id)
    ExamBySubjectOverview(
        bottomBar = bottomBar,
        subjectsWithStats = subjectStatistics,
        category = state.categoryUi,
        subModes = state.subModes,
        onAction = { action ->
            when (action) {
                ExamBySubjectOverviewAction.onSubjectClick -> {
                    viewModel.incrementAppEngagement()
                    viewModel.incrementAdOpportunity()
                    viewModel.loadAndShowInterstitialAd(context = context, interstitialAdId = interstitialAdId)
                    onSubjectClick()
                }

                else -> Unit
            }
        },
    )
}

@Composable
fun ExamBySubjectOverview(
    bottomBar: @Composable () -> Unit,
    subjectsWithStats: List<ExamSubjectStatisticsUi>,
    category: ExamCategoryUi,
    subModes: List<ExamSubModeUi>,
    onAction: (ExamBySubjectOverviewAction) -> Unit,
) {
    NauticalExamsScaffold(
        bottomBar = bottomBar
    ) { innerPadding ->
        val horizontalPadding = 8.dp
        Spacer(modifier = Modifier.padding(vertical = horizontalPadding))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                CategoryTitle(
                    text = category.category.name,
                    modifier = Modifier.padding(horizontal = horizontalPadding)
                )

                ExamSubModes(
                    subModes = subModes,
                    onAction = onAction,
                    modifier = Modifier.padding(horizontal = horizontalPadding)
                )

                if (subjectsWithStats.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.wait_a_bit),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )

                        CircularProgressIndicator(
                            strokeWidth = 8.dp,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(64.dp)
                        )
                    }
                } else {
                    SelectSubjectText(modifier = Modifier.padding(horizontal = horizontalPadding))

                    CategorySubjectsStatistics(
                        subjects = subjectsWithStats,
                        onAction = onAction,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.padding(vertical = 4.dp))
            AdManagerBannerContainer(adUnitId = stringResource(R.string.banner_test_ad_id))
        }
    }
}

@Preview
@Composable
private fun RunOverviewScreenPreview() {
    val category = ExamCategoryUi(category = ExamCategory.PER)

    val subjects = ExamCategorySubjects.PER.subjects.map {
        ExamSubjectStatisticsUi(
            subjectWithStats = SubjectWithStatistics(
                id = "1",
                subject = it,
                totalQuestions = 10,
                correctAnswers = 5,
                incorrectAnswers = 5,
                unansweredQuestions = 5
            ),
            onClick = { }
        )
    }

    val subModes = ExamSubMode.entries.map {
        ExamSubModeUi(
            mode = it,
            selected = it == ExamSubMode.ALL_QUESTIONS,
            onClick = { }
        )
    }

    val selectedItemIndex = remember { mutableIntStateOf(1) }
    val bottomBar: @Composable () -> Unit = {
        ExamsNavigationBar(
            selectedItemIndex = selectedItemIndex,
            onAction = { }
        )
    }

    NauticalExamsTheme {
        ExamBySubjectOverview(
            bottomBar = bottomBar,
            subjectsWithStats = subjects,
            category = category,
            subModes = subModes,
            onAction = {}
        )
    }
}