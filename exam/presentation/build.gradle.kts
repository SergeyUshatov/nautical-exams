plugins {
    alias(libs.plugins.sergius.android.feature.ui)
    alias(libs.plugins.android.junit5)
    alias(libs.plugins.sergius.android.library.jacoco)
}

android {
    namespace = "com.sergius.exam.presentation"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.exam.domain)
    implementation(projects.auth.domain)
    implementation(projects.admob.data)
    implementation(projects.admob.domain)
    implementation(projects.admob.presentation)
    implementation(projects.billing.data)
    implementation(projects.billing.domain)
    implementation(projects.billing.presentation)

    implementation(libs.coil.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.timber)
    implementation(libs.kotlinx.datetime)
    implementation(libs.androidx.browser)

    testImplementation(projects.common.test)

    androidTestImplementation(projects.common.test)
    androidTestImplementation(projects.common.androidTest)
    androidTestImplementation(libs.koin.test)
    androidTestImplementation(libs.koin.test.junit4)
    androidTestImplementation(libs.androidx.test.runner)
}