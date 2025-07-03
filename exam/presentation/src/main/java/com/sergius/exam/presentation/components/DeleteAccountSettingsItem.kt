package com.sergius.exam.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign

@Composable
fun DeleteAccountSettingsItem(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    SettingsItem(
        onClick = onClick,
    ) {
        Text(
            text = "Delete Account",
            modifier = modifier,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.error
        )
    }
}