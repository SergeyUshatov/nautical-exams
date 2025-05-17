plugins {
    alias(libs.plugins.nautical.exam.android.library)
}

android {
    namespace = "com.sergius.common.android_test"
}

dependencies {
    api(libs.androidx.junit)
    api(libs.androidx.test.runner)
    api(libs.koin.android)
    api(libs.koin.test)
    api(libs.koin.test.junit4)
    api(libs.google.truth)
    api(libs.androidx.navigation.testing)

    implementation(projects.core.data)
    implementation(projects.core.domain)
    implementation(projects.exam.presentation)

    implementation(libs.androidx.junit)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.koin.test)
    androidTestImplementation(libs.koin.test.junit4)
}