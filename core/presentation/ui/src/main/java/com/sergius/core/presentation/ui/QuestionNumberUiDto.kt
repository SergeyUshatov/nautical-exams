package com.sergius.core.presentation.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.sergius.core.presentation.designsystem.NauticalExamsCurrentQuestion
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedCorrect
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedIncorrect

data class QuestionNumberUiDto(
    var answered: Boolean = false,
    var isCorrect: Boolean = false,
    val questionNumber: Int = 0
)

fun QuestionNumberUiDto.questionNumberBackgroundColor(): Color {
    return if (this.answered && this.isCorrect) {
        NauticalExamsSelectedCorrect
    } else if (this.answered && !this.isCorrect) {
        NauticalExamsSelectedIncorrect
    } else {
        Color.Unspecified
    }
}

@Composable
fun QuestionNumberUiDto.questionNumberBorderColor(question: QuestionUiDto): Color {
    return if (this.questionNumber == question.questionNumber) {
        NauticalExamsCurrentQuestion
    } else if (this.answered && this.isCorrect) {
        NauticalExamsSelectedCorrect
    } else if (this.answered && !this.isCorrect) {
        NauticalExamsSelectedIncorrect
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
}