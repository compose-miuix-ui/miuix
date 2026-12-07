// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.blur.internal

import androidx.compose.ui.graphics.layer.GraphicsLayer
import kotlin.native.concurrent.ThreadLocal

@ThreadLocal
internal actual val activeBackdropRecordings: ArrayList<GraphicsLayer> = ArrayList()
