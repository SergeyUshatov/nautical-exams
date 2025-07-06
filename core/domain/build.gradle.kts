plugins {
    alias(libs.plugins.sergius.jvm.library)
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.core)
}