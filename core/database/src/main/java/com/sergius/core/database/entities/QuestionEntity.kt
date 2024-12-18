package com.sergius.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class QuestionEntity(
    @PrimaryKey(autoGenerate = false)
    val id: String? = null,
    val questionNumber: Int,
    val question: String,
    val subjectId: String
)