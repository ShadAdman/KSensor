@file:OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.vanniktechPublish)
}

kotlin {
    android {
        namespace = "com.ksensor.plugins.states.fused.usability"
        compileSdk = 36
        minSdk = 24
    }

    val xcfName = "fusedUsabilityKit"

    iosX64 { binaries.framework { baseName = xcfName } }
    iosArm64 { binaries.framework { baseName = xcfName } }
    iosSimulatorArm64 { binaries.framework { baseName = xcfName } }
    jvm()
    wasmJs { browser() }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core)
            implementation(projects.plugins.states.system.brightness)
            implementation(projects.plugins.states.system.lock)
            implementation(projects.plugins.states.system.powersave)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}
