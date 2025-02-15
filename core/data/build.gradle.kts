plugins {
    alias(libs.plugins.nautical.exam.android.library)
    alias(libs.plugins.nautical.exam.jvm.ktor)
}

android {
    namespace = "com.sergius.core.data"
}

dependencies {
    implementation(libs.timber)
    implementation(libs.bundles.koin)
    api(libs.androidx.datastore)
    api(libs.androidx.datastore.preferences)

    implementation(projects.core.domain)
    implementation(projects.core.database)
}