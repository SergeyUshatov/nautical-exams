package com.sergius.nautical_exams.ext

import androidx.test.platform.app.InstrumentationRegistry

object ResourceUtil {
    fun getStringResource(id: Int): String {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        return context.resources.getString(id)
    }

    fun getStringResource(id: Int, vararg formatArgs: Any): String {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        return context.resources.getString(id, *formatArgs)
    }
}