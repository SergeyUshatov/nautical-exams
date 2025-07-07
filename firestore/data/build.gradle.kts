plugins {
    alias(libs.plugins.sergius.android.library)
    alias(libs.plugins.sergius.android.library.jacoco)
}

android {
    namespace = "com.sergius.nautical.exams.firestore.data"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.firestore.domain)

    implementation(libs.bundles.koin)
    implementation(libs.timber)
    implementation(platform(libs.firebase.bom))
    implementation(libs.google.gms.play.services.auth)
    implementation(libs.firebase.firestore)
}