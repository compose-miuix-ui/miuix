// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.TaskManager: VariableSymbol
    get() = _taskManager ?: VariableSymbol(
        name = "TaskManager",
        category = SymbolCategory.Content,
        encodedData = "'P`%z,!l!5BWvX[1y==G#I|D'~3,MbpR)!6y>Rn&^AW'61R9t,v+Fk&*.sM%O(sN0,aJ&Pi6c:Z'1!<iy'a*4aq,)E'~3,x+6k:.gg-%P(/OrYzaP#e1rQr?9E7*Y@}D*!+#jrq!&*aU-f3_m#>@m<L;C*b+#P:/iDT!Un`.K*rB/kW0TVx7`/)!rI%!b+jQj?nQT?qB7k&weg;!FJ4!xpz#_F*~2!3p}i'!W8Rg'!:pRg'!VbP*2![3#PkWJm,TkQb^t2@SH</%<42&C<j9J#7!7/&*8!~9B)8m,Po*,@iW+S-ju@0_l9B%P*>2mK{rU+3,2>fIObZWxn~1OD7Hf>mL[b5V'l+G52mp1ALeMx)PR!Y;d3uK#tX2gb6U%G55XZWx}THIq{<>3B&iF-MqK[+~=!xE`ce6%P*!F?_:4,QmbQ)!Q!)jJ>D?NSI?|W{.c(*Q@.[?_%g(T4tS.1C/m+5Br9,!5&:&m*_J:Qa@Bs+#!:/'=:(@2Yq%{9S+#,T@LX)~tQU#.sn%9?!;,15E('wKOhj*3bNRV9z9`%?1ltS36MSg.!x#G`)D}rW%a>Nc=[!svQ42ZB]lMCsPo(s=0]^(%P!!%!11.&*7MM];/*Q!%%33XJ)TUCpt)7l6Tg4!k!",
    ).also { _taskManager = it }

private var _taskManager: VariableSymbol? = null
