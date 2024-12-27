package com.sergius.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.sergius.core.database.entities.AnswerEntity

@Dao
interface AnswerDao {

    @Upsert
    fun upsertAnswer(entity: AnswerEntity)

    @Query("SELECT * FROM AnswerEntity WHERE questionId = :questionId")
    fun getAnswerByQuestionId(questionId: String): AnswerEntity?
}