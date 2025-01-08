plugins {
    alias(libs.plugins.nautical.exam.android.feature.ui)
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
}