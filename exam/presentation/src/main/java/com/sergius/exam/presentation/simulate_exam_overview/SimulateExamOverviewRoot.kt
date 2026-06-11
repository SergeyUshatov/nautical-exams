package com.sergius.exam.presentation.simulate_exam_overview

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergius.admob.presentation.AdManagerBannerContainer
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsLayout
import com.sergius.core.presentation.designsystem.isLandscape
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamHistoryUI
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.components.ExamsRailNavigationBar
import com.sergius.exam.presentation.components.ExamsScaffoldNavigationBar
import com.sergius.exam.presentation.components.LoadingScreen
import com.sergius.exam.presentation.components.SimulateExamOverviewContentLandscape
import com.sergius.exam.presentation.components.SimulateExamOverviewContentPortrait
import org.koin.androidx.compose.koinViewModel

@RequiresPermission(Manifest.permission.INTERNET)
@Composable
fun SimulateExamOverviewRoot(
    viewModel: SimulateExamOverviewViewModel = koinViewModel(),
    navigationBar: @Composable () -> Unit,
    onStartClick: () -> Unit,
    onOpenResultClick: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    if (state.isLoading) {
        LoadingScreen(navigationBar = navigationBar)
    } else {
        val context = LocalActivity.current as Activity
        val adId = stringResource(R.string.rewarded_test_ad_id)
        SimulateExamOverview(
            navigationBar = navigationBar,
            category = state.examCategory,
            historyResults = state.history,
            isLandscape = isLandscape(),
            showAds = !state.isPremiumUser,
            onAction = { action ->
                when (action) {
                    SimulateExamOverviewAction.OnStartClick -> {
                        viewModel.incrementAppEngagement()
                        viewModel.incrementAdOpportunity()
                        viewModel.loadAndShowAd(context = context, adId = adId)
                        onStartClick()
                    }

                    SimulateExamOverviewAction.OnOpenResultClick -> {
                        onOpenResultClick()
                    }

                    else -> Unit
                }
            },
        )
    }
}

@Composable
private fun SimulateExamOverview(
    navigationBar: @Composable () -> Unit,
    category: ExamCategoryUi,
    isLandscape: Boolean,
    showAds: Boolean,
    historyResults: List<ExamHistoryUI> = emptyList(),
    onAction: (SimulateExamOverviewAction) -> Unit,
) {
    NauticalExamsLayout(
        isLandscape = isLandscape,
        navigationBar = navigationBar
    ) { innerPadding ->
        Spacer(modifier = Modifier.padding(vertical = 8.dp))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            if (isLandscape) {
                SimulateExamOverviewContentLandscape(
                    category = category,
                    historyResults = historyResults,
                    onAction = onAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .weight(1f)
                )
            } else {
                SimulateExamOverviewContentPortrait(
                    category = category,
                    historyResults = historyResults,
                    onAction = onAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .weight(1f)
                )
            }

            if (showAds) {
                Spacer(modifier = Modifier.padding(vertical = 4.dp))
                AdManagerBannerContainer(adUnitId = stringResource(R.string.banner_test_ad_id))
            }
        }
    }
}

@Preview(
    showBackground = true,
    name = "Tablet Landscape",
    device = Devices.PIXEL_TABLET
)
@Composable
private fun SimulateExamLandscapePreview() {
    val category = ExamCategoryUi(
        category = ExamCategory.PER,
    )

    val selectedItemIndex = remember { mutableIntStateOf(1) }
    val navigationBar: @Composable () -> Unit = {
        ExamsRailNavigationBar(
            selectedItemIndex = selectedItemIndex,
            onAction = { }
        )
    }

    val historyResults: List<ExamHistoryUI> = listOf(
        ExamHistoryUI(
            id = "1",
            date = "05 january 2025 12:15",
            correctAnswers = 10,
            totalQuestions = 45,
            status = ExamStatus.Failed,
            onClick = {}
        ),
        ExamHistoryUI(
            id = "2",
            date = "05 january 2025 13:45",
            correctAnswers = 45,
            totalQuestions = 45,
            status = ExamStatus.Passed,
            onClick = {}
        )
    )

    NauticalExamsTheme {
        SimulateExamOverview(
            navigationBar = navigationBar,
            category = category,
            historyResults = historyResults,
            isLandscape = true,
            showAds = false,
            onAction = {},
        )
    }
}

@Preview(
    showBackground = true,
    name = "Phone Portrait",
    device = Devices.PIXEL_9_PRO
)
@Composable
private fun SimulateExamPreview() {
    val category = ExamCategoryUi(
        category = ExamCategory.PER,
    )

    val selectedItemIndex = remember { mutableIntStateOf(1) }
    val bottomBar: @Composable () -> Unit = {
        ExamsScaffoldNavigationBar(
            selectedItemIndex = selectedItemIndex,
            onAction = { }
        )
    }

    val historyResults: List<ExamHistoryUI> = listOf(
        ExamHistoryUI(
            id = "1",
            date = "05 january 2025 12:15",
            correctAnswers = 10,
            totalQuestions = 45,
            status = ExamStatus.Failed,
            onClick = {}
        ),
        ExamHistoryUI(
            id = "2",
            date = "05 january 2025 13:45",
            correctAnswers = 45,
            totalQuestions = 45,
            status = ExamStatus.Passed,
            onClick = {}
        )
    )

    NauticalExamsTheme {
        SimulateExamOverview(
            navigationBar = bottomBar,
            category = category,
            historyResults = historyResults,
            isLandscape = false,
            showAds = false,
            onAction = {},
        )
    }
}