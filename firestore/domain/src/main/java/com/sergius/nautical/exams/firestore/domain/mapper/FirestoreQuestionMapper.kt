package com.sergius.nautical.exams.firestore.domain.mapper

import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.Question
import com.sergius.core.domain.exam.QuestionOption
import com.sergius.nautical.exams.firestore.domain.FirestoreQuestion
import com.sergius.nautical.exams.firestore.domain.FirestoreQuestionOption

fun FirestoreQuestion.toQuestion(): Question {
    return Question(
        id = id,
        question = question,
        subject = ExamSubject.valueOf(subject),
        options = options.map { it.toQuestionOption() },
    )
}

fun FirestoreQuestionOption.toQuestionOption(): QuestionOption {
    return QuestionOption(
        id = id,
        answerOption = AnswerOption.valueOf(answerOption.name),
        optionText = optionText,
        isCorrect = isCorrect
    )
}
