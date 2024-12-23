package com.sergius.exam.domain

data class ExamSubjectUi(
    val subject: String,
    val onClick: () -> Unit = {}
)