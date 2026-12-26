// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.sharedtransition

import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.FixedScale
import androidx.compose.ui.layout.ScaleFactor
import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotSame
import kotlin.test.assertSame

class SharedBoundsResizeModeTest {

    @Test
    fun defaultScaleToBoundsUsesFillWidthCenteredSingletonAndValueEquality() {
        val defaultMode = SharedBoundsResizeMode.scaleToBounds() as ScaleToBoundsImpl
        assertEquals(ContentScale.FillWidth, defaultMode.contentScale)
        assertEquals(Alignment.Center, defaultMode.alignment)
        assertSame(SharedBoundsResizeMode.scaleToBounds(), SharedBoundsResizeMode.scaleToBounds(ContentScale.FillWidth, Alignment.Center))
        assertEquals(
            SharedBoundsResizeMode.scaleToBounds(ContentScale.Crop, Alignment.TopStart),
            SharedBoundsResizeMode.scaleToBounds(ContentScale.Crop, Alignment.TopStart),
        )
        val customScale = FixedScale(1.5f)
        assertNotSame(
            SharedBoundsResizeMode.scaleToBounds(customScale, Alignment.Center),
            SharedBoundsResizeMode.scaleToBounds(customScale, Alignment.Center),
        )
    }

    @Test
    fun fillWidthAndFillHeightScaleByRespectiveAxisAndRespectAlignment() {
        val dest = Rect(left = 10f, top = 20f, right = 310f, bottom = 470f) // 300x450
        val layer = Size(width = 200f, height = 100f)

        val fillWidthTopStart = computeAlignedScaledLayerPlacement(
            destRect = dest,
            layerSize = layer,
            contentScale = ContentScale.FillWidth,
            alignment = Alignment.TopStart,
            layoutDirection = LayoutDirection.Ltr,
        )
        assertEquals(1.5f, fillWidthTopStart.scaleX, 1e-4f)
        assertEquals(1.5f, fillWidthTopStart.scaleY, 1e-4f)
        assertEquals(10f, fillWidthTopStart.topLeft.x, 1e-3f)
        assertEquals(20f, fillWidthTopStart.topLeft.y, 1e-3f)

        val fillWidthCenterStart = computeAlignedScaledLayerPlacement(
            destRect = dest,
            layerSize = layer,
            contentScale = ContentScale.FillWidth,
            alignment = Alignment.CenterStart,
            layoutDirection = LayoutDirection.Ltr,
        )
        // Scaled size is 300x150 inside 300x450 -> centered vertically at y = 20 + (450 - 150) / 2 = 170.
        assertEquals(10f, fillWidthCenterStart.topLeft.x, 1e-3f)
        assertEquals(170f, fillWidthCenterStart.topLeft.y, 1e-3f)

        val fillHeightCenter = computeAlignedScaledLayerPlacement(
            destRect = dest,
            layerSize = layer,
            contentScale = ContentScale.FillHeight,
            alignment = Alignment.Center,
            layoutDirection = LayoutDirection.Ltr,
        )
        // Height scale is 4.5x -> scaled size 900x450 inside 300x450 -> x = 10 + (300 - 900) / 2 = -290.
        assertEquals(4.5f, fillHeightCenter.scaleX, 1e-4f)
        assertEquals(4.5f, fillHeightCenter.scaleY, 1e-4f)
        assertEquals(-290f, fillHeightCenter.topLeft.x, 1e-3f)
        assertEquals(20f, fillHeightCenter.topLeft.y, 1e-3f)
    }

