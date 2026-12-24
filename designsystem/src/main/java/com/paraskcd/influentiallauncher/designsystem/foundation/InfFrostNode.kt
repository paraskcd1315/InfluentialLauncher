// Copyright 2026 Paras Mohandas Khanchandani Chandani
// All rights reserved.

package com.paraskcd.influentiallauncher.designsystem.foundation

import android.graphics.Matrix
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.unit.IntSize

internal data class InfFrostElement(
    private val frost: InfFrost,
    private val shape: Shape,
    private val tint: Color,
) : ModifierNodeElement<InfFrostNode>() {
    override fun create() = InfFrostNode(frost, shape, tint)

    override fun update(node: InfFrostNode) {
        node.frost = frost
        node.shape = shape
        node.tint = tint
        node.invalidateDraw()
    }
}

internal class InfFrostNode(var frost: InfFrost, var shape: Shape, var tint: Color) :
    Modifier.Node(), DrawModifierNode, GlobalPositionAwareModifierNode {
    private val matrix = Matrix()
    private var origin = Offset.Zero
    private var screen = IntSize.Zero
    private var source: ImageBitmap? = null
    private var shader: Shader? = null
    private var brush: ShaderBrush? = null

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val position = coordinates.positionInRoot()
        val root = coordinates.findRootCoordinates().size
        if (position == origin && root == screen) return
        origin = position
        screen = root
        invalidateDraw()
    }

    override fun ContentDrawScope.draw() {
        val outline = shape.createOutline(size, layoutDirection, this)
        frost.image?.let(::brushOf)?.let { drawOutline(outline, it) }
        drawOutline(outline, tint)
        drawContent()
    }

    private fun brushOf(image: ImageBitmap): ShaderBrush? {
        if (screen.width == 0 || screen.height == 0) return null
        if (image !== source) {
            val created = ImageShader(image)
            source = image
            shader = created
            brush = ShaderBrush(created)
        }
        matrix.setScale(screen.width.toFloat() / image.width, screen.height.toFloat() / image.height)
        matrix.postTranslate(-origin.x, -origin.y)
        shader?.setLocalMatrix(matrix)
        return brush
    }
}
