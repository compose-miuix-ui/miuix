// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.icon.symbol

import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.symbol.SymbolCategory
import top.yukonga.miuix.kmp.symbol.VariableSymbol

val MiuixIcons.Symbol.MirrorWindow: VariableSymbol
    get() = _mirrorWindow ?: VariableSymbol(
        name = "MirrorWindow",
        category = SymbolCategory.Content,
        encodedData = "=.J#C.!l!G<wuW#luDF#e)-t(-`/.!%-myb%'7*_H!'7;v-('W(!,(ZND#5-{o6P&#u*?G,8aU<!p?:!kF!!V'?G!!P'Q9C(FJ<!0#.,gk!!C!H#4a~+9QV9[h#!Y!,#W'mGr4Aj*!7`U!o]-%}HFJ!!2,pD`W.#G!H#=5&!GGQ9&!sF!!J8qed]X]o+LXR!0,XuQ%y4Ajb!y4{jP'&k:!?'PL@#l+WGCP38Js=(`L6cYZexZRo7Zpel_L4cYZexZRo7[p=(`L4VF-~viDR+Is6%2!`!^%N+`!_R28wsMX'i@]Z-tx,Pb.OSA<=M;ho+4Pu0,8fsp*FhLy1X{x:R*!PFGGR+_!Y%h7[j=U7MegZ'fx1Q9&l?k>C5yVE-'wrEo78pHhO)4c.U@!>#E-1wGG/8jr&~]-,s&~*!.LGG]-_!Y%,8kg<(5MRg*'@wnE,~@!?QX7DcoDfVXGHpaSv32UCw>F-*<)5(2D^bqU3ZoFl72pcj}Rm:1(l#:waNm[^9pkXgq%A!@#VZJm,<n7Pp4l_L#c`X_j-jd5OS>UAM`hX-bx6R?4",
    ).also { _mirrorWindow = it }

private var _mirrorWindow: VariableSymbol? = null
