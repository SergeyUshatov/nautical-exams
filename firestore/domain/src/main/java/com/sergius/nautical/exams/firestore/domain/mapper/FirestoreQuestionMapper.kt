package com.sergius.nautical.exams.firestore.domain.mapper

import com.sergius.core.domain.exam.AnswerOption
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.NauticalSubject
import com.sergius.core.domain.exam.Question
import com.sergius.core.domain.exam.QuestionOption
import com.sergius.nautical.exams.firestore.domain.FirestoreQuestion
import com.sergius.nautical.exams.firestore.domain.FirestoreQuestionOption

fun FirestoreQuestion.toQuestion(): Question {
    return Question(
        id = id,
        question = question,
        subject = NauticalSubject.valueOf(subject).toExamSubject(category),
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

fun NauticalSubject.toExamSubject(category: String): ExamSubject {
    val examCategory = ExamCategory.valueOf(category)
    return when (this) {
        NauticalSubject.NOMENCLATURA_NAUTICA -> ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE
        NauticalSubject.ELEMENTOS_DE_AMARRE_Y_FONDEO -> ExamSubject.PNB_PER_MOORING_AND_ANCHORING_ELEMENTS
        NauticalSubject.SEGURIDAD -> ExamSubject.PNB_PER_SAFETY_AT_SEA_SEA
        NauticalSubject.SEGURIDAD_PY -> ExamSubject.PY_SAFETY_AT_SEA
        NauticalSubject.LEGISLATION -> ExamSubject.PNB_PER_LEGISLATION
        NauticalSubject.BALIZAMIENTO -> ExamSubject.PNB_PER_REGULATIONS
        NauticalSubject.REGLAMENTO -> ExamSubject.PNB_PER_INTERNATIONAL_REGULATIONS_PREVENTING_COLLISIONS
        NauticalSubject.MANIOBRA -> ExamSubject.PER_MANEUVERING_AND_NAVIGATION
        NauticalSubject.EMERGENCIAS -> ExamSubject.PER_EMERGENCIES_AT_SEA
        NauticalSubject.METEOROLOGIA -> ExamSubject.PER_METEOROLOGY
        NauticalSubject.NAVIGATION_THEORY -> ExamSubject.PER_NAVIGATION_THEORY
        NauticalSubject.NAVIGATION_THEORY_CY_PY -> if (examCategory == ExamCategory.PY) ExamSubject.PY_NAVIGATION_THEORY else ExamSubject.CY_NAVIGATION_THEORY
        NauticalSubject.NAVIGATION_MAP -> ExamSubject.PER_NAVIGATION_CHART
        NauticalSubject.NAVIGATION_MAP_PY -> ExamSubject.PY_NAVIGATION_CHART
        NauticalSubject.NAVIGATION_CALCULATION -> ExamSubject.CY_NAVIGATION_CALCULATIONS
        NauticalSubject.ENGLISH -> ExamSubject.CY_ENGLISH
    }
}