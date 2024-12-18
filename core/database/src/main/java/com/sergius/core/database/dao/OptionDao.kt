package com.sergius.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.sergius.core.database.entities.QuestionOptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OptionDao {

    @Upsert
    suspend fun upsertOption(option: QuestionOptionEntity)

    @Upsert
    suspend fun upsertOptions(options: List<QuestionOptionEntity>)

    @Query("SELECT * FROM QuestionOptionEntity WHERE id = :id")
    suspend fun getOption(id: String): QuestionOptionEntity

    @Query("SELECT * FROM QuestionOptionEntity WHERE questionId = :questionIid")
    fun getOptions(questionIid: String): Flow<List<QuestionOptionEntity>>

    @Query("DELETE FROM QuestionOptionEntity WHERE id = :id")
    suspend fun deleteOption(id: String)

    @Query("DELETE FROM QuestionOptionEntity")
    suspend fun deleteAll()
}