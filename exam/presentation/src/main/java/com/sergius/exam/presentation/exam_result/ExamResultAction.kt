package com.sergius.exam.presentation.exam_result

sealed interface ExamResultAction {
    data object OnBackClick : ExamResultAction
}