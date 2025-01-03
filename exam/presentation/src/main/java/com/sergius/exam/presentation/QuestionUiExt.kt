package com.sergius.exam.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.sergius.core.presentation.designsystem.NauticalExamsCurrentQuestion
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedCorrect
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedCorrectResult
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedIncorrect
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedIncorrectResult
import com.sergius.exam.domain.QuestionNumberUiDto
import com.sergius.exam.domain.QuestionOptionUiDto
import com.sergius.exam.domain.QuestionUiDto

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

fun QuestionOptionUiDto.getBackgroundColor(showCorrectOption: Boolean): Color {
    return if (selected && this.isCorrect) {
        NauticalExamsSelectedCorrect
    } else if (showCorrectOption && this.isCorrect) {
        NauticalExamsSelectedCorrect
    } else if (selected && !this.isCorrect) {
        NauticalExamsSelectedIncorrect
    } else {
        Color.Unspecified
    }
}

fun QuestionOptionUiDto.getResultBackgroundColor(): Color {
    return if (this.isCorrect) {
        NauticalExamsSelectedCorrectResult
    } else if (selected && !this.isCorrect) {
        NauticalExamsSelectedIncorrectResult
    } else {
        Color.Unspecified
    }
}


@Composable
fun QuestionOptionUiDto.getResultBorderColor(): Color {
    return if (this.isCorrect) {
        NauticalExamsSelectedCorrectResult
    } else if (selected && !this.isCorrect) {
        NauticalExamsSelectedIncorrectResult
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
}