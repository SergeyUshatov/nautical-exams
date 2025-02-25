package com.sergius.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sergius.core.database.dao.AnswerDao
import com.sergius.core.database.dao.ExamDao
import com.sergius.core.database.dao.ExamResultDao
import com.sergius.core.database.dao.ExamResultWithAnswers
import com.sergius.core.database.dao.ExamWithQuestionsDao
import com.sergius.core.database.dao.OptionDao
import com.sergius.core.database.dao.QuestionDao
import com.sergius.core.database.dao.QuestionsWithOptionsDao
import com.sergius.core.database.dao.UserDao
import com.sergius.core.database.entities.AnswerEntity
import com.sergius.core.database.entities.ExamEntity
import com.sergius.core.database.entities.ExamResultEntity
import com.sergius.core.database.entities.QuestionEntity
import com.sergius.core.database.entities.QuestionOptionEntity
import com.sergius.core.database.entities.UserEntity
import com.sergius.core.database.views.ExamResultHistoryView

@Database(
    entities = [
        ExamEntity::class,
        UserEntity::class,
        QuestionEntity::class,
        QuestionOptionEntity::class,
        AnswerEntity::class,
        ExamResultEntity::class
    ],
    views = [
        ExamResultHistoryView::class
    ],
    version = 1,
    exportSchema = true
)
abstract class ExamDatabase : RoomDatabase() {
    abstract val examDao: ExamDao
    abstract val userDao: UserDao
    abstract val questionDao: QuestionDao
    abstract val optionDao: OptionDao
    abstract val examWithQuestionsDao: ExamWithQuestionsDao
    abstract val questionsWithOptionsDao: QuestionsWithOptionsDao
    abstract val answerDao: AnswerDao
    abstract val examResultDao: ExamResultDao
    abstract val examResultWithAnswers: ExamResultWithAnswers
}