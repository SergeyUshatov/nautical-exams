package com.sergius.core.database.mappers

import com.sergius.core.database.entities.QuestionOptionEntity
import com.sergius.core.domain.exam.QuestionOption
import org.bson.types.ObjectId

fun QuestionOption.toQuestionOptionEntity(): QuestionOptionEntity {
    return QuestionOptionEntity(
        id = id ?: ObjectId.get().toHexString(),
        option = answerOption,
        optionText = optionText,
        isCorrect = isCorrect
    )
}

fun QuestionOptionEntity.toQuestionOption(): QuestionOption {
    return QuestionOption(
        id = id,
        answerOption = option,
        optionText = optionText,
        isCorrect = isCorrect
    )
}