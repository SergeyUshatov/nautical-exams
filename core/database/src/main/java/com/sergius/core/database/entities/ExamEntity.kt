package com.sergius.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sergius.core.domain.exam.ExamCategory
import org.bson.types.ObjectId
import java.time.Month

@Entity
data class ExamEntity(
    @PrimaryKey(autoGenerate = false)
    val id: String = ObjectId.get().toHexString(),
    val year: Int,
    val month: Month,
    val liberated: Boolean,
    val category: ExamCategory,
    val examNumber: Int
)
