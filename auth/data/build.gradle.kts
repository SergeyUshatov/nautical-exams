plugins {
    alias(libs.plugins.sergius.android.library)
    alias(libs.plugins.sergius.jvm.ktor)
    alias(libs.plugins.sergius.android.library.jacoco)
}

android {
    namespace = "com.sergius.auth.data"
}

dependencies {
    implementation(libs.timber)
    implementation(libs.bundles.koin)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.auth.ktx)
    implementation(libs.androidx.credentials)
    implementation(libs.googleid)
    implementation(libs.google.gms.play.services.auth)

    implementation(projects.auth.domain)
    implementation(projects.core.domain)
    implementation(projects.core.data)

    testImplementation(libs.junit)
}