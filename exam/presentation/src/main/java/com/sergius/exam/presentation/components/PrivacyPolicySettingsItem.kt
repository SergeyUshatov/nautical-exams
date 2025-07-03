package com.sergius.exam.presentation.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign

@Composable
fun PrivacyPolicySettingsItem(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    SettingsItem(
        onClick = onClick,
    ) {
        Text(
            text = "Privacy Policy",
            modifier = modifier,
            textAlign = TextAlign.Center
        )
    }
}