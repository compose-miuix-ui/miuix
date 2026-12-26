// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import top.yukonga.miuix.kmp.sharedtransition.internal.FrameScopedLayerPool
import top.yukonga.miuix.kmp.sharedtransition.internal.InternalSharedTransitionApi
import top.yukonga.miuix.kmp.sharedtransition.internal.SharedLayerAllocator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(InternalSharedTransitionApi::class)
class FrameScopedLayerPoolTest {

    private class FakeLayer(val id: Int) {
        var released: Boolean = false
    }

    private class FakeAllocator : SharedLayerAllocator<FakeLayer> {
        private var nextId = 1
        var createdCount = 0
        var releasedCount = 0
        var failAllocation = false

        override fun createLayer(): FakeLayer? {
            if (failAllocation) return null
            createdCount++
            return FakeLayer(nextId++)
        }

        override fun releaseLayer(layer: FakeLayer) {
            if (!layer.released) {
                layer.released = true
                releasedCount++
            }
        }

        override fun isUsable(layer: FakeLayer): Boolean = !layer.released
    }

    @Test
    fun reusesSameSlotAcrossConsecutiveFrames() {
        val allocator = FakeAllocator()
        val pool = FrameScopedLayerPool<FakeLayer> { !it.released }

        val frame1 = assertNotNull(pool.acquire("session-1", "hero", allocator))
        pool.pruneUnused(allocator)

        val frame2 = assertNotNull(pool.acquire("session-1", "hero", allocator))
        pool.pruneUnused(allocator)

        assertSame(frame1, frame2)
        assertEquals(1, allocator.createdCount)
        assertEquals(0, allocator.releasedCount)
    }

    @Test
    fun isolatesConcurrentSessionsSharingSameKey() {
        val allocator = FakeAllocator()
        val pool = FrameScopedLayerPool<FakeLayer> { !it.released }

        val layerA = assertNotNull(pool.acquire("session-A", "card", allocator))
        val layerB = assertNotNull(pool.acquire("session-B", "card", allocator))
        pool.pruneUnused(allocator)

        assertNotSame(layerA, layerB)
        assertEquals(2, allocator.createdCount)
        assertEquals(0, allocator.releasedCount)

        // Next frame only session-B stays active; session-A's layer must be released.
        val nextLayerB = assertNotNull(pool.acquire("session-B", "card", allocator))
        pool.pruneUnused(allocator)

        assertSame(layerB, nextLayerB)
        assertTrue(layerA.released)
        assertFalse(layerB.released)
        assertEquals(1, allocator.releasedCount)
    }

    @Test
    fun isolatesRepeatedAcquisitionsWithinSameFrameAndPrunesExtraSlots() {
        val allocator = FakeAllocator()
        val pool = FrameScopedLayerPool<FakeLayer> { !it.released }

        val firstDraw = assertNotNull(pool.acquire("session-1", "hero", allocator))
        val secondDraw = assertNotNull(pool.acquire("session-1", "hero", allocator))
        pool.pruneUnused(allocator)

        assertNotSame(firstDraw, secondDraw)
        assertEquals(2, allocator.createdCount)
        assertEquals(0, allocator.releasedCount)

        // Subsequent frame draws the key only once; the second occurrence slot is pruned.
        val nextDraw = assertNotNull(pool.acquire("session-1", "hero", allocator))
        pool.pruneUnused(allocator)

        assertSame(firstDraw, nextDraw)
        assertFalse(firstDraw.released)
        assertTrue(secondDraw.released)
        assertEquals(1, allocator.releasedCount)
    }

    @Test
    fun recreatesReleasedSlotAndDropsDeadSlotWhenAllocationFails() {
        val allocator = FakeAllocator()
        val pool = FrameScopedLayerPool<FakeLayer> { !it.released }

        val original = assertNotNull(pool.acquire("session-1", "hero", allocator))
        pool.pruneUnused(allocator)

        original.released = true
        val recreated = assertNotNull(pool.acquire("session-1", "hero", allocator))
        pool.pruneUnused(allocator)

        assertNotSame(original, recreated)
        assertEquals(2, allocator.createdCount)

        recreated.released = true
        allocator.failAllocation = true
        assertNull(pool.acquire("session-1", "hero", allocator))
        pool.pruneUnused(allocator)

        allocator.failAllocation = false
        val recovered = assertNotNull(pool.acquire("session-1", "hero", allocator))
        assertNotSame(recreated, recovered)
        pool.releaseAll(allocator)
        assertTrue(recovered.released)
    }
}
