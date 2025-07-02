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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergius.admob.presentation.BannerAd
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.domain.ExamCategoryUi
import com.sergius.exam.domain.ExamHistoryUI
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.components.ExamsNavigationBar
import com.sergius.exam.presentation.components.SimulateExamOverviewContent
import org.koin.androidx.compose.koinViewModel

@RequiresPermission(Manifest.permission.INTERNET)
@Composable
fun SimulateExamOverviewRoot(
    viewModel: SimulateExamOverviewViewModel = koinViewModel(),
    bottomBar: @Composable () -> Unit,
    onStartClick: () -> Unit,
    onOpenResultClick: (String) -> Unit
) {
    val isLoading = viewModel.isLoading.collectAsStateWithLifecycle()
    val historyResults = if (isLoading.value) {
        CircularProgressIndicator()
        emptyList()
    } else {
        viewModel.getExamsHistory(onOpenResultClick)
    }

    val context = LocalActivity.current as Activity
    val interstitialAdId = stringResource(R.string.interstitial_test_ad_id)
    SimulateExamOverview(
        bottomBar = bottomBar,
        category = viewModel.getCategoryUi(),
        historyResults = historyResults,
        onAction = { action ->
            when (action) {
                SimulateExamOverviewAction.OnCategoryClick -> {
                    viewModel.incrementAppEngagement()
                    viewModel.incrementAdOpportunity()
                    viewModel.loadAndShowInterstitialAd(context = context, interstitialAdId = interstitialAdId)
                    viewModel.loadExamsHistory()
                }

                SimulateExamOverviewAction.OnStartClick -> {
                    viewModel.incrementAppEngagement()
                    viewModel.incrementAdOpportunity()
                    viewModel.loadAndShowInterstitialAd(context = context, interstitialAdId = interstitialAdId)
                    onStartClick()
                }

                else -> Unit
            }
        },
    )
}

@Composable
fun SimulateExamOverview(
    bottomBar: @Composable () -> Unit,
    category: ExamCategoryUi,
    historyResults: List<ExamHistoryUI> = emptyList(),
    onAction: (SimulateExamOverviewAction) -> Unit,
) {
    NauticalExamsScaffold(
        bottomBar = bottomBar
    ) { innerPadding ->
        Spacer(modifier = Modifier.padding(vertical = 8.dp))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            SimulateExamOverviewContent(
                category = category,
                historyResults = historyResults,
                onAction = onAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .weight(0.9f)
            )

            Spacer(modifier = Modifier.padding(vertical = 4.dp))
            BannerAd(
                adUnitId = stringResource(R.string.banner_ad_id),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.1f)
            )
        }
    }
}

@Preview
@Composable
fun SimulateExamPreview() {
    val category = ExamCategoryUi(
        category = ExamCategory.PER,
        selected = true
    )

    var selectedItemIndex = remember { mutableIntStateOf(1) }
    val bottomBar: @Composable () -> Unit = {
        ExamsNavigationBar(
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
            bottomBar = bottomBar,
            category = category,
            historyResults = historyResults,
            onAction = {},
        )
    }
}