package com.sergius.exam.presentation.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextAlign

@Composable
fun ResetProgressSettingsItem(onClick: () -> Unit = {}) {
    SettingsItem(
        onClick = onClick,
        content = {
            Text(
                text = "Reset Progress",
                textAlign = TextAlign.Center
            )
        }
    )
}