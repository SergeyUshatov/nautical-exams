package com.sergius.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.sergius.core.database.entities.QuestionWithOptions
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionsWithOptionsDao {

    @Transaction
    @Query("SELECT DISTINCT * FROM QuestionEntity " +
            "WHERE subject = :subject ")
    fun getQuestionsWithOptions(subject: String): Flow<List<QuestionWithOptions>>
}