// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.CenterAlign: VariableSymbol
    get() = _centerAlign ?: VariableSymbol(
        name = "CenterAlign",
        category = SymbolCategory.Content,
        encodedData = "'PI#>.!l!G!5Rps'eu@<(!a3Q9(!S{Q9(!e!Kh8-9!ff!!.!Js&~(!Z4APc'b!r#+K<!q#G7b!q#?O/?>U-BQ9N'ua!!>.ua!!+!H,thI*Aj-#D0Gx-(T@iD-~-PEQ%!v4Rg%!EMRg%!E!D:F-2w.Fi)_!]#l+jr!!&)s{<(=M{g&!-!?!,##05pRj{835F-'W:.&!0!Q)WZVxQQn*`!i#0,AjRgW2U/HZ1wbE,~6!Y!M%/?ygO(1S1j.8/?&~(~TxAQ/8qrg~W,[p2ja&?QFZ.IY%i7&p~iCM-hK#D*1jX-f1<(7M-hH-1w}D4%8vuik(J@E-1wv^/8prN~x,,sN~u%9vllq6bKE-&wT]k7'p|g:8nhk'X.Hu!",
    ).also { _centerAlign = it }

private var _centerAlign: VariableSymbol? = null
