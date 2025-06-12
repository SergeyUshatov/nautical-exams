plugins {
    alias(libs.plugins.sergius.android.feature.ui)
}

android {
    namespace = "com.sergius.nautical.exams.admob.presentation"
}

dependencies {
    implementation(projects.admob.data)

    implementation(libs.coil.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.timber)
}