package com.sergius.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class AnswerOptionEntity(
    @PrimaryKey(autoGenerate = false)
    val id: String? = null,
    val option: String,
    val optionText: String,
    val isCorrect: Boolean,
    val questionId: String
)
