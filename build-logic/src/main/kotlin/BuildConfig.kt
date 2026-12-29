// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

object BuildConfig {
    const val LIBRARY_VERSION = "0.9.5"
    const val LIBRARY_ID = "top.yukonga.miuix.kmp"
    const val APPLICATION_NAME = "Miuix"
    const val APPLICATION_VERSION_NAME = "1.1.0"
    const val APPLICATION_ID = "top.yukonga.miuix.uitest"
    const val APPLICATION_SHARED_ID = "top.yukonga.miuix.shared"
    const val COMPILE_SDK = 37
    const val COMPILE_SDK_MINOR = 2
    const val TARGET_SDK = 37
    const val MIN_SDK = 24
    const val BUILD_TOOLS_VERSION = "37.0.0"
    const val JDK_VERSION = 21
}

fun org.gradle.api.Project.getGitVersionCode(): Int {
    return providers.exec {
        commandLine("git", "rev-list", "--count", "HEAD")
    }.standardOutput.asText.get().trim().toInt()
}

fun org.gradle.api.Project.getGitHashShort(): String {
    return providers.exec {
        commandLine("git", "rev-parse", "--short", "HEAD")
    }.standardOutput.asText.get().trim()
}

fun org.gradle.api.Project.resolveMiuixVersion(): String {
    val suffix = when {
        hasProperty("release") -> ""
        hasProperty("alpha") -> {
            val v = property("alpha")?.toString()
            if (v.isNullOrBlank()) "-alpha" else "-alpha$v"
        }

        hasProperty("beta") -> {
            val v = property("beta")?.toString()
            if (v.isNullOrBlank()) "-beta" else "-beta$v"
        }

        hasProperty("rc") -> {
            val v = property("rc")?.toString()
            if (v.isNullOrBlank()) "-rc" else "-rc$v"
        }

        else -> "-${getGitHashShort()}-SNAPSHOT"
    }
    return "${BuildConfig.LIBRARY_VERSION}$suffix"
}
