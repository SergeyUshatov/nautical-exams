package com.sergius.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sergius.core.domain.exam.AnswerOption
import org.bson.types.ObjectId

@Entity
data class QuestionOptionEntity(
    @PrimaryKey(autoGenerate = false)
    val id: String = ObjectId.get().toHexString(),
    val option: AnswerOption,
    val optionText: String,
    val isCorrect: Boolean,
    val questionId: String? = null
)
