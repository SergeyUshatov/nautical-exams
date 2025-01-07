package com.sergius.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.sergius.core.database.entities.AnswerEntity
import com.sergius.core.domain.exam.ExamResultId
import com.sergius.core.domain.exam.QuestionId

@Dao
interface AnswerDao {

    @Upsert
    fun upsertAnswer(entity: AnswerEntity)

    @Upsert
    fun upsertAnswers(entities: List<AnswerEntity>)

    @Query("SELECT * FROM AnswerEntity WHERE questionId = :questionId")
    fun getAnswerByQuestionId(questionId: QuestionId): AnswerEntity?

    @Query("SELECT * FROM AnswerEntity WHERE questionId = :questionId AND examResultId = :examResultId")
    fun getAnswerByQuestionId(questionId: QuestionId, examResultId: ExamResultId): AnswerEntity?

    @Query("DELETE FROM answerentity")
    fun deleteAnswers()
}