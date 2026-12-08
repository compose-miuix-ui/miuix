// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.blur

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.TraversableNode
import androidx.compose.ui.node.TraversableNode.Companion.TraverseDescendantsAction
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.requireGraphicsContext
import androidx.compose.ui.node.traverseDescendants
import androidx.compose.ui.platform.InspectorInfo
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.blur.internal.activeBackdropRecordings
import top.yukonga.miuix.kmp.blur.internal.recordContentLayer
import top.yukonga.miuix.kmp.material.internal.InternalGraphicsResourceApi
import top.yukonga.miuix.kmp.material.internal.awaitGraphicsResourceRefresh
import top.yukonga.miuix.kmp.material.internal.graphicsResourceLifecycle
import top.yukonga.miuix.kmp.material.internal.observeGraphicsResourceResets

/**
 * Captures the content of this composable into the given [LayerBackdrop]'s graphics layer.
 * Place this modifier on the container whose content should appear as the blurred background.
 *
 * @param backdrop The [LayerBackdrop] whose graphics layer records this composable's content.
 */
fun Modifier.layerBackdrop(backdrop: LayerBackdrop): Modifier = this then LayerBackdropElement(backdrop)

private class LayerBackdropElement(
    val backdrop: LayerBackdrop,
) : ModifierNodeElement<LayerBackdropNode>() {

    override fun create(): LayerBackdropNode = LayerBackdropNode(backdrop)

    override fun update(node: LayerBackdropNode) {
        node.updateBackdrop(backdrop)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "layerBackdrop"
        properties["backdrop"] = backdrop
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is LayerBackdropElement) return false
        return backdrop == other.backdrop
    }

    override fun hashCode(): Int = backdrop.hashCode()
}

internal interface BackdropCaptureObserver : TraversableNode {
    override val traverseKey: Any get() = Key

    fun invalidateBackdropAncestors()

    companion object {
        val Key = Any()
    }
}

@OptIn(InternalGraphicsResourceApi::class)
internal class LayerBackdropNode(
    backdrop: LayerBackdrop,
) : Modifier.Node(),
    DrawModifierNode,
    GlobalPositionAwareModifierNode,
    CompositionLocalConsumerModifierNode,
    TraversableNode {

    override val traverseKey: Any get() = Key

    private var backdrop: LayerBackdrop = backdrop
    val graphicsLayer: GraphicsLayer get() = backdrop.graphicsLayer

    private var stopObservingResets: (() -> Unit)? = null
    private var resumeJob: Job? = null
    private var coordinates: LayoutCoordinates? = null

    fun updateBackdrop(backdrop: LayerBackdrop) {
        if (this.backdrop === backdrop) return
        val layerChanged = graphicsLayer !== backdrop.graphicsLayer
        this.backdrop.layerCoordinates = null
        this.backdrop = backdrop
        backdrop.layerCoordinates = coordinates
        if (layerChanged) invalidateBackdropDescendants()
        invalidateDraw()
    }

    private var contentLayer: GraphicsLayer? = null
    private var activeUnderlay: (DrawScope.() -> Unit)? = null

    private val contentOnlyRecordBlock: ContentDrawScope.() -> Unit = { drawContent() }

    private val underlayCompositeRecordBlock: ContentDrawScope.() -> Unit = {
        val bg = backdrop.backgroundColor()
        if (bg.isSpecified) {
            drawRect(bg)
        }
        activeUnderlay?.invoke(this)
        contentLayer?.let { drawLayer(it) }
    }

    private val defaultRecordBlock: ContentDrawScope.() -> Unit = {
        val bg = backdrop.backgroundColor()
        if (bg.isSpecified) {
            drawRect(bg)
        }
        drawContent()
    }

    override fun onAttach() {
        sideEffect { invalidateBackdropDescendants() }
        val ownerLifecycle = graphicsResourceLifecycle() ?: return
        stopObservingResets = observeGraphicsResourceResets(ownerLifecycle) { generation ->
            resumeJob?.cancel()
            recreateGraphicsResources()
            resumeJob = coroutineScope.launch {
                if (awaitGraphicsResourceRefresh(ownerLifecycle, generation) != null) recreateGraphicsResources()
            }
        }
    }

    private fun recreateGraphicsResources() {
        releaseContentLayer()
        invalidateDraw()
    }

    private fun ContentDrawScope.recordBackdropLayer(layer: GraphicsLayer, block: ContentDrawScope.() -> Unit) {
        val recordings = activeBackdropRecordings
        recordings.add(graphicsLayer)
        try {
            recordContentLayer(layer, block)
        } finally {
            recordings.removeAt(recordings.lastIndex)
        }
    }

    override fun ContentDrawScope.draw() {
        val underlay = backdrop.onDrawUnderlay()
        if (underlay == null) {
            recordBackdropLayer(graphicsLayer, defaultRecordBlock)
            drawLayer(graphicsLayer)
        } else {
            val layer = contentLayer ?: requireGraphicsContext().createGraphicsLayer().also { contentLayer = it }
            recordBackdropLayer(layer, contentOnlyRecordBlock)
            drawLayer(layer)
            activeUnderlay = underlay
            try {
                recordBackdropLayer(graphicsLayer, underlayCompositeRecordBlock)
            } finally {
                activeUnderlay = null
            }
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        if (coordinates.isAttached) {
            this.coordinates = coordinates
            backdrop.layerCoordinates = coordinates
        }
    }

    override fun onDetach() {
        invalidateBackdropDescendants()
        resumeJob?.cancel()
        resumeJob = null
        stopObservingResets?.invoke()
        stopObservingResets = null
        coordinates = null
        backdrop.layerCoordinates = null
        releaseContentLayer()
        activeUnderlay = null
    }

    private fun invalidateBackdropDescendants() {
        if (!isAttached) return

        traverseDescendants(BackdropCaptureObserver.Key) { descendant ->
            (descendant as BackdropCaptureObserver).invalidateBackdropAncestors()
            TraverseDescendantsAction.ContinueTraversal
        }
    }

    private fun releaseContentLayer() {
        contentLayer?.let { requireGraphicsContext().releaseGraphicsLayer(it) }
        contentLayer = null
    }

    companion object {
        val Key = Any()
    }
}
