// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Italic: VariableSymbol
    get() = _italic ?: VariableSymbol(
        name = "Italic",
        category = SymbolCategory.Content,
        encodedData = "GJ('>l!G'Y8pA!5%|K|!+K#!7!Ghf!UXf9:+_(C&a].!c&lKD#F*@<S918GE&~F(iD#!48iD&~5!L{@<(!.+Q9%!rD4P+1or(%B<l!0L#!O!oR*!9!:&g*D~x!fn&!M!9j*!8!7SK02sj#p]phY-&);&<3,K6U^LEbfVexUQi)Ub=Uo=*FWZPxUQo7EpMiR0354V'>q0r7kpzmRV{y^[`xJRi),,mlt=(FGZ+w>Fl72p=iN<nh4)(>1jj7{d4(PLecX^}/&1D;G4Q')N@#VZRxY%k7{oSgA3Gb'P@!?QF-bC^%,8jr.%;MRgm1%71<Z9c4h=CF)tH-~vnE38%s&~*!+E)Q*!A!dKWZ*EY%h7!!",
    ).also { _italic = it }

private var _italic: VariableSymbol? = null
