package com.sergius.common.test

import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.extension.AfterEachCallback
import org.junit.jupiter.api.extension.BeforeEachCallback

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class MainCoroutineExtension (
    val testDispatcher: TestDispatcher = StandardTestDispatcher()
): BeforeEachCallback, AfterEachCallback {

    override fun beforeEach(context: org.junit.jupiter.api.extension.ExtensionContext?) {
        kotlinx.coroutines.Dispatchers.setMain(testDispatcher)
    }

    override fun afterEach(context: org.junit.jupiter.api.extension.ExtensionContext?) {
        kotlinx.coroutines.Dispatchers.resetMain()
    }
}