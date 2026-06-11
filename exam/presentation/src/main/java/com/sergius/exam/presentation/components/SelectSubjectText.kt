package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sergius.exam.presentation.R

@Composable
fun SelectSubjectText(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.select_subject),
        modifier = modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.secondary
    )
    Spacer(modifier = Modifier.padding(vertical = 8.dp))
}