    @Test
    fun supportsCropFitInsideNoneFillBoundsFixedAndCustomContentScale() {
        val dest = Rect(left = 0f, top = 0f, right = 300f, bottom = 150f)
        val smallLayer = Size(width = 100f, height = 100f)
        val largeLayer = Size(width = 400f, height = 200f)

        val crop = computeAlignedScaledLayerPlacement(dest, smallLayer, ContentScale.Crop, Alignment.Center, LayoutDirection.Ltr)
        assertEquals(3f, crop.scaleX, 1e-4f)
        assertEquals(3f, crop.scaleY, 1e-4f)

        val fit = computeAlignedScaledLayerPlacement(dest, smallLayer, ContentScale.Fit, Alignment.Center, LayoutDirection.Ltr)
        assertEquals(1.5f, fit.scaleX, 1e-4f)
        assertEquals(1.5f, fit.scaleY, 1e-4f)

        val insideSmall = computeAlignedScaledLayerPlacement(dest, smallLayer, ContentScale.Inside, Alignment.Center, LayoutDirection.Ltr)
        assertEquals(1f, insideSmall.scaleX, 1e-4f)
        assertEquals(1f, insideSmall.scaleY, 1e-4f)
        assertEquals(100f, insideSmall.topLeft.x, 1e-3f)
        assertEquals(25f, insideSmall.topLeft.y, 1e-3f)

        val insideLarge = computeAlignedScaledLayerPlacement(dest, largeLayer, ContentScale.Inside, Alignment.Center, LayoutDirection.Ltr)
        assertEquals(0.75f, insideLarge.scaleX, 1e-4f)
        assertEquals(0.75f, insideLarge.scaleY, 1e-4f)

        val none = computeAlignedScaledLayerPlacement(dest, smallLayer, ContentScale.None, Alignment.BottomEnd, LayoutDirection.Ltr)
        assertEquals(1f, none.scaleX, 1e-4f)
        assertEquals(1f, none.scaleY, 1e-4f)
        assertEquals(200f, none.topLeft.x, 1e-3f)
        assertEquals(50f, none.topLeft.y, 1e-3f)

        val fillBounds = computeAlignedScaledLayerPlacement(dest, smallLayer, ContentScale.FillBounds, Alignment.TopStart, LayoutDirection.Ltr)
        assertEquals(3f, fillBounds.scaleX, 1e-4f)
        assertEquals(1.5f, fillBounds.scaleY, 1e-4f)
        assertEquals(0f, fillBounds.topLeft.x, 1e-3f)
        assertEquals(0f, fillBounds.topLeft.y, 1e-3f)

        val fixed = computeAlignedScaledLayerPlacement(dest, smallLayer, FixedScale(2f), Alignment.Center, LayoutDirection.Ltr, extraScale = 1.25f)
        assertEquals(2.5f, fixed.scaleX, 1e-4f)
        assertEquals(2.5f, fixed.scaleY, 1e-4f)

        val customNonUniform = object : ContentScale {
            override fun computeScaleFactor(srcSize: Size, dstSize: Size): ScaleFactor = ScaleFactor(2f, 0.5f)
        }
        val custom = computeAlignedScaledLayerPlacement(dest, smallLayer, customNonUniform, Alignment.TopStart, LayoutDirection.Rtl)
        assertEquals(2f, custom.scaleX, 1e-4f)
        assertEquals(0.5f, custom.scaleY, 1e-4f)
        // RTL TopStart aligns scaled width 200 to the right edge of 300 -> x = 100.
        assertEquals(100f, custom.topLeft.x, 1e-3f)
        assertEquals(0f, custom.topLeft.y, 1e-3f)
    }

    @Test
    fun guardsDegenerateSizesAndNonFiniteCustomScaleFactors() {
        val dest = Rect(left = 0f, top = 0f, right = 100f, bottom = 100f)
        val zeroLayer = Size(width = 0f, height = 50f)

        val degenerate = computeAlignedScaledLayerPlacement(dest, zeroLayer, ContentScale.FillWidth, Alignment.TopStart, LayoutDirection.Ltr)
        assertEquals(1f, degenerate.scaleX, 1e-4f)
        assertEquals(1f, degenerate.scaleY, 1e-4f)

        val brokenScale = object : ContentScale {
            override fun computeScaleFactor(srcSize: Size, dstSize: Size): ScaleFactor = ScaleFactor(Float.NaN, -2f)
        }
        val guarded = computeAlignedScaledLayerPlacement(dest, Size(50f, 50f), brokenScale, Alignment.TopStart, LayoutDirection.Ltr)
        assertEquals(1f, guarded.scaleX, 1e-4f)
        assertEquals(1f, guarded.scaleY, 1e-4f)
    }
}
