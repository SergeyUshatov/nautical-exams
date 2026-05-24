package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sergius.exam.presentation.R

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
        Text(
            text = stringResource(R.string.start),
            color = MaterialTheme.colorScheme.secondary
        )
    }

    Spacer(modifier = Modifier.padding(vertical = 16.dp))
}