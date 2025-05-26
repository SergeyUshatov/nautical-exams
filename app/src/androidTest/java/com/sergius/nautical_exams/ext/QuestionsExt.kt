package com.sergius.nautical_exams.ext

import com.sergius.core.domain.exam.Question

fun List<Question>.findQuestion(question: String): Question {
    return first { it.question == question }
}

fun List<Question>.randomIncorrectOption(question: String): String {
    return findQuestion(question)
        .options
        .filter { !it.isCorrect }
        .random()
        .optionText
}

fun List<Question>.correctOption(question: String): String {
    return findQuestion(question)
        .options
        .first { it.isCorrect }
        .optionText
}

fun List<Question>.optionsOf(question: String): List<String> {
    return findQuestion(question)
        .options.map { it.optionText }
}

fun List<Question>.numbers(): List<String> {
    return (1..size).map { it.toString() }
}