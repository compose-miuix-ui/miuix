// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

@file:OptIn(ExperimentalForeignApi::class)

package top.yukonga.miuix.kmp.apple.symbol

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.posix.memcpy

/** Fraction of the icon box used as the symbol point size, leaving room for glyph overshoot. */
internal const val SYMBOL_POINT_SIZE_FRACTION = 0.8

internal fun NSData.toByteArray(): ByteArray {
    val result = ByteArray(length.toInt())
    if (result.isNotEmpty()) {
        result.usePinned { pinned -> memcpy(pinned.addressOf(0), bytes, length) }
    }
    return result
}

/** Decodes PNG data produced by the system into a Compose bitmap, or null if decoding fails. */
internal fun NSData.toImageBitmap(): ImageBitmap? = runCatching {
    Image.makeFromEncoded(toByteArray()).toComposeImageBitmap()
}.getOrNull()
