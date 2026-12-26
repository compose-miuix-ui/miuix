// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.BatteryLine: VariableSymbol
    get() = _batteryLine ?: VariableSymbol(
        name = "BatteryLine",
        category = SymbolCategory.Content,
        encodedData = "-_I#n1!l!G#czW^|AmC:@#Y-Mv!!5`#PW%:.b~^%;[^!O`2!MvoRA.`!X%#Pi&ua1!Ns^(2!:o#!/Orza90P)#S+19](N!19K+oDS![|jDG#6{8E-%3m+P/2;[4~/%04!!c!I90Le(9E&~'!Z8#PsD%~(~r%l[A)K.Wh](0m#!`!Xu7!9#DT;tT&K.p'K+;~0':D[xDVc+#h?'eB2VC<@]K+wg-%='wD~~8'':b#8*YQd/n.)4)1;'(#)#h9<P`X/&)<m66i_ES)}Q04Wt'0D1T;}3n!0'gBp?@U:Br%=;k6egu!H)h?SS&4BRq@Y^V3TMg%o%cPc,IM<i)1W.)jK7XmV~K>'KdYnNfQ(#?[sgBchEx0;85ut>@YQka0&<87C8>v5?BPz'Rc<]W&7>o:G)*V_Rq8%)fV|d1%Y3tME@A[l98!8!x!5=/?TJ@RxD(#N+fX5%",
    ).also { _batteryLine = it }

private var _batteryLine: VariableSymbol? = null
