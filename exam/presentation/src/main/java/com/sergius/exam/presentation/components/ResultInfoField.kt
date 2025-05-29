package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign

@Composable
fun ResultInfoField(
    modifier: Modifier = Modifier,
    fieldName: @Composable (modifier: Modifier) -> Unit,
    fieldValue: @Composable (modifier: Modifier) -> Unit,
) {
    Row(modifier = modifier) {
        fieldName(Modifier.weight(0.8f))
        fieldValue(Modifier.weight(0.2f))
    }
}

@Composable
fun ResultFieldName(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Start
    )
}

@Composable
fun ResultFieldValue(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.End
    )
}