package com.sergius.exam.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp

@Composable
fun ClickableText(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Text(
        text = text,
        textAlign = TextAlign.Start,
        textDecoration = TextDecoration.Underline,
        color = MaterialTheme.colorScheme.primary,
        fontSize = 14.sp,
        modifier = modifier
            .clickable(
                enabled = true,
                onClick = onClick
            )
    )
}