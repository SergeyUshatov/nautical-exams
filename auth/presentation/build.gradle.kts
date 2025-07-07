plugins {
    alias(libs.plugins.sergius.android.feature.ui)
    alias(libs.plugins.android.junit5)
    alias(libs.plugins.sergius.android.library.jacoco)
}

android {
    namespace = "com.sergius.auth.presentation"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.auth.domain)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.auth.ktx)
    implementation(libs.androidx.credentials)
    implementation(libs.googleid)
    implementation(libs.google.gms.play.services.auth)

    testImplementation(projects.common.test)
}