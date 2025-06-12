plugins {
    alias(libs.plugins.sergius.android.library)
    alias(libs.plugins.android.junit5)
}

android {
    namespace = "com.sergius.nautical.exams.admob.data"
}

dependencies {
    api(libs.google.gms.ads)

    implementation(projects.admob.domain)
    implementation(projects.core.domain)

    implementation(libs.google.gms.ads)
    implementation(libs.bundles.koin)
    implementation(libs.timber)

    testImplementation(projects.common.test)
}