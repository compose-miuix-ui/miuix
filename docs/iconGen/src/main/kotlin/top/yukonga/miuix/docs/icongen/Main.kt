// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.docs.icongen

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.VectorPath
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.toImageVector
import java.io.File

private val SYMBOL_WEIGHT_PRESETS = listOf(
    "Light" to SymbolWeights.Light,
    "Normal" to SymbolWeights.Normal,
    "Regular" to SymbolWeights.Regular,
    "Medium" to SymbolWeights.Medium,
    "Demibold" to SymbolWeights.Demibold,
)

/** Fixed steps exposed by the docs explorer, evenly spaced on the slider. */
private val SYMBOL_WEIGHT_STEPS = listOf(
    "Min" to SymbolWeights.Min,
    "Light" to SymbolWeights.Light,
    "Normal" to SymbolWeights.Normal,
    "Regular" to SymbolWeights.Regular,
    "Medium" to SymbolWeights.Medium,
    "Demibold" to SymbolWeights.Demibold,
    "Max" to SymbolWeights.Max,
)

private fun weightFolder(weight: Float) = "w${weight.toInt()}"

private data class StyleMetrics(val coverage: Float, val holeRatio: Float)

/** Measure ink coverage and hole ratio from the generated vector outline. */
private fun analyzeStyle(paths: List<VectorPath>, viewportWidth: Float, viewportHeight: Float): StyleMetrics {
    var outer = 0.0
    var hole = 0.0
    paths.forEach { path ->
        val contours = mutableListOf<List<Pair<Double, Double>>>()
        var current: MutableList<Pair<Double, Double>>? = null
        path.pathData.forEach { node ->
            when (node) {
                is PathNode.MoveTo -> {
                    current?.let { contours.add(it) }
                    current = mutableListOf(node.x.toDouble() to node.y.toDouble())
                }

                is PathNode.LineTo -> current?.add(node.x.toDouble() to node.y.toDouble())

                is PathNode.QuadTo -> {
                    val start = current?.lastOrNull() ?: return@forEach
                    for (step in 1..8) {
                        val s = step / 8.0
                        val u = 1 - s
                        current.add(
                            u * u * start.first + 2 * u * s * node.x1 + s * s * node.x2 to
                                u * u * start.second + 2 * u * s * node.y1 + s * s * node.y2,
                        )
                    }
                }

                PathNode.Close -> {
                    current?.let { contours.add(it) }
                    current = null
                }

                else -> Unit
            }
        }
        current?.let { contours.add(it) }
        contours.forEach { contour ->
            var area = 0.0
            for (i in contour.indices) {
                val (x1, y1) = contour[i]
                val (x2, y2) = contour[(i + 1) % contour.size]
                area += x1 * y2 - x2 * y1
            }
            area /= 2
            if (area < 0) outer += -area else hole += area
        }
    }
    val viewport = viewportWidth.toDouble() * viewportHeight.toDouble()
    val coverage = if (viewport > 0) (outer - hole) / viewport else 0.0
    val holeRatio = if (outer > 0) hole / outer else 0.0
    return StyleMetrics(coverage.toFloat(), holeRatio.toFloat())
}

/** Manual overrides where the geometric heuristic disagrees with the actual artwork. */
private val FORCED_FILLED_STYLES = setOf(
    "Address",
    "AiCall",
    "Child",
    "ChildSafetyMode",
    "Custom",
    "DisplayBrightness",
    "Flashlight",
    "Iphone",
    "Unstar",
    "TopDownloads",
)

/** Conservative: leave ambiguous icons unclassified instead of guessing. */
private fun classifyStyle(name: String, metrics: StyleMetrics): String? = when {
    name in FORCED_FILLED_STYLES -> "filled"
    name.startsWith("Battery") -> null
    name.contains("Fill") -> "filled"
    metrics.coverage >= 0.32f && metrics.holeRatio < 0.18f -> "filled"
    metrics.coverage < 0.24f || metrics.holeRatio >= 0.50f -> "outlined"
    else -> null
}

private data class SvgPath(
    val d: String,
    val fill: String,
    val fillRule: String,
)

