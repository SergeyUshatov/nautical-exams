plugins {
    alias(libs.plugins.nautical.exam.android.feature.ui)
    alias(libs.plugins.android.junit5)
}

android {
    namespace = "com.sergius.exam.presentation"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.exam.domain)
    implementation(projects.auth.domain)

    implementation(libs.coil.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.timber)

    testImplementation(projects.common.test)

    androidTestImplementation(projects.common.test)
    androidTestImplementation(projects.common.androidTest)
    androidTestImplementation(libs.koin.test)
    androidTestImplementation(libs.koin.test.junit4)
    androidTestImplementation(libs.androidx.test.runner)
}