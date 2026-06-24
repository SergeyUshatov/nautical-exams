package com.sergius.nautical.exams.ext

import com.sergius.core.domain.exam.Question

fun List<Question>.findQuestion(question: String, options: List<String>): Question {
    return first { it.question == question &&
            it.options.map { opt -> opt.optionText }.containsAll(options)
    }
}

fun List<Question>.randomIncorrectOption(question: String, options: List<String>): String {
    return findQuestion(question, options)
        .options
        .filter { !it.isCorrect }
        .random()
        .optionText
}

fun List<Question>.correctOption(question: String, options: List<String>): String {
    return findQuestion(question, options)
        .options
        .first { it.isCorrect }
        .optionText
}

fun List<Question>.optionsOf(question: String, options: List<String>): List<String> {
    return findQuestion(question, options)
        .options.map { it.optionText }
}

fun List<Question>.numbers(): List<String> {
    return (1..size).map { it.toString() }
}