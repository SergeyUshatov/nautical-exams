package com.sergius.nautical.exams

import android.app.Application
import androidx.test.platform.app.InstrumentationRegistry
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
import com.sergius.nautical.exams.di.testAdmobDataModule
import com.sergius.nautical.exams.di.testAppModule
import com.sergius.nautical.exams.di.testRewardedAdmobDataModule
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin

class KoinTestApplication2 : Application() {
    val dispatcher: CoroutineDispatcher = Dispatchers.IO
    val testApplicationScope = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(InstrumentationRegistry.getInstrumentation().targetContext.applicationContext)
            modules(
                testAppModule,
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
                testRewardedAdmobDataModule
            )
        }
    }
}