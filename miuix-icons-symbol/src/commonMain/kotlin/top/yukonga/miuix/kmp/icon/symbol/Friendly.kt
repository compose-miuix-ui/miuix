// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Friendly: VariableSymbol
    get() = _friendly ?: VariableSymbol(
        name = "Friendly",
        category = SymbolCategory.Content,
        encodedData = "4?KQO+sgw:E)U<r/!)KV8T2bK!c%M1a<0?2!%=#!Q1P<0?xDB#8*y]!!9*Rgb%K1P<g=2!q<#!O1a<g=3PB#7*%^!!Q'z1.fUg<!zyJ.C&5Wzrt&P']q8#Qx?P)WW9I(51|gJ7m(WZ<VpDT!2%J.v!O)dS-!@!15p_?!>#Z_L!:#%-4>_%T@C8&sAjw3A!N%iDA!gkT9A!N%k6,yLX*!Ly!!k6xx^UpD8#)12!StL+bgM%i6xx'W*!:NjDBP_@0m%PS^OW'P?!d5)P?!i:_1@!P.4).ik.+~g2>Fw&T!2R94p+xk4F:.0%pU&:)!]CX]S%]14lT>>@~X4fh[i~H.<#J1EMsjtDLse&:!2s6~]-;KqR6!:y_R6!t~J&`-t!R&>.t!%=WS!53].*<[I)o[RQ4!HV1)eGl/@/K+jP!5;1S9g-;KqR6!:y_R6!t~J&`-t!R&>.t!R&XSf)C]T+Sg.*4VkQ4!7Y`?>F%;0/&*,/>4<1S9]+pEs)hNCtU-o(+;r%I[5~(*9~&:*18:8W#I7tK1vRc9l/sP`%7!//3&7!<y'WS<e#e0FMJ&J>R.D)Sj&:)!h2BF;'T!wF94o+pkOE](1RoU~9)!Y<e#A(K!;;C)K!St*1)VJ&J>fxr)rY!",
    ).also { _friendly = it }

private var _friendly: VariableSymbol? = null
