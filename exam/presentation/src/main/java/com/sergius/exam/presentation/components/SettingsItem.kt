package com.sergius.exam.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsItem(
    onClick: () -> Unit = {},
    content: @Composable () -> Unit = {}
) {
    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
        .clickable { onClick() },
        verticalArrangement = Arrangement.Center
    ) {
        content()
    }

    HorizontalDivider(
        modifier = Modifier
            .fillMaxWidth(),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.onPrimaryContainer
    )
}