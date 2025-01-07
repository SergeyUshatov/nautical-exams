package com.sergius.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sergius.core.domain.exam.ExamSubject
import org.bson.types.ObjectId

@Entity
data class QuestionEntity(
    @PrimaryKey(autoGenerate = false)
    val id: String = ObjectId.get().toHexString(),
    val question: String,
    val subject: ExamSubject,
    val examId: String? = null
)