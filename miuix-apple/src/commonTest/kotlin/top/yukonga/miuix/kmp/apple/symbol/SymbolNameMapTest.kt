// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.apple.symbol

import top.yukonga.miuix.kmp.apple.icon.PhosphorData
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SymbolNameMapTest {
    @Test
    fun everyMappedNameHasRegularArtwork() {
        for ((sfName, phosphorName) in SfToPhosphorNames) {
            assertTrue(
                PhosphorData.paths.containsKey("$phosphorName:regular"),
                "No Phosphor data for $sfName -> $phosphorName",
            )
        }
    }

    @Test
    fun fillSuffixSelectsFillVariant() {
        val regular = PhosphorSymbolProvider.imageVector("house", SymbolWeight.Regular)
        val filled = PhosphorSymbolProvider.imageVector("house.fill", SymbolWeight.Regular)
        assertNotNull(regular)
        assertNotNull(filled)
        assertEquals("house:regular", regular.name)
        assertEquals("house:fill", filled.name)
    }

    @Test
    fun heavyWeightsUseBoldVariant() {
        assertEquals("heart:bold", PhosphorSymbolProvider.imageVector("heart", SymbolWeight.Bold)?.name)
        assertEquals("heart:regular", PhosphorSymbolProvider.imageVector("heart", SymbolWeight.Medium)?.name)
    }

    @Test
    fun unknownNameReturnsNull() {
        assertNull(PhosphorSymbolProvider.imageVector("not.a.real.symbol", SymbolWeight.Regular))
    }
}
