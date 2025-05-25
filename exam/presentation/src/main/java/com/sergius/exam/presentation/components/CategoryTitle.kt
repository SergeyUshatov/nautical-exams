package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sergius.exam.presentation.R

@Composable
fun CategoryTitle(text: String, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.simulate_exam_title, text)
    Text(
        text = text,
        color = MaterialTheme.colorScheme.secondary,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .semantics {
                contentDescription = description
            },
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.padding(vertical = 4.dp))
}