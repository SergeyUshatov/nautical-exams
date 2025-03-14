package com.sergius.exam.presentation.mappers

import com.sergius.core.domain.exam.ExamHistory
import com.sergius.core.domain.exam.ExamStatus
import com.sergius.exam.domain.ExamHistoryUI
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Long.toDateString(): String {
    val date = Date(this)
    val format = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    return format.format(date)
}

fun ExamHistory.toExamHistoryUI(): ExamHistoryUI {
    return ExamHistoryUI(
        id = id,
        date = date.toDateString(),
        correctAnswers = correctAnswers,
        totalQuestions = totalQuestions,
        status = if (correctAnswers == totalQuestions) ExamStatus.Passed else ExamStatus.Failed,
        onClick = { }

    )
}