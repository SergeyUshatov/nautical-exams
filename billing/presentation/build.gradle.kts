plugins {
    alias(libs.plugins.sergius.android.feature.ui)
}

android {
    namespace = "com.sergius.billing.presentation"
}

dependencies {
    implementation(projects.billing.data)

    implementation(libs.coil.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.timber)
}