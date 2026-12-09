@file:OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.vanniktechPublish)
}

base {
    archivesName.set("ksensor-states-fused")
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
            api(project(":plugins:states:fused:media"))
            api(project(":plugins:states:fused:fusednetwork"))
            api(project(":plugins:states:fused:usability"))
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

afterEvaluate {
    tasks.matching { it.name == "mergeAndroidMainNativeLibs" }.configureEach {
        val jniTask = tasks.findByName("mergeAndroidMainJniLibFolders")
        if (jniTask != null) dependsOn(jniTask)

        val mediaTask = rootProject.findProject(":plugins:states:fused:media")?.tasks?.findByName("mergeAndroidMainJniLibFolders")
        if (mediaTask != null) dependsOn(mediaTask)
        val networkTask = rootProject.findProject(":plugins:states:fused:network")?.tasks?.findByName("mergeAndroidMainJniLibFolders")
        if (networkTask != null) dependsOn(networkTask)
        val usabilityTask = rootProject.findProject(":plugins:states:fused:usability")?.tasks?.findByName("mergeAndroidMainJniLibFolders")
        if (usabilityTask != null) dependsOn(usabilityTask)
    }
}

