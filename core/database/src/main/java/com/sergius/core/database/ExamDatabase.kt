package com.sergius.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sergius.core.database.dao.ExamDao
import com.sergius.core.database.entities.ExamEntity

@Database(
    entities = [ExamEntity::class],
    version = 1,
    exportSchema = true
)
abstract class ExamDatabase: RoomDatabase() {
    abstract val examDao: ExamDao
}