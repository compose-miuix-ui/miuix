// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Equals: VariableSymbol
    get() = _equals ?: VariableSymbol(
        name = "Equals",
        category = SymbolCategory.Content,
        encodedData = "'~d!tF!5#YU(G-f%*6^Ud#}Hjr8-XuQ92!@~EQ&!b0#P&!4P#P&!B!lGL(1I:.I&{oRgN70m%P@!Y!g%*!D>%~&!4P#P&!U'G;t96&Z<//y:w*4F5~e!a-=5<.7~G!?~-#d+eip?lxEVWT%139~Atgs%&:hW,~j!4&p/=5hWjDvr.8|9=(:Mygu)@wRF-*,YdlS>35F-,wRF385sb#81AQ(*M?GG.85s5(ZLAbFS3ZNFi)w[4(ZLdKXZPxt!",
    ).also { _equals = it }

private var _equals: VariableSymbol? = null
