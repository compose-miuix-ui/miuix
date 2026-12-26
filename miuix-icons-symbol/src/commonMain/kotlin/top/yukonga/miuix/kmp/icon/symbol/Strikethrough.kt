// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Strikethrough: VariableSymbol
    get() = _strikethrough ?: VariableSymbol(
        name = "Strikethrough",
        category = SymbolCategory.Content,
        encodedData = "jDd)70x=oXy/V0H'AUWGR9d!M%5MRgM(1Ijra%zA0P:Y>VnW?7)!^55MFUT!P%jj0![!--d3,a_EP2xaH#M<k.)#1;7/;R7{7!V~F%jrW!ZNE[=`L+2!6Z#!OlI]_U)?Z%ua%PjNiD(~@!Y!g%*!V6!!5+7'0Tu1^z[ba!7%.cW;A[^~?i<[U!2FX9MI7':&jB%K5V78_.b(F?MFrYcU>~8#%~0!;[wa?Hgk&!GG!!'f.H!dx/b![;6cEV#7r^i7o+d>SL|b8^TTE]t#O&D(vM~UjWMx#P!(mm)TLC:s|#1L(uo1Qsh?,KGb:Wan;[c(YP|&g-;t|[i6oDau|oihN<nh4)[51j-8_.>U8M}gi~816FS,,sAjS9!!K:v2?pSgO)bK>Xd`p[p*~J[&26p/U-cuYQe6RgA#mBu4WSD!9thniD<?,8wr2jCM1h&!2!(y^%2!}<m>0WPP`(lx9Q*!(>-^}'_!Dui7]M_=b4%t*.?f;tL7Y.wP';csp%A!eyVZ-b,<j7{o};EFgi&!V76c@U@!>#FZzKY%h7*pPhg4mVBY?fCGj7{o<;sDmg&!#-AQ-+=P/hd.-v+ls=rK}Xp]9^i7{oyhc@QhE&A!55k_dgZ%h7",
    ).also { _strikethrough = it }

private var _strikethrough: VariableSymbol? = null
