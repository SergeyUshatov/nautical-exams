plugins {
    alias(libs.plugins.nautical.exam.android.library)
    alias(libs.plugins.nautical.exam.android.room)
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