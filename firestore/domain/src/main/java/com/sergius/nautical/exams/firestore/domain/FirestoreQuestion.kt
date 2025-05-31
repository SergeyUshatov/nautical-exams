package com.sergius.nautical.exams.firestore.domain

data class FirestoreQuestion(
    var id: String? = null,
    var year: Int,
    var month: String,
    var liberated: Boolean,
    var category: String,
    var examNumber: String,
    var examNumberInt: Int,
    var subject: String,
    var questionNumber: Int,
    var question: String,
    var options: List<FirestoreQuestionOption>
) {
    constructor(): this (
        id = "",
        year = 0,
        month = "",
        liberated = false,
        category = "",
        examNumber = "0",
        examNumberInt = 0,
        subject = "",
        questionNumber = 0,
        question = "",
        options = emptyList(),
    )
}
