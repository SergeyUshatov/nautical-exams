plugins {
    alias(libs.plugins.sergius.android.application.compose)
    alias(libs.plugins.sergius.android.application.jacoco)
    alias(libs.plugins.sergius.jvm.ktor)
    alias(libs.plugins.mapsplatform.secrets.plugin)
    alias(libs.plugins.google.gms.services)
    alias(libs.plugins.firebase.crashlytics)
}

android {
    namespace = "com.sergius.nautical.exams"

    defaultConfig {
        testInstrumentationRunner = "com.sergius.nautical.exams.KoinTestRunner2"
        vectorDrawables {
            useSupportLibrary = true
        }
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
    implementation(libs.google.gms.ads)
    // Coil
    implementation(libs.coil.compose)

    // core
    implementation(libs.kotlinx.datetime)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation(libs.bundles.koin)

    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)
    implementation(platform(libs.firebase.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.material)

    implementation(libs.androidx.lifecycle.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)

    implementation(projects.core.presentation.designsystem)
    implementation(projects.core.presentation.ui)
    implementation(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.core.database)

    implementation(projects.auth.presentation)
    implementation(projects.auth.domain)
    implementation(projects.auth.data)

    implementation(projects.billing.data)
    implementation(projects.billing.domain)
    implementation(projects.billing.presentation)

    implementation(projects.exam.presentation)
    implementation(projects.exam.domain)
    implementation(projects.exam.data)
    implementation(projects.exam.network)
    implementation(projects.firestore.data)
    implementation(projects.admob.data)
    implementation(projects.admob.presentation)

    // Logging
    implementation(libs.timber)

    testImplementation(libs.junit)

    androidTestImplementation(projects.common.androidTest)
    androidTestImplementation(libs.awaitility) {
        exclude(group = "org.hamcrest")
    }

    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.firebase.testlab)
    androidTestImplementation(libs.mockk.android)
    androidTestImplementation(libs.koin.test)
    androidTestImplementation(libs.koin.test.junit4)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.uiautomator)
    androidTestImplementation(libs.androidx.test.orchestrator)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}