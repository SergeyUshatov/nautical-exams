package com.sergius.exam.presentation.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sergius.core.presentation.designsystem.components.QuestionNumberBox
import com.sergius.exam.domain.QuestionNumberUiDto
import com.sergius.exam.domain.QuestionUiDto
import com.sergius.exam.presentation.R
import com.sergius.exam.presentation.questionNumberBackgroundColor
import com.sergius.exam.presentation.questionNumberBorderColor

@Composable
fun QuestionNumbersRow(
    questionsNumbers: List<QuestionNumberUiDto>,
    question: QuestionUiDto,
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
    description: String = stringResource(R.string.question_numbers)) {
    Row(
        modifier = modifier
            .horizontalScroll(scrollState)
            .padding(horizontal = 8.dp)
            .semantics {
                contentDescription = description
            }
    ) {
        questionsNumbers.forEach {
            val itemDescription = stringResource(R.string.question_number)
            QuestionNumberBox(
                questionNumber = it.questionNumber,
                textColor = if (it.answered) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.secondary
                },
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .background(
                        color = it.questionNumberBackgroundColor(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .semantics {
                        contentDescription = itemDescription
                    },
                borderColor = it.questionNumberBorderColor(question)
            )
        }
    }
}