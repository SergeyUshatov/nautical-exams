package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sergius.core.presentation.designsystem.SyncQuestionsIcon
import com.sergius.exam.presentation.R

@Composable
fun SubscribeSettingsItem(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    SettingsItem(
        onClick = onClick
    ) {
        Row {
            Icon(
                imageVector = SyncQuestionsIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.padding(horizontal = 8.dp))
            Text(
                text = stringResource(R.string.subscribe_to_premium),
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}