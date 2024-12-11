plugins {
    alias(libs.plugins.nautical.exam.android.library)
    alias(libs.plugins.nautical.exam.jvm.ktor)
}

android {
    namespace = "com.sergius.auth.data"
}

dependencies {
    implementation(projects.auth.domain)
    implementation(projects.core.domain)
    implementation(projects.core.data)

    testImplementation(libs.junit)
}