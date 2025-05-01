plugins {
    alias(libs.plugins.nautical.exam.android.library)
}

android {
    namespace = "com.sergius.common.test"
}

dependencies {
    implementation(projects.core.domain)

    api(libs.kotlinx.coroutines.test)
    api(libs.junit.jupiter.api)
    api(libs.junit.jupiter.engine)
    api(libs.junit.jupiter.params)
    api(libs.mockk)
    api(libs.cash.turbine)
    api(libs.google.truth)
}