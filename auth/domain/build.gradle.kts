plugins {
    alias(libs.plugins.nautical.exam.jvm.library)
}

dependencies {
    implementation(projects.core.domain)
}