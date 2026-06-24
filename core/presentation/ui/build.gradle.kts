plugins {
    alias(libs.plugins.sergius.android.library.compose)
}

android {
    namespace = "com.sergius.core.presentation.ui"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.auth.domain)

    implementation(libs.androidx.compose.ui)
}