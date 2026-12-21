// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Leaderboard: VariableSymbol
    get() = _leaderboard ?: VariableSymbol(
        name = "Leaderboard",
        category = SymbolCategory.Content,
        encodedData = "'PI#>.!l!G!5QB%#*<nn7!]!U)&~K?aS*!b&#P*!Y?R9*!*/Q9;@tpR9p#:.##_)HH/~?!)l#PK?2=*!c&Q9*!Y?R9*!%5Q9;@:kSgp#Rg#Q)/HH/~?!W=#PK?2=*!c&#P*!Y?R9*!_)Q9;@tpSgp##PF-bC^%,8jr.%;MRg&!B36c;T@!>#FZNCY%h7{o^iCM%h&!2!3h-%2!`!Hu.82h4(PLua+T-wiD,~*EZR2+`!^%,8kg<(5MRg*'@wnE,~@!bK)T@!>#FZqx8(tLddUgP3ecIZ?wCGl7dd!!!!!!H4XZexZR2+[p^i1!_!Du-+_!Y%h77pml:MRg&!'4'h&!2!l?>Uu3/!S!-%F?6UaLBc7aS{Th2!c!kR430&1<48",
    ).also { _leaderboard = it }

private var _leaderboard: VariableSymbol? = null
