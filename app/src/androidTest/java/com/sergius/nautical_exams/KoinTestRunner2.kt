package com.sergius.nautical_exams

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner

class KoinTestRunner2: AndroidJUnitRunner() {
    override fun newApplication(
        cl: ClassLoader?,
        className: String?,
        context: Context?
    ): Application? {
        println("Creating KoinTestApplication AAAAAAAAAAAAAAAA2")
        return super.newApplication(cl, KoinTestApplication2::class.java.name, context)
    }
}