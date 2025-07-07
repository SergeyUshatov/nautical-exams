plugins {
    alias(libs.plugins.sergius.android.library)
    alias(libs.plugins.sergius.android.room)
    alias(libs.plugins.sergius.android.library.jacoco)
}

android {
    namespace = "com.sergius.core.database"
}

dependencies {
    implementation(libs.bundles.koin)
    implementation(libs.org.mongodb.bson)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.firestore)

    implementation(projects.core.domain)
}