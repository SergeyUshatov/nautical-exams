package com.sergius.exam.presentation.settings

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergius.admob.presentation.AdManagerBannerContainer
import com.sergius.core.domain.document.DocumentType
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsLayout
import com.sergius.core.presentation.designsystem.isLandscape
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.components.AboutSettingsItem
import com.sergius.exam.presentation.components.CategoryDropdownListSettingsItem
import com.sergius.exam.presentation.components.DeleteAccountSettingsItem
import com.sergius.exam.presentation.components.ExamsRailNavigationBar
import com.sergius.exam.presentation.components.ExamsScaffoldNavigationBar
import com.sergius.exam.presentation.components.PrivacyPolicySettingsItem
import com.sergius.exam.presentation.components.ResetProgressSettingsItem
import com.sergius.exam.presentation.components.SignOutSettingsItem
import com.sergius.exam.presentation.components.SubscribeSettingsItem
import com.sergius.exam.presentation.components.SyncQuestionSettingsItem
import com.sergius.exam.presentation.components.TermsAndConditionsSettingsItem
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingOverviewRoot(
    viewmodel: SettingsViewModel = koinViewModel(),
    bottomBar: @Composable () -> Unit,
    onSubscribeClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    onPrivacyPolicyClick: (String) -> Unit,
    onTermsAndConditionsClick: (String) -> Unit
) {
    val state by viewmodel.state.collectAsStateWithLifecycle()
    val selectedCategory = if (state.isLoading) {
        ExamCategory.UNDEFINED
    } else {
        state.selectedCategory
    }

    val context = LocalContext.current

    SettingOverview(
        selectedCategory = selectedCategory,
        appVersion = viewmodel.getAppVersion(context),
        navigationBar = bottomBar,
        showAds = !state.isPremiumUser,
        isLandscape = isLandscape(),
        onAction = { action ->
            when (action) {
                SettingOverviewAction.OnSubscribeClick -> {
                    onSubscribeClick()
                }

                SettingOverviewAction.OnSyncQuestionsClick -> {
                    viewmodel.syncQuestions()
                }

                SettingOverviewAction.OnResetProgress -> {
                    viewmodel.resetProgress()
                }

                is SettingOverviewAction.OnCategorySelected -> {
                    viewmodel.selectCategory(action.value)
                }

                SettingOverviewAction.OnTermsAndConditionsClick -> {
                    onTermsAndConditionsClick(DocumentType.TERMS_AND_CONDITIONS.name)
                }

                SettingOverviewAction.OnPrivacyPolicyClick -> {
                    onPrivacyPolicyClick(DocumentType.PRIVACY_POLICY.name)
                }

                SettingOverviewAction.OnDeleteAccount -> {
                    viewmodel.deleteAccount(
                        onSuccess = {
                            Toast.makeText(context, context.getString(R.string.account_deleted_successfully), Toast.LENGTH_SHORT).show()
                            onDeleteAccountClick()
                        },
                        onError = { message ->
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                SettingOverviewAction.OnSignOut -> {
                    viewmodel.signOut()
                    onSignOutClick()
                }

                else -> Unit
            }
        },
    )
}

@Composable
private fun SettingOverview(
    selectedCategory: ExamCategory,
    appVersion: String,
    isLandscape: Boolean,
    showAds: Boolean,
    navigationBar: @Composable () -> Unit,
    onAction: (SettingOverviewAction) -> Unit,
) {
    NauticalExamsLayout(
        navigationBar = navigationBar,
        isLandscape = isLandscape,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            if (isLandscape) {
                ScreenContentLandscape(
                    onAction = onAction,
                    selectedCategory = selectedCategory,
                    appVersion = appVersion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState())
                        .weight(1f)
                )
            } else {
                ScreenContent(
                    onAction = onAction,
                    selectedCategory = selectedCategory,
                    appVersion = appVersion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState())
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

@Composable
fun ScreenContentLandscape(
    onAction: (SettingOverviewAction) -> Unit,
    selectedCategory: ExamCategory,
    appVersion: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .weight(1f),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Top
        ) {
            SubscribeSettingsItem(onClick = { onAction(SettingOverviewAction.OnSubscribeClick) })
            SyncQuestionSettingsItem(onClick = { onAction(SettingOverviewAction.OnSyncQuestionsClick) })
            ResetProgressSettingsItem(onClick = { onAction(SettingOverviewAction.OnResetProgress) })
            CategoryDropdownListSettingsItem(
                initialValue = selectedCategory,
                onItemSelected = { value -> onAction(SettingOverviewAction.OnCategorySelected(value)) })
            TermsAndConditionsSettingsItem(onClick = { onAction(SettingOverviewAction.OnTermsAndConditionsClick) })
            PrivacyPolicySettingsItem(onClick = { onAction(SettingOverviewAction.OnPrivacyPolicyClick) })
            AboutSettingsItem(version = appVersion)
            DeleteAccountSettingsItem(onClick = {
                onAction(SettingOverviewAction.OnDeleteAccount)
            })
            SignOutSettingsItem(onClick = { onAction(SettingOverviewAction.OnSignOut) })
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .weight(1f),
        ) {}
    }
}

@Composable
private fun ScreenContent(
    onAction: (SettingOverviewAction) -> Unit,
    selectedCategory: ExamCategory,
    appVersion: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top
    ) {
        SubscribeSettingsItem(onClick = { onAction(SettingOverviewAction.OnSubscribeClick) })
        SyncQuestionSettingsItem(onClick = { onAction(SettingOverviewAction.OnSyncQuestionsClick) })
        ResetProgressSettingsItem(onClick = { onAction(SettingOverviewAction.OnResetProgress) })
        CategoryDropdownListSettingsItem(
            initialValue = selectedCategory,
            onItemSelected = { value -> onAction(SettingOverviewAction.OnCategorySelected(value)) })
        TermsAndConditionsSettingsItem(onClick = { onAction(SettingOverviewAction.OnTermsAndConditionsClick) })
        PrivacyPolicySettingsItem(onClick = { onAction(SettingOverviewAction.OnPrivacyPolicyClick) })
        AboutSettingsItem(version = appVersion)
        DeleteAccountSettingsItem(onClick = {
            onAction(SettingOverviewAction.OnDeleteAccount)
        })
        SignOutSettingsItem(onClick = { onAction(SettingOverviewAction.OnSignOut) })
    }
}

@Preview(
    name = "Tablet Landscape",
    device = Devices.PIXEL_TABLET
)
@Composable
private fun SettingOverviewLandscapePreview() {
    val selectedItemIndex = remember { mutableIntStateOf(3) }
    val navigationBar: @Composable () -> Unit = {
        ExamsRailNavigationBar(
            selectedItemIndex = selectedItemIndex,
            onAction = { }
        )
    }

    NauticalExamsTheme {
        SettingOverview(
            selectedCategory = ExamCategory.PER,
            navigationBar = navigationBar,
            appVersion = "1.0.0-test",
            onAction = {},
            isLandscape = true,
            showAds = false
        )
    }
}

@Preview(
    name = "Phone Portrait",
    device = Devices.PIXEL_9_PRO
)
@Composable
private fun SettingOverviewPreview() {
    val selectedItemIndex = remember { mutableIntStateOf(3) }
    val bottomBar: @Composable () -> Unit = {
        ExamsScaffoldNavigationBar(
            selectedItemIndex = selectedItemIndex, onAction = { })
    }

    NauticalExamsTheme {
        SettingOverview(
            selectedCategory = ExamCategory.PER,
            navigationBar = bottomBar,
            appVersion = "1.0.0-test",
            onAction = {},
            isLandscape = false,
            showAds = false
        )
    }
}