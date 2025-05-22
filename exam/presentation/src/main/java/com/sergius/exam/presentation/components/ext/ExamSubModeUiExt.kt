package com.sergius.exam.presentation.components.ext

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.exam.domain.ExamSubModeUi
import com.sergius.exam.presentation.R

@Composable
fun ExamSubModeUi.textValue(): String {
    return when (this.mode) {
        ExamSubMode.ALL_QUESTIONS -> stringResource(R.string.all_questions)
        ExamSubMode.WORK_ON_MISTAKES -> stringResource(R.string.work_on_mistakes)
    }
}