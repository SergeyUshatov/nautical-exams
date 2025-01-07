package com.sergius.core.presentation.designsystem.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun QuestionTextBox(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
//            .border(
//            width = 1.dp,
//            color = MaterialTheme.colorScheme.onSurfaceVariant,
//            shape = RoundedCornerShape(8.dp)
//        ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
        )
    }
}