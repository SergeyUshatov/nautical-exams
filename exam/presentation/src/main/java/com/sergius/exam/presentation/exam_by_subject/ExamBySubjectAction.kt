package com.sergius.exam.presentation.exam_by_subject

sealed interface ExamBySubjectAction {
    data object onStopTestClick: ExamBySubjectAction
    data object onQuestionOptionClick: ExamBySubjectAction
    data object onQuestionNumberClick: ExamBySubjectAction
    data object onNextQuestionClick: ExamBySubjectAction
}