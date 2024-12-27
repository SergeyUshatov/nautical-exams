package com.sergius.core.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import com.sergius.core.database.dao.AnswerDao
import com.sergius.core.database.dao.ExamDao
import com.sergius.core.database.dao.ExamWithQuestionsDao
import com.sergius.core.database.dao.OptionDao
import com.sergius.core.database.dao.QuestionDao
import com.sergius.core.database.dao.QuestionsWithOptionsDao
import com.sergius.core.database.entities.AnswerEntity
import com.sergius.core.database.entities.ExamEntity
import com.sergius.core.database.entities.QuestionEntity
import com.sergius.core.database.entities.QuestionOptionEntity

@Database(
    entities = [
        ExamEntity::class,
        QuestionEntity::class,
        QuestionOptionEntity::class,
        AnswerEntity::class,
    ],
    version = 1,
    exportSchema = true
)
abstract class ExamDatabase : RoomDatabase() {
    abstract val examDao: ExamDao
    abstract val questionDao: QuestionDao
    abstract val optionDao: OptionDao
    abstract val examWithQuestionsDao: ExamWithQuestionsDao
    abstract val questionsWithOptionsDao: QuestionsWithOptionsDao
    abstract val answerDao: AnswerDao
}