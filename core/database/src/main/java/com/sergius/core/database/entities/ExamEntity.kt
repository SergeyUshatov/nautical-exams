package com.sergius.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Month
import java.util.UUID

@Entity
data class ExamEntity(
    @PrimaryKey(autoGenerate = false)
    val id: String = UUID.randomUUID().toString(),
    val year: Int,
    val month: Month,
    val liberated: Boolean,
    val categoryId: String,
    val examNumber: String
)
