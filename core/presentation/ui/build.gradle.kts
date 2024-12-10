plugins {
    alias(libs.plugins.nautical.exam.android.library.compose)
}

android {
    namespace = "com.sergius.core.presentation.ui"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.auth.domain)
}