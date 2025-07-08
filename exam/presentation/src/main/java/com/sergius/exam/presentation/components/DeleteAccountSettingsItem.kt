package com.sergius.exam.presentation.components

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.sergius.core.presentation.designsystem.WarningIcon
import com.sergius.core.presentation.designsystem.components.ExamDialog
import com.sergius.exam.presentation.R

@Composable
fun DeleteAccountSettingsItem(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val openAlertDialog = remember { mutableStateOf(false) }
    when {
        openAlertDialog.value -> {
            DeleteAccountDialog(
                onDismissRequest = { openAlertDialog.value = false },
                onConfirmation = {
                    openAlertDialog.value = false
                    onClick()
                }
            )
        }
    }

    SettingsItem(
        onClick = { openAlertDialog.value = true },
    ) {
        Text(
            text = stringResource(R.string.delete_account),
            modifier = modifier,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
fun DeleteAccountDialog(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit
) {
    ExamDialog(
        onDismissRequest = onDismissRequest,
        onConfirmation = onConfirmation,
        title = {
            Text(text = stringResource(R.string.account_deletion_title), textAlign = TextAlign.Center)
        },
        text = {
            Text(
                text = stringResource(R.string.confirmation_question_to_delete_account),
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )
        },
        icon = {
            Icon(
                WarningIcon,
                contentDescription = stringResource(R.string.alert_icon),
                tint = MaterialTheme.colorScheme.error
            )
        }
    )
}