package com.sergius.exam.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.sergius.exam.presentation.components.ext.questionNumberBackgroundColor
import com.sergius.exam.presentation.components.ext.questionNumberBorderColor

@Composable
fun QuestionNumbersRow(
    questionsNumbers: List<QuestionNumberUiDto>,
    question: QuestionUiDto,
    state: LazyListState,
    modifier: Modifier = Modifier,
    description: String = stringResource(R.string.question_numbers)) {
    LazyRow(
        state = state,
        modifier = modifier
            .padding(horizontal = 8.dp)
            .semantics {
                contentDescription = description
            }
    ) {
        itemsIndexed(questionsNumbers) {_, item ->
            val itemDescription = stringResource(R.string.question_number)
            QuestionNumberBox(
                questionNumber = item.questionNumber,
                textColor = if (item.answered) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.secondary
                },
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .background(
                        color = item.questionNumberBackgroundColor(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .semantics {
                        contentDescription = itemDescription
                    },
                borderColor = item.questionNumberBorderColor(question)
            )
        }
    }
}