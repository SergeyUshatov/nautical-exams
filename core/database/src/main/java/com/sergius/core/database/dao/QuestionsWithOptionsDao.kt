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
            "WHERE subject = :subject " +
            "ORDER BY RANDOM()")
    fun getQuestionsWithOptions(subject: String): List<QuestionWithOptions>

    @Transaction
    @Query("SELECT DISTINCT * " +
            "FROM questionentity q " +
            "WHERE q.subject = :subject " +
            "ORDER BY RANDOM() " +
            "LIMIT :limit")
    fun getQuestionsWithOptions(subject: String, limit: Int): List<QuestionWithOptions>

    @Transaction
    @Query("SELECT DISTINCT * " +
            "FROM questionentity q " +
            "WHERE q.id IN (:questionIds)")
    fun getQuestionsWithOptions(questionIds: List<String>): List<QuestionWithOptions>
}