package com.sergius.core.presentation.ui

import androidx.compose.ui.graphics.Color
import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedCorrect
import com.sergius.core.presentation.designsystem.NauticalExamsSelectedIncorrect

data class QuestionOptionUiDto(
    val id: String,
    val answerOption: AnswerOption,
    val optionText: String,
    val isCorrect: Boolean,
    var selected: Boolean
)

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