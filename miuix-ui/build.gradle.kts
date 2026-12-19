// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

plugins {
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.baselineprofile)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.dokka)
    alias(libs.plugins.kotlinMultiplatform)
    id("module.kotlin-jvm-toolchain")
    id("module.publication")
    id("module.spotless")
}

miuixPublication {
    description.set("A UI library for Compose Multiplatform")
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
        namespace = "${BuildConfig.LIBRARY_ID}.ui"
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

        commonMain.dependencies {
            api(projects.miuixCore)
            api(projects.miuixSquircle)
            api(projects.miuixSharedTransition)
            api(libs.jetbrains.compose.foundation)
            implementation(projects.miuixIconsSymbol)
            implementation(libs.androidx.navigationevent)
            implementation(libs.jetbrains.compose.window.size)
            implementation(libs.materialKolor.utilities) // Material Color for Multiplatform
        }
    }
}

baselineProfile {
    filter {
        include("top.yukonga.miuix.kmp.**")
    }
}

fun baselineProfilePath(module: String): Provider<String> =
    providers.provider {
        rootProject.layout.projectDirectory
            .file("$module/src/androidMain/baselineProfiles/baseline-prof.txt")
            .asFile.absolutePath
    }

val convertBaselineProfile =
    tasks.register<ConvertBaselineProfileTask>("convertBaselineProfile") {
        description = "convertBaselineProfile"
        inputFile.convention(
            provider {
                val generatedUiProfile = layout.projectDirectory.file("src/androidMain/generated/baselineProfiles/baseline-prof.txt")
                val generatedExampleProfile =
                    rootProject.layout.projectDirectory.file(
                        "example/android/src/release/generated/baselineProfiles/baseline-prof.txt",
                    )
                if (generatedUiProfile.asFile.exists()) generatedUiProfile else generatedExampleProfile
            },
        )
        outputFile.set(
            layout.projectDirectory.file("src/androidMain/baselineProfiles/baseline-prof.txt"),
        )
        targetPackage.set("top/yukonga/miuix/kmp/")
        excludePackages.set(
            listOf(
                "top/yukonga/miuix/kmp/icon/symbol/",
                "top/yukonga/miuix/kmp/shared/",
            ),
        )
        additionalOutputs.put("top/yukonga/miuix/kmp/preference/", baselineProfilePath("miuix-preference"))
        additionalOutputs.put("top/yukonga/miuix/kmp/menu/", baselineProfilePath("miuix-preference"))
        additionalOutputs.put("top/yukonga/miuix/kmp/popup/", baselineProfilePath("miuix-preference"))
        additionalOutputs.put("top/yukonga/miuix/kmp/blur/", baselineProfilePath("miuix-blur"))
        additionalOutputs.put("top/yukonga/miuix/kmp/nav/", baselineProfilePath("miuix-nav"))
        additionalOutputs.put("top/yukonga/miuix/kmp/material/", baselineProfilePath("miuix-material"))
        additionalOutputs.put("top/yukonga/miuix/kmp/squircle/", baselineProfilePath("miuix-squircle"))
        additionalOutputs.put("top/yukonga/miuix/kmp/sharedtransition/", baselineProfilePath("miuix-sharedTransition"))
        additionalOutputs.put("top/yukonga/miuix/kmp/glass/", baselineProfilePath("miuix-glass"))
        additionalOutputs.put("top/yukonga/miuix/kmp/symbol/", baselineProfilePath("miuix-icons-symbol"))
    }

tasks.matching { it.name == "generateBaselineProfile" }.configureEach {
    finalizedBy(convertBaselineProfile)
}

dependencies {
    baselineProfile(projects.baselineprofile)
}
