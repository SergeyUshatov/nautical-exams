plugins {
    alias(libs.plugins.nautical.exam.android.library)
    alias(libs.plugins.nautical.exam.android.room)
}

android {
    namespace = "com.sergius.core.database"
}

dependencies {
    implementation(projects.core.domain)
}