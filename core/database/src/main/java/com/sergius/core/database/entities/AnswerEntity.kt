package com.sergius.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sergius.core.domain.exam.AnswerOption
import org.bson.types.ObjectId

@Entity
data class AnswerEntity(
    @PrimaryKey(autoGenerate = false)
    val id: String = ObjectId.get().toHexString(),
    val userId: String,
    val answeredAt: Long,
    val questionId: String,
    val questionNumber: Int,
    val selectedOption: AnswerOption?,
    val correctOption: AnswerOption?,
    val examResultId: String
)