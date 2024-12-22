package com.sergius.core.database.mappers

import com.sergius.core.database.entities.ExamEntity
import com.sergius.core.domain.exam.Exam
import org.bson.types.ObjectId

fun ExamEntity.toExam(): Exam {
    return Exam(
        id = id,
        year = year,
        month = month,
        liberated = liberated,
        examNumber = examNumber,
        category = category
    )
}

fun Exam.toExamEntity(): ExamEntity {
    return ExamEntity(
        id = id ?: ObjectId.get().toHexString(),
        year = year,
        month = month,
        liberated = liberated,
        examNumber = examNumber,
        category = category
    )
}