package com.sergius.exam.presentation.exam_by_subject

sealed interface ExamBySubjectAction {
    data object onCompleteTestClick: ExamBySubjectAction
    data object onQuestionOptionClick: ExamBySubjectAction
    data object onNextQuestionClick: ExamBySubjectAction
}