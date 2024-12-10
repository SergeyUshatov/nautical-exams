plugins {
    alias(libs.plugins.nautical.exam.android.feature.ui)
}

android {
    namespace = "com.sergius.auth.presentation"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.auth.domain)
}