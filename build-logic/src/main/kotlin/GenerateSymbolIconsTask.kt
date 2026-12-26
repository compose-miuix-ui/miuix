// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

@CacheableTask
abstract class GenerateSymbolIconsTask : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val symbolFiles: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val names = symbolFiles.files.map { it.nameWithoutExtension }.sorted()
        check(names.isNotEmpty()) { "No symbol sources found" }
        val output = outputDir.file("utils/SymbolIcons.kt").get().asFile
        output.parentFile.mkdirs()
        output.writeText(
            buildString {
                appendLine("// Copyright 2026, compose-miuix-ui contributors")
                appendLine("// SPDX-License-Identifier: Apache-2.0")
                appendLine()
                appendLine("package utils")
                appendLine()
                appendLine("import top.yukonga.miuix.kmp.icon.MiuixIcons")
                names.forEach { appendLine("import top.yukonga.miuix.kmp.icon.symbol.$it") }
                appendLine("import top.yukonga.miuix.kmp.symbol.VariableSymbol")
                appendLine()
                appendLine("val AllVariableSymbols: List<VariableSymbol> by lazy {")
                appendLine("    listOf(")
                names.forEach { appendLine("        MiuixIcons.Symbol.$it,") }
                appendLine("    )")
                appendLine("}")
            },
        )
    }
}