fun main(args: Array<String>) {
    val srcDirs = mutableListOf<String>()
    val options = mutableMapOf<String, String>()
    var i = 0
    while (i < args.size) {
        val arg = args[i]
        if (arg == "--src" && i + 1 < args.size) {
            srcDirs.add(args[i + 1])
            i += 2
        } else if (arg.startsWith("--") && i + 1 < args.size) {
            options[arg] = args[i + 1]
            i += 2
        } else {
            i++
        }
    }

    val outDir = options["--out"] ?: error("--out is required")
    val light = options["--light"] ?: "#000000"
    val dark = options["--dark"] ?: "#FFFFFF"
    val preserveColors = options["--preserve-colors"]?.equals("true", ignoreCase = true) ?: false
    val genDoc = options["--gen-doc"]?.equals("true", ignoreCase = true) ?: false
    val docFilePath = options["--doc-file"]
    val docFilePathZh = options["--doc-file-zh"]

    val dest = File(outDir)
    if (!dest.exists()) dest.mkdirs()

    var count = 0
    val symbolIconsMap = mutableMapOf<String, MutableMap<String, String>>()
    val symbolStyles = mutableMapOf<String, String?>()

    srcDirs.forEach { srcDir ->
        val src = File(srcDir)
        if (!src.isDirectory) error("Source directory not found: $src")

        src.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .forEach { file ->
                val content = file.readText()
                if (content.contains("VariableSymbol(")) {
                    count += generateSymbolSvgs(
                        content = content,
                        dest = dest,
                        light = light,
                        dark = dark,
                        preserveColors = preserveColors,
                        symbolIconsMap = symbolIconsMap,
                        symbolStyles = symbolStyles,
                    )
                }
            }
    }

    println("[iconGen] Generated $count SVG(s) into ${dest.absolutePath}")

    if (symbolIconsMap.isNotEmpty()) {
        val manifest = File(dest, "symbol/manifest.json")
        manifest.parentFile.mkdirs()
        manifest.writeText(
            buildString {
                append("{\n  \"weights\": [\n")
                append(
                    SYMBOL_WEIGHT_STEPS.joinToString(",\n") { (label, weight) ->
                        val isPreset = SYMBOL_WEIGHT_PRESETS.any { it.second == weight }
                        "    { \"label\": \"$label\", \"folder\": \"${weightFolder(weight)}\", \"value\": ${weight.toInt()}, \"preset\": $isPreset }"
                    },
                )
                append("\n  ],\n  \"icons\": [\n")
                append(symbolIconsMap.keys.sorted().joinToString(",\n") { name -> "    \"$name\"" })
                append("\n  ],\n  \"styles\": {\n")
                append(
                    symbolIconsMap.keys.sorted().joinToString(",\n") { name ->
                        val style = symbolStyles[name]
                        val value = if (style != null) "\"$style\"" else "null"
                        "    \"$name\": $value"
                    },
                )
                append("\n  }\n}\n")
            },
        )
        println("[iconGen] Generated icon manifest at ${manifest.absolutePath}")
    }

    if (genDoc && symbolIconsMap.isNotEmpty()) {
        if (docFilePath != null) {
            val content = """### Symbol Icons

Variable symbol icons ship in `miuix-icons-symbol` and are exposed through `MiuixIcons.Symbol`. They support any continuous `wght` in `150f..700f`. Search by icon name or alias below, then use the slider to switch between the named weight steps.

<IconExplorer />
"""
            updateDocFile(File(docFilePath), content, "### Symbol Icons")
        }

        if (docFilePathZh != null) {
            val content = """### Symbol（可变符号图标）

可变符号图标位于 `miuix-icons-symbol` 构件中，通过 `MiuixIcons.Symbol` 访问，支持 `150f..700f` 任意连续字重。可在下方按图标名称或别名搜索，并通过滑块在命名字重档位间切换。

<IconExplorer />
"""
            updateDocFile(File(docFilePathZh), content, "### Symbol（可变符号图标）")
        }
    }
}

