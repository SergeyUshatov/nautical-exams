package com.sergius.exam.presentation.actions

sealed interface ExamAction {
    data object OnCompleteExamClick: ExamAction
    data object OnQuestionOptionClick: ExamAction
    data object OnNextQuestionClick: ExamAction
}