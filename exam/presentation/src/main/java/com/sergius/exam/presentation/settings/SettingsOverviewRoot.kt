package com.sergius.exam.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.sergius.core.presentation.designsystem.NauticalExamsTheme
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.exam.presentation.components.DropdownItem
import com.sergius.exam.presentation.components.DropdownList
import com.sergius.exam.presentation.components.ExamsNavigationBar
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingOverviewRoot(
    viewmodel: SettingsViewModel = koinViewModel(),
    bottomBar: @Composable () -> Unit,
    onSignOutClick: () -> Unit,
) {
    SettingOverview(
        bottomBar = bottomBar,
        onAction = { action ->
            when (action) {
                SettingOverviewAction.OnSyncQuestionsClick -> viewmodel.syncQuestions()
                SettingOverviewAction.OnResetProgress -> viewmodel.resetProgress()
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
fun SettingOverview(
    bottomBar: @Composable () -> Unit,
    onAction: (SettingOverviewAction) -> Unit,
) {
    NauticalExamsScaffold(
        bottomBar = bottomBar
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            OutlinedButton(
                onClick = { onAction(SettingOverviewAction.OnSyncQuestionsClick) }
            ) {
                Text(
                    text = "Sync Questions",
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.padding(vertical = 8.dp))
            val strings = listOf("Item 1", "Item 2", "Item 3", "Item 4", "Item 5", "Item 6")
            var selectedIndex by rememberSaveable { mutableIntStateOf(strings.indexOf(strings.first())) }
            val itemList = strings.map { DropdownItem(
                    text = it,
                    onClick = { selectedIndex = strings.indexOf(it) }
                ) }

            DropdownList(
                items = itemList,
                selectedIndex = selectedIndex,
                modifier = Modifier.width(100.dp),
            )

            Spacer(modifier = Modifier.padding(vertical = 8.dp))
            OutlinedButton(
                onClick = { onAction(SettingOverviewAction.OnResetProgress) }
            ) {
                Text(
                    text = "Reset Progress",
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.padding(vertical = 8.dp))
            OutlinedButton(
                onClick = { onAction(SettingOverviewAction.OnSignOut) }
            ) {
                Text(
                    text = "Sign Out",
                    textAlign = TextAlign.Center
                )
            }

        }
    }
}

@Preview
@Composable
fun SettingOverviewPreview() {
    var selectedItemIndex = remember { mutableIntStateOf(3) }
    val bottomBar: @Composable () -> Unit = {
        ExamsNavigationBar(
            selectedItemIndex = selectedItemIndex,
            onAction = { }
        )
    }

    NauticalExamsTheme {
        SettingOverview(
            bottomBar = bottomBar,
            onAction = {}
        )
    }
}