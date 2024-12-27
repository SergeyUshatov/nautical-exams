package com.sergius.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sergius.core.domain.exam.AnswerOption
import org.bson.types.ObjectId

@Entity
data class AnswerEntity(
    @PrimaryKey(autoGenerate = false)
    val id: String = ObjectId.get().toHexString(),
    val questionId: String,
    val question: String,
    val selectedOption: AnswerOption
)