package com.sergius.core.database.views

import androidx.room.DatabaseView
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamResultType

@DatabaseView(
    "SELECT r.id as resultId, r.created_at as date, r.category, r.type, " +
    "count(a.id) as totalQuestions, " +
    "sum(case when a.selectedOption = a.correctOption then 1 else 0 end)  as correctAnswers " +
    "FROM exam_result r join answerentity a on r.id = a.examResultId " +
    "GROUP BY r.id " +
    "ORDER BY created_at DESC"
)
data class ExamResultHistoryView(
    val resultId: String,
    val date: Long,
    val category: ExamCategory,
    val type: ExamResultType,
    val totalQuestions: Int,
    val correctAnswers: Int,
)
