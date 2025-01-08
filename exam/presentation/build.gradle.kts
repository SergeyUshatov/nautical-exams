plugins {
    alias(libs.plugins.nautical.exam.android.feature.ui)
}

android {
    namespace = "com.sergius.exam.presentation"
}

dependencies {
    implementation(libs.coil.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.timber)

    implementation(projects.core.domain)
    implementation(projects.exam.domain)
    implementation(projects.auth.domain)
}