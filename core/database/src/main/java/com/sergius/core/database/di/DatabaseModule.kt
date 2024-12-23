package com.sergius.core.database.di

import androidx.room.Room
import com.sergius.core.database.ExamDatabase
import com.sergius.core.database.RoomLocalExamDataSource
import com.sergius.core.domain.exam.LocalExamDataSource
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidApplication(),
            ExamDatabase::class.java,
            "exams.db"
        ).build()
    }

    single { get<ExamDatabase>().examDao }
    single { get<ExamDatabase>().questionDao }
    single { get<ExamDatabase>().optionDao }
    single { get<ExamDatabase>().examWithQuestionsDao }
    single { get<ExamDatabase>().questionsWithOptionsDao }

    singleOf(::RoomLocalExamDataSource).bind<LocalExamDataSource>()
}