private fun generateSymbolSvgs(
    content: String,
    dest: File,
    light: String,
    dark: String,
    preserveColors: Boolean,
    symbolIconsMap: MutableMap<String, MutableMap<String, String>>,
    symbolStyles: MutableMap<String, String?>,
): Int {
    val name = Regex("""name\s*=\s*"([^"]+)"""").find(content)?.groupValues?.get(1) ?: return 0
    val categoryName = Regex("""category\s*=\s*SymbolCategory\.(\w+)""").find(content)?.groupValues?.get(1) ?: "Core"
    val category = runCatching { SymbolCategory.valueOf(categoryName) }.getOrDefault(SymbolCategory.Core)
    val advanceWidth = Regex("""advanceWidth\s*=\s*(\d+)""").find(content)?.groupValues?.get(1)?.toInt() ?: 1330
    val defaultColorHex = Regex("""defaultColor\s*=\s*Color\(0x([0-9A-Fa-f]{8})\)""").find(content)?.groupValues?.get(1)
    val encodedData = Regex("""encodedData\s*=\s*"([^"]+)"""").find(content)?.groupValues?.get(1) ?: return 0

    val defaultColor = if (defaultColorHex != null) {
        Color(defaultColorHex.toLong(16))
    } else {
        Color.Unspecified
    }
    val symbol = VariableSymbol(
        name = name,
        category = category,
        advanceWidth = advanceWidth,
        defaultColor = defaultColor,
        encodedData = encodedData,
    )

    var generated = 0
    val fillHex = defaultColorHex?.let { "#${it.substring(2)}" }
    val preserveThis = preserveColors || fillHex != null

    for (weightValue in SYMBOL_WEIGHT_STEPS.map { it.second }) {
        val iv = symbol.toImageVector(weight = weightValue)
        val vectorPaths = iv.root.filterIsInstance<VectorPath>()
        val paths = vectorPaths.map { vp ->
            SvgPath(
                d = pathNodesToSvgD(vp.pathData),
                fill = fillHex ?: "#000000",
                fillRule = "nonzero",
            )
        }
        if (weightValue == SymbolWeights.Regular) {
            symbolStyles[name] = classifyStyle(name, analyzeStyle(vectorPaths, iv.viewportWidth, iv.viewportHeight))
        }
        val folder = weightFolder(weightValue)
        val subDir = File(dest, "symbol/$folder")
        if (!subDir.exists()) subDir.mkdirs()
        File(subDir, "$name.svg").writeText(
            buildSvg(paths, iv.viewportWidth, iv.viewportHeight, light, dark, preserveThis),
        )
        symbolIconsMap.getOrPut(name) { mutableMapOf() }[folder] = "symbol/$folder/$name.svg"
        generated++
    }
    return generated
}

private fun pathNodesToSvgD(nodes: List<PathNode>): String {
    val sb = StringBuilder()
    for (node in nodes) {
        when (node) {
            is PathNode.MoveTo -> sb.append("M").append(node.x).append(" ").append(node.y).append(" ")

            is PathNode.LineTo -> sb.append("L").append(node.x).append(" ").append(node.y).append(" ")

            is PathNode.QuadTo -> sb.append("Q").append(node.x1).append(" ").append(node.y1)
                .append(" ").append(node.x2).append(" ").append(node.y2).append(" ")

            PathNode.Close -> sb.append("Z ")

            else -> Unit
        }
    }
    return sb.toString().trim()
}

private fun updateDocFile(docFile: File, newContent: String, startHeader: String) {
    if (!docFile.exists()) {
        println("[iconGen] Warning: Doc file not found at $docFile")
        return
    }
    val content = docFile.readText()
    val startIndex = content.indexOf(startHeader)
    if (startIndex != -1) {
        docFile.writeText(content.substring(0, startIndex) + newContent)
        println("[iconGen] Updated documentation at $docFile")
    } else {
        println("[iconGen] Warning: Could not find header '$startHeader' in $docFile")
    }
}

private fun buildSvg(
    paths: List<SvgPath>,
    vw: Float,
    vh: Float,
    light: String,
    dark: String,
    preserveColors: Boolean,
): String {
    val style = if (!preserveColors) {
        """<style>:root{--icon-color:$light;}@media (prefers-color-scheme: dark){:root{--icon-color:$dark;}}</style>"""
    } else {
        ""
    }
    val pathEls = paths.joinToString("\n") { p ->
        val fill = if (preserveColors) p.fill else "var(--icon-color)"
        """<path d="${p.d}" fill="$fill" fill-rule="${p.fillRule}"/>"""
    }
    return """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${vw.toCleanString()} ${vh.toCleanString()}">$style$pathEls</svg>"""
}

private fun Float.toCleanString(): String {
    val i = toInt()
    return if (this == i.toFloat()) i.toString() else toString()
}
