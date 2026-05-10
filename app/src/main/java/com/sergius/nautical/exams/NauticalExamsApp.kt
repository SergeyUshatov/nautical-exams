package com.sergius.nautical.exams

import android.app.Application
import com.sergius.admob.data.di.rewardedAdmobDataModule
import com.sergius.auth.data.di.authModule
import com.sergius.auth.presentation.di.signInModule
import com.sergius.billing.data.di.billingDataModule
import com.sergius.billing.presentation.di.billingModule
import com.sergius.core.data.di.coreDataModule
import com.sergius.core.database.di.databaseModule
import com.sergius.exam.presentation.document.di.documentModule
import com.sergius.exam.presentation.exam_by_subject.di.examBySubjectModule
import com.sergius.exam.presentation.exam_result.di.examResultModule
import com.sergius.exam.presentation.exams_by_subject_overview.di.examsBySubjectOverviewModule
import com.sergius.exam.presentation.settings.di.settingsModule
import com.sergius.exam.presentation.simulate_exam.di.simulateExamModule
import com.sergius.exam.presentation.simulate_exam_overview.di.simulateExamOverviewModule
import com.sergius.exam.presentation.store.di.storeModule
import com.sergius.firestore.data.di.firestoreModule
import com.sergius.nautical.exams.di.appModule
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import timber.log.Timber

class NauticalExamsApp: Application() {

    val dispatcher: CoroutineDispatcher = Dispatchers.IO
    val applicationScope = CoroutineScope(SupervisorJob() + dispatcher)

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
                authModule,
                signInModule,
                coreDataModule,
                databaseModule,
                firestoreModule,
                examsBySubjectOverviewModule,
                examBySubjectModule,
                simulateExamOverviewModule,
                simulateExamModule,
                examResultModule,
                settingsModule,
                documentModule,
                billingDataModule,
                billingModule,
                storeModule,
                rewardedAdmobDataModule
            )
        }
    }
}