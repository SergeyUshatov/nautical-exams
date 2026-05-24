package com.sergius.core.presentation.designsystem.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sergius.core.presentation.designsystem.NauticalExamsNavigationRail

@Composable
fun NauticalExamsLayout(
    modifier: Modifier = Modifier,
    isLandscape: Boolean = false,
    navigationBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    if (isLandscape) {
        NauticalExamsNavigationRail(
            modifier = modifier,
            navigationBar = navigationBar
        ) { innerPadding ->
            content(innerPadding)
        }
    } else {
        NauticalExamsScaffold(
            modifier = modifier,
            navigationBar = navigationBar,
        ) { innerPadding ->
            content(innerPadding)
        }
    }
}
