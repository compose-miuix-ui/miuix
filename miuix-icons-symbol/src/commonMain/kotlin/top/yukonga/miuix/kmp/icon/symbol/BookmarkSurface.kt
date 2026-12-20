// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.BookmarkSurface: VariableSymbol
    get() = _bookmarkSurface ?: VariableSymbol(
        name = "BookmarkSurface",
        category = SymbolCategory.Content,
        encodedData = "MXa#QKuD@#H6hS_5i!r%eq0!9%e5U!2&=5uai'WG#P_~+):.)~2I!E@+m@zgL&mMY9V9O!^(L0{.i#k/fEk*Rbz)VZnxk*2bDPD/)pk&iWw#,+W+?/(~OCssl+odo:Y-uya]j6#hV%>,ahB.Ts{#nGWh'63!",
    ).also { _bookmarkSurface = it }

private var _bookmarkSurface: VariableSymbol? = null
