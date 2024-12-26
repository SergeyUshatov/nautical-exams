package com.sergius.exam.presentation.exams_overview

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextAlign
import com.sergius.core.presentation.designsystem.AnalyticsIcon
import com.sergius.exam.presentation.exams_overview.util.BottomNavigationItem
import com.sergius.exam.presentation.exams_overview.util.BottomNavigationAction

@Composable
fun ExamsNavigationBar(
    onAction: (BottomNavigationAction) -> Unit
) {
    var selectedItemIndex by rememberSaveable { mutableIntStateOf(0) }

    val bottomItems = listOf(
        BottomNavigationItem(
            "Home",
            Icons.Filled.Home,
            Icons.Outlined.Home,
            false,
            onClick = { onAction(BottomNavigationAction.onHomeClick) }

        ),
        BottomNavigationItem(
            "Test by subject",
            Icons.Filled.Email,
            Icons.Outlined.Email,
            false,
            onClick = { onAction(BottomNavigationAction.onTestBySubjectClick) }
        ),
        BottomNavigationItem(
            "Simulate Test",
            Icons.Filled.Email,
            Icons.Outlined.Email,
            false,
            onClick = { onAction(BottomNavigationAction.onSimulateTestClick) }
        ),
        BottomNavigationItem(
            "Statistics",
            AnalyticsIcon,
            AnalyticsIcon,
            false,
            onClick = { onAction(BottomNavigationAction.onStatisticsClick) }
        ),
        BottomNavigationItem(
            "Settings",
            Icons.Filled.Settings,
            Icons.Outlined.Settings,
            false,
            onClick = { onAction(BottomNavigationAction.onSettingsClick) }
        ),
    )

    NavigationBar {
        bottomItems.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedItemIndex == index,
                onClick = {
                    selectedItemIndex = index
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
                            imageVector = if (selectedItemIndex == index) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.title
                        )
                    }
                }
            )
        }
    }
}