// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.CameraLens: VariableSymbol
    get() = _cameraLens ?: VariableSymbol(
        name = "CameraLens",
        category = SymbolCategory.Content,
        encodedData = "nDJ#>.sgw:!/!)#S!;e<?5<!/QN%[-,y&*1!]y!!d-xx&*I[8#?(nM!!C(Q9N%^-xxK+1!my!!f-,yK+ag8#@(vM!!N9?7+1y3a!c%O1E=#!U1!!c%Q1%=0?2!E=#!U1q<0?xDB#:*-^!!;*Rgb%O1q<g=2!5=_UGP&#b'd+-@&!t+&knW>PA%[`1~U!B,Yb[_)!y4LXw=X!B%wk1~P)zUBVBj3PF#n+&k!!t+%~F#p+bjXu*!&k!!t+QjXuA.c!6%e4%~6%:.e~5%]4V{#!e4Aj:{{T1!I!Sti6J!]#'7Z!e##0|jC&:.phi*p9^%,8xDl&TLuabRm`_FC(_!Y%02bM<(5M@#G*g9^%,8yr]SZL9b'PI8(0A(_!Y%j7k<ml8M%~MUNCD#w-6{3ht2iuR9e-OnzWJ8b%L8hGWk^Njr8-2_q#I70mBQ~?VVrR?!_y7W@8Q%'7Qj6=vKY['PRxY%k7{oUiULua;Tex%Q*!+E)Q*!J8CG32qM4(PL9bjWNx#Pd(IEt&I.@#VZ|au#j7{oel<AByE-~vMEU29sA#2!aPs&E.@#VZNxvQm7/pSgSLpbHZ)wiDd(8EA#2!aP<()B@#V-GxaP32/pSg_L|U9W)wiDd(k?[&e-@#U-2_q#.8jrA#!@nbrR@!IbYZRx#PR+&s&~2+[p^i1!CeTi1!_!",
    ).also { _cameraLens = it }

private var _cameraLens: VariableSymbol? = null
