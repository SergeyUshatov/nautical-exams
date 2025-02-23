package com.sergius.core.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamResultType
import org.bson.types.ObjectId

@Entity(tableName = "exam_result")
data class ExamResultEntity(
    @PrimaryKey(autoGenerate = false)
    val id: String = ObjectId.get().toHexString(),

    val userId: String,

    @ColumnInfo(name = "createdAt")
    val createdAt: Long = System.currentTimeMillis(),

    val category: ExamCategory,
    val type: ExamResultType = ExamResultType.Simulation
)