// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.TextInput: VariableSymbol
    get() = _textInput ?: VariableSymbol(
        name = "TextInput",
        category = SymbolCategory.Content,
        encodedData = "<.j#PX#lyFRX4~PPOQiD'~a&iDs,V[!!x!/?Q9|'RJOOIxfgy'Q96Qkx%Pa9i6g#iTQqb.Q&L8pG{.Q?jg,8::I1wu-%)10!y#Q9d!y#n%&!Li38M!?G#!tG};n6Yh'*CMIQ,1iX};o6UhW*%Z3t>.y9J&(*.]r)&Z3tY->S!ov_Gh&*dUt!z'WJ8Pv&;pWh='7)mTr2!`u@Y_2#@3'KTSE.jE3&i9%%83'K2YMxn9(7{6.%&*_.j#{Ae#*7m6-Uh]C!3Q*6Xm:QFC6s'~K<R:?(w(>RJ5p/J1@<};-",
    ).also { _textInput = it }

private var _textInput: VariableSymbol? = null
