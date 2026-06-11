package com.sergius.exam.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.sergius.exam.presentation.R

@Composable
fun PrivacyPolicySettingsItem(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    SettingsItem(
        onClick = onClick,
    ) {
        Text(
            text = stringResource(R.string.privacy_policy),
            modifier = modifier,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}