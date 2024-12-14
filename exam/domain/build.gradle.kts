plugins {
    alias(libs.plugins.nautical.exam.jvm.library)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    implementation(project(":core:domain"))
}