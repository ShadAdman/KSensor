@file:OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.vanniktechPublish)
}

kotlin {
    android {
        namespace = "com.ksensor.plugins.states.fused"
        compileSdk = 36
        minSdk = 24
    }

    val xcfName = "fusedStateKit"

    iosX64 { binaries.framework { baseName = xcfName } }
    iosArm64 { binaries.framework { baseName = xcfName } }
    iosSimulatorArm64 { binaries.framework { baseName = xcfName } }
    jvm()
    wasmJs { browser() }

    sourceSets {
        commonMain.dependencies {
            api(projects.core)
            api(projects.plugins.states.fused.media)
            api(projects.plugins.states.fused.network)
            api(projects.plugins.states.fused.usability)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}
