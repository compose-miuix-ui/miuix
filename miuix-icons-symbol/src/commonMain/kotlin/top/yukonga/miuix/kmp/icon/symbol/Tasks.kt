// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.Tasks: VariableSymbol
    get() = _tasks ?: VariableSymbol(
        name = "Tasks",
        category = SymbolCategory.Content,
        encodedData = "&!vPM+d+qEDT#l!G~)Sdq`*1IB3#FJ*PU0jr!Ge'mH&k=%qm'!9%{oLX#lX!;[%PF&Q9xX3#N,zbU!7Y%~w)F,YbuuC'h75Mp!h7),9B_L0ma#~viDS7v.(~*!L0#P38C//(2!t=Rg%+cU;Q28+WsgP+z9h!y3X]q,5moR8!fxxWB8W!V*483C?pIxU%'&s.iJkDmg^(nDBQvFv~4(DAeyU-Gx#Pd(9EI#2!`!Hu-88E6UTLua'P8;_FA(_!Y%h7xreS?Mog&!2!8H5={,>#E-~vIE52Hpah1!_!-j/2`M<(5MRg|Tvrp!}#6F&Ey%r42oR0;neSJ5r~3&yDxhm*7h,(MQM!iR/6553Y-BShB)iGll(B)tE-~viD_'IBah1!_!Y%j7HBml8MRg&!I.Khp%A!@#VZ)w_Fm7.pSg1!`Pk&a-@#U-GxePq1:sI#2!`!Huk1OP4(PLua+#gCqu73:.OPX)6o84fg>:{&?vgkn6KQ+[Ic}]j76M-;.;e:k'G*Ajl1VmW'",
    ).also { _tasks = it }

private var _tasks: VariableSymbol? = null
