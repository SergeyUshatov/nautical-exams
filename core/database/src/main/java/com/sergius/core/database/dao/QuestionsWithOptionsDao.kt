package com.sergius.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.sergius.core.database.entities.QuestionWithOptions
import com.sergius.core.domain.exam.ExamSubject

@Dao
interface QuestionsWithOptionsDao {

    @Transaction
    @Query("SELECT DISTINCT * FROM QuestionEntity " +
            "WHERE subject = :subject " +
            "ORDER BY RANDOM()")
    fun getQuestionsWithOptions(subject: ExamSubject): List<QuestionWithOptions>

    @Transaction
    @Query("SELECT DISTINCT * " +
            "FROM questionentity q " +
            "WHERE q.subject = :subject " +
            "ORDER BY RANDOM() " +
            "LIMIT :limit")
    fun getQuestionsWithOptions(subject: ExamSubject, limit: Int): List<QuestionWithOptions>

    @Transaction
    @Query("SELECT DISTINCT * " +
            "FROM questionentity q " +
            "WHERE q.id IN (:questionIds)")
    fun getQuestionsWithOptions(questionIds: List<String>): List<QuestionWithOptions>
}