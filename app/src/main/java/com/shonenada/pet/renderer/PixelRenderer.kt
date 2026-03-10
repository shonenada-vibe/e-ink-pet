package com.shonenada.pet.renderer

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

/**
 * Renders pixel art sprites onto an Android Canvas.
 * All rendering is pure black and white with no anti-aliasing,
 * optimized for e-ink displays.
 */
class PixelRenderer {

    val blackPaint = Paint().apply {
        color = Color.BLACK
        isAntiAlias = false
        style = Paint.Style.FILL
    }

    private val whitePaint = Paint().apply {
        color = Color.WHITE
        isAntiAlias = false
        style = Paint.Style.FILL
    }

    /**
     * Draw a sprite at the given logical position.
     * @param canvas The canvas to draw on
     * @param sprite 2D boolean array (true=black, false=skip)
     * @param x Left position in pixels
     * @param y Top position in pixels
     * @param pixelSize Size of each logical pixel in screen pixels
     */
    fun drawSprite(canvas: Canvas, sprite: Array<BooleanArray>, x: Float, y: Float, pixelSize: Float) {
        for (row in sprite.indices) {
            for (col in sprite[row].indices) {
                if (sprite[row][col]) {
                    canvas.drawRect(
                        x + col * pixelSize,
                        y + row * pixelSize,
                        x + (col + 1) * pixelSize,
                        y + (row + 1) * pixelSize,
                        blackPaint
                    )
                }
            }
        }
    }

    /**
     * Draw a stat bar as filled pixel blocks.
     * @param canvas The canvas to draw on
     * @param value Stat value 0-100
     * @param x Left position
     * @param y Top position
     * @param totalBlocks Number of blocks to divide the bar into
     * @param blockWidth Width of each block in screen pixels
     * @param blockHeight Height of each block in screen pixels
     * @param gap Gap between blocks in screen pixels
     */
    fun drawStatBar(
        canvas: Canvas,
        value: Int,
        x: Float,
        y: Float,
        totalBlocks: Int = 10,
        blockWidth: Float,
        blockHeight: Float,
        gap: Float = 2f
    ) {
        val filledBlocks = (value * totalBlocks) / 100

        for (i in 0 until totalBlocks) {
            val blockX = x + i * (blockWidth + gap)
            val paint = if (i < filledBlocks) blackPaint else whitePaint

            // Draw block
            canvas.drawRect(blockX, y, blockX + blockWidth, y + blockHeight, paint)
            // Draw border
            canvas.drawRect(blockX, y, blockX + blockWidth, y + blockHeight, Paint().apply {
                color = Color.BLACK
                isAntiAlias = false
                style = Paint.Style.STROKE
                strokeWidth = 1f
            })
        }
    }

    /**
     * Draw simple pixel text using the system paint (not pixel font).
     * For e-ink, we use a simple monospace approach.
     */
    fun drawText(canvas: Canvas, text: String, x: Float, y: Float, textSize: Float) {
        val textPaint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = false
            this.textSize = textSize
            typeface = android.graphics.Typeface.MONOSPACE
        }
        canvas.drawText(text, x, y, textPaint)
    }

    /** Fill the entire canvas with white */
    fun clearScreen(canvas: Canvas) {
        canvas.drawColor(Color.WHITE)
    }
}
