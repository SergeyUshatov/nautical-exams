package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun StartExamButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = { }
) {
    OutlinedButton(
        modifier = modifier
            .fillMaxWidth(),
        onClick = onClick
    ) {
        Text(text = "Start", color = MaterialTheme.colorScheme.primary)
    }

    Spacer(modifier = Modifier.padding(vertical = 16.dp))
}