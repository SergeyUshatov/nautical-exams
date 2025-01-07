package com.sergius.core.presentation.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedCorrectResult

@Composable
fun ProgressBox(
    text: String,
    shape: Shape = RectangleShape,
    modifier: Modifier = Modifier,
    backgroundColor: Color = NauticalExamsSelectedCorrectResult,
    textStyle: TextStyle = MaterialTheme.typography.bodySmall
) {
    Box(
        modifier = modifier
            .clip(shape = shape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = textStyle,
            textAlign = TextAlign.Justify,
        )
    }
}