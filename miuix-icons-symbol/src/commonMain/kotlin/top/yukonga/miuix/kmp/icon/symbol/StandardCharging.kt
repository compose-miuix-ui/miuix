// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.StandardCharging: VariableSymbol
    get() = _standardCharging ?: VariableSymbol(
        name = "StandardCharging",
        category = SymbolCategory.Content,
        encodedData = "<[i#'j*sG%K7h!4Vx:csI%i;jj]9zh(~W%0mBPR,)ED)54T!i*t5H4B<u4~[?!U3!!C#9I<XRWd`9GfuL>8Tog#)'So:73XV^XNq'ht%wqC[{&',kju8`bV0GBxRH.7Q:o>DGzA`]C%u%5^&_@{P=+ZecN|&eBBsZTnG/;G0A",
    ).also { _standardCharging = it }

private var _standardCharging: VariableSymbol? = null
