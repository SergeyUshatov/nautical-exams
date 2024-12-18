package com.sergius.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class ExamCategoryEntity(
    @PrimaryKey(autoGenerate = false)
    val id: String? = null,
    val title: String
)
