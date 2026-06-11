package com.sergius.exam.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun AboutSettingsItem(version: String, modifier: Modifier = Modifier) {
    SettingsItem{
        Text(
            text = "Version: $version",
            modifier = modifier,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}