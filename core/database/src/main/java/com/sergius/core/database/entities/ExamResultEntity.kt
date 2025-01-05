package com.sergius.core.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sergius.core.domain.exam.ExamCategory
import org.bson.types.ObjectId

@Entity(tableName = "exam_result")
data class ExamResultEntity(
    @PrimaryKey(autoGenerate = false)
    val id: String = ObjectId.get().toHexString(),

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    val category: ExamCategory
)