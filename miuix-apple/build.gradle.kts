// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

plugins {
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.dokka)
    alias(libs.plugins.kotlinMultiplatform)
    id("module.kotlin-jvm-toolchain")
    id("module.publication")
    id("module.spotless")
}

miuixPublication {
    description.set("Apple-style design language for Miuix")
}

kotlin {
    withSourcesJar(true)

    android {
        buildToolsVersion = BuildConfig.BUILD_TOOLS_VERSION
        compileSdk {
            version =
                release(BuildConfig.COMPILE_SDK) {
                    minorApiLevel = BuildConfig.COMPILE_SDK_MINOR
                }
        }
        minSdk = BuildConfig.MIN_SDK
        namespace = "${BuildConfig.LIBRARY_ID}.apple"
        withHostTest {}
    }

    jvm("desktop")

    iosArm64()
    iosSimulatorArm64()
    macosArm64()

    wasmJs {
        browser()
    }

    js {
        browser()
    }

    applyMiuixSourceSetHierarchy()

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }

        named("desktopTest") {
            dependencies {
                implementation(libs.jetbrains.compose.ui.test)
            }
        }

        commonMain {
            dependencies {
                api(projects.miuixUi)
                api(projects.miuixSquircle)
                implementation(libs.jetbrains.compose.foundation)
            }
        }
    }
}
