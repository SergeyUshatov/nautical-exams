package com.sergius.exam.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.graphics.Color
import com.sergius.core.presentation.designsystem.NauticalExamsCurrentQuestion
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedCorrectResult
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedIncorrectResult
import com.sergius.exam.domain.QuestionNumberUiDto
import com.sergius.exam.domain.QuestionOptionUiDto
import com.sergius.exam.domain.QuestionUiDto

fun QuestionNumberUiDto.questionNumberBackgroundColor(): Color {
    return if (this.answered && this.isCorrect) {
        NauticalExamsSelectedCorrectResult
    } else if (this.answered && !this.isCorrect) {
        NauticalExamsSelectedIncorrectResult
    } else {
        Color.Unspecified
    }
}

@Composable
fun QuestionNumberUiDto.questionNumberBorderColor(question: QuestionUiDto): Color {
    return if (this.questionNumber == question.questionNumber) {
        NauticalExamsCurrentQuestion
    } else if (this.answered && this.isCorrect) {
        NauticalExamsSelectedCorrectResult
    } else if (this.answered && !this.isCorrect) {
        NauticalExamsSelectedIncorrectResult
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
}

@Composable
fun QuestionOptionUiDto.getBackgroundColor(showCorrectOption: Boolean): Color {
    return if (selected && this.isCorrect) {
        NauticalExamsSelectedCorrectResult
    } else if (showCorrectOption && this.isCorrect) {
        NauticalExamsSelectedCorrectResult
    } else if (selected && !this.isCorrect) {
        NauticalExamsSelectedIncorrectResult
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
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

@Composable
fun QuestionOptionUiDto.getAnsweredTextColor(answered: MutableState<Boolean>): Color {
    return if ((this.isCorrect && answered.value) || this.selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.secondary
    }
}