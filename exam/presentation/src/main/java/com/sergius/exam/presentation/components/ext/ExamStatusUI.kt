package com.sergius.exam.presentation.components.ext

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.exam.presentation.R

@Composable
fun ExamStatus.textValue(): String {
    return when(this) {
        ExamStatus.Failed -> stringResource(R.string.failed)
        ExamStatus.Passed -> stringResource(R.string.passed)
        ExamStatus.NotStarted -> stringResource(R.string.not_started)
    }
}