plugins {
    alias(libs.plugins.sergius.android.library)
    alias(libs.plugins.sergius.jvm.ktor)
    alias(libs.plugins.sergius.android.library.jacoco)
}

android {
    namespace = "com.sergius.exam.network"
}

dependencies {
    implementation(libs.bundles.koin)
    implementation(libs.org.mongodb.bson)

    implementation(projects.core.domain)
    implementation(projects.core.data)
}