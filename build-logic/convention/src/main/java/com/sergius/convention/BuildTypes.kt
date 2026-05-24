package com.sergius.convention

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.BuildType
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.LibraryExtension
import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import kotlin.run

internal fun Project.configureBuildTypes(
    commonExtension: CommonExtension,
    extensionType: ExtensionType
) {
    commonExtension.run {
        when (this) {
            is ApplicationExtension -> buildFeatures { buildConfig = true }
            is LibraryExtension -> buildFeatures { buildConfig = true }
        }

        val apiKey = gradleLocalProperties(rootDir, providers).getProperty("API_KEY")
        val baseUrl = gradleLocalProperties(rootDir, providers).getProperty("BASE_URL")
        val useEmulator = gradleLocalProperties(rootDir, providers).getProperty("USE_EMULATOR")
        val authEmulatorHost = gradleLocalProperties(rootDir, providers).getProperty("AUTH_EMULATOR_HOST")
        val authEmulatorPort = gradleLocalProperties(rootDir, providers).getProperty("AUTH_EMULATOR_PORT")
        val firestoreEmulatorHost = gradleLocalProperties(rootDir, providers).getProperty("FIRESTORE_EMULATOR_HOST")
        val firestoreEmulatorPort = gradleLocalProperties(rootDir, providers).getProperty("FIRESTORE_EMULATOR_PORT")
        val adCooldownPeriod = gradleLocalProperties(rootDir, providers).getProperty("AD_COOLDOWN_PERIOD")
        val appMinEngagementScore = gradleLocalProperties(rootDir, providers).getProperty("APP_MIN_ENGAGEMENT_SCORE")
        val adOpportunityThreshold = gradleLocalProperties(rootDir, providers).getProperty("AD_OPPORTUNITY_THRESHOLD")

        val props = mapOf(
            "baseUrl" to baseUrl,
            "useEmulator" to (useEmulator == "true"),
            "authEmulatorHost" to authEmulatorHost,
            "authEmulatorPort" to authEmulatorPort.toInt(),
            "firestoreEmulatorHost" to firestoreEmulatorHost,
            "firestoreEmulatorPort" to firestoreEmulatorPort.toInt(),
            "adCooldownPeriod" to adCooldownPeriod.toLong(),
            "appMinEngagementScore" to appMinEngagementScore.toInt(),
            "adOpportunityThreshold" to adOpportunityThreshold.toInt(),
        )

        when (extensionType) {
            ExtensionType.APPLICATION -> {
                (this as ApplicationExtension).buildTypes {
                    debug {
                        configureDebugBuildType(apiKey)
                        configureDebugBuildType(props)
//                            enableAndroidTestCoverage = true
                        enableUnitTestCoverage = true
                    }

                    release {
                        configureReleaseBuildType(commonExtension, apiKey)
                    }
                }
            }

            ExtensionType.LIBRARY -> {
                (this as LibraryExtension).buildTypes {
                    debug {
                        configureDebugBuildType(apiKey)
                        configureDebugBuildType(props)
                    }

                    release {
                        configureReleaseBuildType(commonExtension, apiKey)
                        configureReleaseBuildType(props)
                    }
                }
            }
        }
    }
}

private fun BuildType.configureDebugBuildType(props: Map<String, Any>) {
    buildConfigField("String", "BASE_URL", "\"${props["baseUrl"]}\"")
    buildConfigField("Boolean", "USE_EMULATOR", "${props["useEmulator"]}")
    buildConfigField("String", "AUTH_EMULATOR_HOST", "\"${props["authEmulatorHost"]}\"")
    buildConfigField("Integer", "AUTH_EMULATOR_PORT", "${props["authEmulatorPort"]}")
    buildConfigField("String", "FIRESTORE_EMULATOR_HOST", "\"${props["firestoreEmulatorHost"]}\"")
    buildConfigField("Integer", "FIRESTORE_EMULATOR_PORT", "${props["firestoreEmulatorPort"]}")
    buildConfigField("Long", "AD_COOLDOWN_PERIOD", "${props["adCooldownPeriod"]}L")
    buildConfigField("Integer", "APP_MIN_ENGAGEMENT_SCORE", "${props["appMinEngagementScore"]}")
    buildConfigField("Integer", "AD_OPPORTUNITY_THRESHOLD", "${props["adOpportunityThreshold"]}")
}

private fun BuildType.configureDebugBuildType(apiKey: String) {
    buildConfigField("String", "API_KEY", "\"$apiKey\"")
    buildConfigField("String", "BASE_URL", "\"http://192.168.5.45:8080\"")
}

private fun BuildType.configureReleaseBuildType(props: Map<String, Any>) {
    buildConfigField("Boolean", "USE_EMULATOR", "false")
    buildConfigField("String", "AUTH_EMULATOR_HOST", "\"http://localhost\"")
    buildConfigField("Integer", "AUTH_EMULATOR_PORT", "8081")
    buildConfigField("String", "FIRESTORE_EMULATOR_HOST", "\"http://localhost\"")
    buildConfigField("Integer", "FIRESTORE_EMULATOR_PORT", "8082")
    buildConfigField("Long", "AD_COOLDOWN_PERIOD", "${props["adCooldownPeriod"]}L")
    buildConfigField("Integer", "APP_MIN_ENGAGEMENT_SCORE", "${props["appMinEngagementScore"]}")
    buildConfigField("Integer", "AD_OPPORTUNITY_THRESHOLD", "${props["adOpportunityThreshold"]}")
}

private fun BuildType.configureReleaseBuildType(
    commonExtension: CommonExtension,
    apiKey: String
) {
    buildConfigField("String", "API_KEY", "\"$apiKey\"")
    buildConfigField("String", "BASE_URL", "\"http://192.168.5.45:8080\"")

    ndk {
        debugSymbolLevel = "FULL"
    }

    isMinifyEnabled = true
    val defaultFile = "proguard-android-optimize.txt"
    val defaultProguardFile = when (commonExtension) {
        is ApplicationExtension -> commonExtension.getDefaultProguardFile(defaultFile)
        is LibraryExtension -> commonExtension.getDefaultProguardFile(defaultFile)
        else -> null
    }
    val files = "proguard-rules.pro"
    if (defaultProguardFile != null) {
        proguardFiles(defaultProguardFile, files)
    } else {
        proguardFiles(files)
    }
}