plugins {
    alias(libs.plugins.nautical.exam.android.library)
    alias(libs.plugins.nautical.exam.jvm.ktor)
}

android {
    namespace = "com.sergius.core.data"

    defaultConfig {
        testInstrumentationRunner = "com.sergius.common.android_test.KoinTestRunner"
    }
    packaging {
        resources.excludes.addAll(
            listOf(
                "META-INF/LICENSE.md",
                "META-INF/LICENSE-notice.md",
            )
        )
    }
}

dependencies {
    implementation(libs.timber)
    implementation(libs.bundles.koin)
    api(libs.androidx.datastore)
    api(libs.androidx.datastore.preferences)

    implementation(projects.core.domain)
    implementation(projects.core.database)

    androidTestImplementation(projects.common.androidTest)
//    androidTestImplementation(libs.awaitility) {
//        exclude(group = "org.hamcrest")
//    }

    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    androidTestImplementation(libs.firebase.testlab)
    androidTestImplementation(libs.mockk.android)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.uiautomator)
    androidTestImplementation(libs.androidx.test.orchestrator)
}