package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sergius.core.presentation.designsystem.ExamBySubjectFilledIcon
import com.sergius.core.presentation.designsystem.ExamBySubjectOutlinedIcon
import com.sergius.core.presentation.designsystem.ExamSimulationFilledIcon
import com.sergius.core.presentation.designsystem.ExamSimulationOutlinedIcon
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.model.NavigationItemUI

@Composable
private fun navItemsList(
    onAction: (NavigationAction) -> Unit
): List<NavigationItemUI> {
    return listOf(
        NavigationItemUI(
            stringResource(R.string.test_by_subject),
            ExamBySubjectFilledIcon,
            ExamBySubjectOutlinedIcon,
            false,
            onClick = { onAction(NavigationAction.onExamBySubjectClick) }
        ),
        NavigationItemUI(
            stringResource(R.string.simulate_exam),
            ExamSimulationFilledIcon,
            ExamSimulationOutlinedIcon,
            false,
            onClick = { onAction(NavigationAction.onSimulateExamClick) }
        ),
        NavigationItemUI(
            stringResource(R.string.settings),
            Icons.Filled.Settings,
            Icons.Outlined.Settings,
            false,
            onClick = { onAction(NavigationAction.onSettingsClick) }
        ),
    )
}

@Composable
fun ExamsRailNavigationBar(
    selectedItemIndex: MutableIntState,
    onAction: (NavigationAction) -> Unit
) {
    val navItems = navItemsList(onAction = onAction)
    NavigationRail(
        contentColor = MaterialTheme.colorScheme.secondary,
    ) {
        navItems.forEachIndexed { index, item ->
            NavigationRailItem(
                modifier = Modifier.padding(16.dp),
                selected = selectedItemIndex.intValue == index,
                onClick = {
                    selectedItemIndex.intValue = index
                    item.onClick()
                },
                label = { Text(text = item.title, textAlign = TextAlign.Center) },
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

@Composable
fun ExamsScaffoldNavigationBar(
    selectedItemIndex: MutableIntState,
    onAction: (NavigationAction) -> Unit
) {
    val navItems = navItemsList(onAction = onAction)
    NavigationBar {
        navItems.forEachIndexed { index, item ->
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