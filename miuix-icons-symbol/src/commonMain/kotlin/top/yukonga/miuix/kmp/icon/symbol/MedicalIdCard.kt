// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.MedicalIdCard: VariableSymbol
    get() = _medicalIdCard ?: VariableSymbol(
        name = "MedicalIdCard",
        category = SymbolCategory.Content,
        encodedData = "S94&21l49@QK=G&uwLII&*UgK+0P];oDvU)#+#:.=!Q90!xGg*`+''5i~v!4&hUEK+6,#P?,iDW!`/oD94pup=Te/)}Q1%iDW!ZN=!@mt3D4K+3V5XeEOK=iN2M5!!@,:.B#-A=%01#P%!(!9pRg'!`*Da!!7!~E(~,!n!4i_4I!<a!!Aj8!b)8pa#J>t3%PRJ#P%!p&^A%~,!r[#!(!I!uPt,7!bA!!XuE[[;r(iR&G=naUO?T<;;*1S9d&V@hZwk#uO8'&|94!i!Uj;;(&R<gGqsp(v@B_[;t3.PY#{:w-@md;q8s(VP4!j!*&F)=![!=%CCjrE)5szjl6-/s)T@iD#!*!o.'*I[e#j0~6qh(!0![!W';[b~j'O[4#A(K!0#x'zAQ9#/hbs)*ZjQl#k?#(xFVV3YbuHP4%2:ll6ME[l#I?C;+*d?Z>6MagK#j+u0H7N[l&~F*VmQC*Duh7'p':O)!5XW{=P0(7%p8h*(bK{TF[9~*#lGi#v,z9R&g(Gh'*ZJi#*1V9&%Q>VJ)WN[A~I'!Z&sm#/ezjb49KsV(-|/h0/ey<K>VJ{TG[A~t)*ZC!",
    ).also { _medicalIdCard = it }

private var _medicalIdCard: VariableSymbol? = null
