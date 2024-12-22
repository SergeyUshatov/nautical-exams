package com.sergius.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.sergius.core.database.entities.QuestionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {

    @Upsert
    suspend fun upsertQuestion(question: QuestionEntity)

    @Query("SELECT * FROM QuestionEntity WHERE id = :id")
    suspend fun getQuestion(id: String): QuestionEntity

    @Query("SELECT * FROM QuestionEntity")
    fun getQuestion(): Flow<List<QuestionEntity>>

    @Query("DELETE FROM QuestionEntity WHERE id = :id")
    suspend fun deleteQuestion(id: String)

    @Query("DELETE FROM QuestionEntity")
    suspend fun deleteAllQuestions()
}