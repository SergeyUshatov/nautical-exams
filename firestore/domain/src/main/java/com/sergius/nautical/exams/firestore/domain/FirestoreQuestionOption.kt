package com.sergius.nautical.exams.firestore.domain

import com.sergius.core.domain.exam.AnswerOption

data class FirestoreQuestionOption(
    var id: String? = null,
    var answerOption: AnswerOption,
    var optionText: String,
    var isCorrect: Boolean
) {
    constructor(): this(
        id = "",
        answerOption = AnswerOption.A,
        optionText = "",
        isCorrect = false,
    )
}
