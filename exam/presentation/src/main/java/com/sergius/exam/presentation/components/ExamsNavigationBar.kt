package com.sergius.exam.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.sergius.core.presentation.designsystem.ExamBySubjectFilledIcon
import com.sergius.core.presentation.designsystem.ExamBySubjectOutlinedIcon
import com.sergius.core.presentation.designsystem.ExamSimulationFilledIcon
import com.sergius.core.presentation.designsystem.ExamSimulationOutlinedIcon
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.model.BottomNavigationItemUI

@Composable
fun ExamsNavigationBar(
    selectedItemIndex: MutableIntState,
    onAction: (BottomNavigationAction) -> Unit
) {
    val bottomItems = listOf(
        BottomNavigationItemUI(
            stringResource(R.string.test_by_subject),
            ExamBySubjectFilledIcon,
            ExamBySubjectOutlinedIcon,
            false,
            onClick = { onAction(BottomNavigationAction.onExamBySubjectClick) }
        ),
        BottomNavigationItemUI(
            stringResource(R.string.simulate_exam),
            ExamSimulationFilledIcon,
            ExamSimulationOutlinedIcon,
            false,
            onClick = { onAction(BottomNavigationAction.onSimulateExamClick) }
        ),
        BottomNavigationItemUI(
            stringResource(R.string.settings),
            Icons.Filled.Settings,
            Icons.Outlined.Settings,
            false,
            onClick = { onAction(BottomNavigationAction.onSettingsClick) }
        ),
    )

    NavigationBar {
        bottomItems.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedItemIndex.intValue == index,
                onClick = {
                    selectedItemIndex.intValue = index
                    item.onClick()
                },
                label = {
                    Text(text = item.title, textAlign = TextAlign.Center)
                },
                icon = {
                    BadgedBox(
                        badge = {
                            if (item.badgeCount != null) {
                                Badge {
                                    Text(text = item.badgeCount.toString())
                                }
                            } else if (item.hasNews) {
                                Badge()
                            }

                        }
                    ) {
                        Icon(
                            imageVector = if (selectedItemIndex.intValue == index) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.title
                        )
                    }
                }
            )
        }
    }
}