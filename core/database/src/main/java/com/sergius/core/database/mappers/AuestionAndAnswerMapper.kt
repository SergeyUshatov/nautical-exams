package com.sergius.core.database.mappers

import com.sergius.core.database.entities.QuestionAndAnswerEntity
import com.sergius.core.database.entities.QuestionCountBySubjectEntity
import com.sergius.core.domain.exam.QuestionAndAnswer
import com.sergius.core.domain.exam.QuestionCountBySubject

fun QuestionAndAnswerEntity.toQuestionAndAnswer(): QuestionAndAnswer {
    return QuestionAndAnswer(
        question = this.question.toQuestion(),
        answer = this.answer.toAnswer(),
        options = this.options.map { it.toQuestionOption() },
    )
}

fun QuestionCountBySubjectEntity.toQuestionCountBySubject(): QuestionCountBySubject {
    return QuestionCountBySubject(
        subject = this.subject,
        count = this.count
    )
}