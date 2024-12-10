plugins {
    alias(libs.plugins.nautical.exam.android.library)
    alias(libs.plugins.nautical.exam.jvm.ktor)
}

android {
    namespace = "com.sergius.exam.data"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.database)
    implementation(projects.exam.domain)
}