package com.sergius.nautical_exams.ext

import com.sergius.core.domain.exam.Question

fun List<Question>.randomIncorrectOption(question: String): String {
    return first { it.question == question }
        .options
        .filter { !it.isCorrect }
        .random()
        .optionText
}

fun List<Question>.correctOption(question: String): String {
    return first { it.question == question }
        .options
        .first { it.isCorrect }
        .optionText
}

fun List<Question>.optionsOf(question: String): List<String> {
    return first { it.question == question }
        .options.map { it.optionText }
}

fun List<Question>.numbers(): List<String> {
    return (1..size).map { it.toString() }
}