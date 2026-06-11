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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sergius.core.presentation.designsystem.SyncQuestionsIcon
import com.sergius.exam.presentation.R

@Composable
fun SyncQuestionSettingsItem(
    onClick: () -> Unit = {}
) {
    SettingsItem(
        onClick = onClick,
        content = {
            Row {
                val syncQuestionsText = stringResource(R.string.sync_questions)
                Icon(
                    imageVector = SyncQuestionsIcon,
                    contentDescription = syncQuestionsText,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.padding(horizontal = 8.dp))
                Text(
                    text = syncQuestionsText,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    )
}