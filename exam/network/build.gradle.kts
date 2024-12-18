plugins {
    alias(libs.plugins.nautical.exam.android.library)
    alias(libs.plugins.nautical.exam.jvm.ktor)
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