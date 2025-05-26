package com.sergius.exam.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sergius.core.presentation.designsystem.components.QuestionOptionCard
import com.sergius.exam.domain.QuestionOptionUiDto
import com.sergius.exam.presentation.R
import timber.log.Timber

@Composable
fun QuestionOptions(
    options: List<QuestionOptionUiDto>,
    onQuestionChanged: () -> Boolean,
    onOptionClick: (option: QuestionOptionUiDto) -> Unit,
    textColor: @Composable (QuestionOptionUiDto) -> Color,
    backgroundColor: @Composable (QuestionOptionUiDto, shouldShowCorrectOption: MutableState<Boolean>) -> Color,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        var answered by remember { mutableStateOf(false) }
        var showCorrectOption = remember { mutableStateOf(false) }
        if (onQuestionChanged()) {
            Timber.i("Resetting options selection")
            showCorrectOption.value = false
            answered = false
        }

        options.forEach { option ->
            val description = stringResource(R.string.answer_option)
            QuestionOptionCard(
                text = option.optionText,
                textColor = textColor(option),
                onClick = {
                    if (!answered) {
                        option.selected = true
                        showCorrectOption.value = !option.isCorrect
                        onOptionClick(option)
                        answered = true
                    }
                },
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .semantics {
                        contentDescription = description
                    },
                cardColors = CardDefaults.cardColors(containerColor = backgroundColor(option, showCorrectOption))
            )
        }
    }

}