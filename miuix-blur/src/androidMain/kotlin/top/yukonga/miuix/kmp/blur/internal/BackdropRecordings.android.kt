// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.blur.internal

import androidx.compose.ui.graphics.layer.GraphicsLayer

private val backdropRecordings = ThreadLocal.withInitial { ArrayList<GraphicsLayer>() }

internal actual val activeBackdropRecordings: ArrayList<GraphicsLayer>
    get() = checkNotNull(backdropRecordings.get())
