// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import com.diffplug.spotless.LineEnding

plugins {
    id("com.diffplug.spotless")
}

// Compose Rules 0.7 requires ktlint 2, which Spotless 8.12 cannot load.
val ktlintCli = configurations.create("ktlintCli") {
    isCanBeConsumed = false
    isTransitive = false
}

dependencies {
    ktlintCli("io.github.ktlint.core:ktlint-cli:2.0.0:all")
    ktlintCli("io.nlopez.compose.rules:ktlint:0.7.0")
}

val kotlinSources = fileTree("src") {
    include("**/*.kt")
    exclude("**/build/**", "**/icon/**")
}
val ktlintMain = "io.github.ktlint.core.Main"
val ktlintConfig = rootProject.file(".editorconfig")
val ideHook = providers.gradleProperty("spotlessIdeHook").orNull
val copyrightFile = rootProject.file("spotless/copyright.txt")
val copyrightDelimiter = "^(?![ \\t]*(?:\\/\\/|\\/\\*)).*[\\w].*$"

spotless {
    lineEndings = LineEnding.PLATFORM_NATIVE

    kotlin {
        target(kotlinSources)
        // The IDE hook formats the editor buffer through Spotless, bypassing the apply task.
        ideHook?.let { paths ->
            val java = ProcessHandle.current().info().command().orElseThrow()
            val arguments = mutableListOf("-cp", ktlintCli.asPath, ktlintMain, "--format", "--stdin", "--log-level=none")
            if (',' in paths) {
                arguments.addAll(listOf("--editorconfig", ktlintConfig.path))
            } else {
                arguments.add("--stdin-path=${paths.trim()}")
            }
            nativeCmd("ktlint", java, arguments)
        }
        licenseHeaderFile(copyrightFile, copyrightDelimiter)
    }

    kotlinGradle {
        target("*.kts")
        targetExclude("**/build/**/*.kts")
        ktlint()
        licenseHeaderFile(copyrightFile, copyrightDelimiter)
    }
}

fun registerKtlintTask(name: String, format: Boolean) = tasks.register<JavaExec>(name) {
    classpath = ktlintCli
    mainClass.set(ktlintMain)
    val sources = kotlinSources
    inputs.files(sources).skipWhenEmpty()
    inputs.file(ktlintConfig)
    args("--patterns-from-stdin")
    doFirst {
        (this as JavaExec).standardInput = sources.joinToString("\u0000") { it.absolutePath }.byteInputStream()
    }
    if (format) {
        args("--format")
    } else {
        val report = layout.buildDirectory.file("reports/ktlint/checkstyle.xml").get().asFile
        outputs.file(report)
        args("--reporter=plain", "--reporter=checkstyle,output=$report")
        mustRunAfter("ktlintFormat", "spotlessKotlinApply")
    }
}

if (ideHook == null) {
    val ktlintFormat = registerKtlintTask("ktlintFormat", format = true)
    val ktlintCheck = registerKtlintTask("ktlintCheck", format = false)
    tasks.named("spotlessKotlin") { mustRunAfter(ktlintFormat) }
    tasks.named("spotlessKotlinApply") { dependsOn(ktlintFormat) }
    tasks.named("spotlessKotlinCheck") { dependsOn(ktlintCheck) }
}
