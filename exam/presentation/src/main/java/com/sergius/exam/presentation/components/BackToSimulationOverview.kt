package com.sergius.exam.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BackToSimulationOverview(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
//    Spacer(modifier = Modifier.padding(vertical = 2.dp))
    Text(
        text = text,
        textAlign = TextAlign.Start,
        textDecoration = TextDecoration.Underline,
        color = MaterialTheme.colorScheme.primary,
        fontSize = 14.sp,
        modifier = modifier
            .padding(top = 16.dp, start = 16.dp)
            .clickable(
                enabled = true,
                onClick = onClick
            )
    )
}