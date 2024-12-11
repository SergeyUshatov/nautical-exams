plugins {
    alias(libs.plugins.nautical.exam.android.library)
}

android {
    namespace = "com.sergius.exam.network"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.exam.domain)
}