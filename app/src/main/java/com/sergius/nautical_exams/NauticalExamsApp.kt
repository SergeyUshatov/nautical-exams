package com.sergius.nautical_exams

import android.app.Application
import com.sergius.core.database.di.databaseModule
import com.sergius.exam.presentation.exams_overview.di.examsOverViewModule
import com.sergius.nautical_exams.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import timber.log.Timber

class NauticalExamsApp: Application() {

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        startKoin {
            androidLogger()
            androidContext(this@NauticalExamsApp)
            modules(
                appModule,
                examsOverViewModule,
                databaseModule
            )
        }
    }
}