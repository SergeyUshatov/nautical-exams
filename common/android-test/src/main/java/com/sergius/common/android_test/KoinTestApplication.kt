package com.sergius.common.android_test

import android.app.Application
import androidx.test.platform.app.InstrumentationRegistry
import com.sergius.core.data.di.coreDataModule
import com.sergius.exam.presentation.exam_by_subject.di.examBySubjectModule
import com.sergius.exam.presentation.exam_result.di.examResultModule
import com.sergius.exam.presentation.exams_by_subject_overview.di.examsBySubjectOverviewModule
import com.sergius.exam.presentation.settings.di.settingsModule
import com.sergius.exam.presentation.simulate_exam.di.simulateExamModule
import com.sergius.exam.presentation.simulate_exam_overview.di.simulateExamOverviewModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin

class KoinTestApplication : Application() {
    val testApplicationScope = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(InstrumentationRegistry.getInstrumentation().targetContext.applicationContext)
            modules(
                coreDataModule,
                examsBySubjectOverviewModule,
                examBySubjectModule,
                simulateExamOverviewModule,
                simulateExamModule,
                examResultModule,
                settingsModule
            )
        }
    }
}