plugins {
    alias(libs.plugins.sergius.android.library)
    alias(libs.plugins.android.junit5)
    alias(libs.plugins.sergius.android.library.jacoco)
}

android {
    namespace = "com.sergius.billing.data"
}

dependencies {
    implementation(projects.billing.domain)
    implementation(projects.core.domain)

    implementation(libs.bundles.koin)
    implementation(libs.timber)

    testImplementation(projects.common.test)
}