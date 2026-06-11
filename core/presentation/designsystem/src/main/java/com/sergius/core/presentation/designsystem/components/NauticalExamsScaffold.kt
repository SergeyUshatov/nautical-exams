package com.sergius.core.presentation.designsystem.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.sergius.core.presentation.designsystem.NauticalExamsTheme

@Composable
fun NauticalExamsScaffold(
    modifier: Modifier = Modifier,
    withGradient: Boolean = true,
    navigationBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        bottomBar = navigationBar,
        floatingActionButton = floatingActionButton,
        floatingActionButtonPosition = FabPosition.Center,
        modifier = modifier
    ) { padding ->
        if (withGradient) {
            GradientBackground {
                content(padding)
            }
        } else {
            content(padding)
        }
    }
}

@Preview
@Composable
fun NauticalExamsScaffoldPreview() {
    NauticalExamsTheme {
        NauticalExamsScaffold {}
    }
}