// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.SafeSharing: VariableSymbol
    get() = _safeSharing ?: VariableSymbol(
        name = "SafeSharing",
        category = SymbolCategory.Content,
        encodedData = "v3z#PXy/#)^X~gE&im]inry3Q~*6`UsU9ftD|~%;x;&!2!@,Gh](X@h7<'ymz'a.e!mrQ1u@A<*!@~!!Q'qLcwP[b~l#A1St#!I1%~l#?1tta/3Pw~Y&jru!`/xDw~W&bM%~X&jru!X&YM&kZG7!v!uau#a5~dUi#6]J4SJ<9Q7,EE8'=F7/R,I{)jm=EEOU[Q?;@(p@dtQ2+HwkH<qs]XxhIEi0YXSg},]:t)E8L0X4H.4S5F:.u)k@l;q,C?Ajw:S9_%nKjEk027@hv8v?ESN'!G#<j{Y<+=E?USYJ7;B)GVQTU02*?/Jj[;y::.R#_E4@7Sk#lG:4FS))SS!",
    ).also { _safeSharing = it }

private var _safeSharing: VariableSymbol? = null
