package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sergius.core.presentation.designsystem.components.NauticalExamsLayout
import com.sergius.core.presentation.designsystem.components.NauticalExamsScaffold
import com.sergius.core.presentation.designsystem.isLandscape

@Composable
fun LoadingScreen(
    isLandscape: Boolean = isLandscape(),
    navigationBar: @Composable () -> Unit = {},
) {
    NauticalExamsLayout(
        navigationBar = navigationBar,
        isLandscape = isLandscape
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}