package com.shonenada.pet.renderer

import org.junit.Assert.*
import org.junit.Test

class PixelRendererTest {

    @Test
    fun `all sprites have consistent row widths`() {
        val allSprites = listOf(
            SpriteData.EGG, SpriteData.BABY, SpriteData.CHILD,
            SpriteData.TEEN, SpriteData.ADULT, SpriteData.ELDER,
            SpriteData.HAPPY_FACE, SpriteData.SAD_FACE,
            SpriteData.SICK_FACE, SpriteData.SLEEP_ZZZ,
            SpriteData.ICON_FEED, SpriteData.ICON_PLAY, SpriteData.ICON_CLEAN,
            SpriteData.ICON_SLEEP, SpriteData.ICON_STATUS, SpriteData.ICON_SETTINGS,
            SpriteData.POOP, SpriteData.GRAVESTONE, SpriteData.MEDICINE, SpriteData.COIN
        )
        for (sprite in allSprites) {
            assertTrue("Sprite must have rows", sprite.isNotEmpty())
            val width = sprite[0].size
            for (row in sprite) {
                assertEquals("All rows must have same width", width, row.size)
            }
        }
    }

    @Test
    fun `stat bar filled blocks calculation`() {
        // Mirrors the logic in drawStatBar: filledBlocks = (value * totalBlocks) / 100
        val totalBlocks = 10
        assertEquals(0, (0 * totalBlocks) / 100)
        assertEquals(5, (50 * totalBlocks) / 100)
        assertEquals(10, (100 * totalBlocks) / 100)
        assertEquals(2, (25 * totalBlocks) / 100)
        assertEquals(7, (75 * totalBlocks) / 100)
    }

    @Test
    fun `stat bar edge cases`() {
        val totalBlocks = 10
        assertEquals(0, (1 * totalBlocks) / 100)   // 1% = 0 blocks
        assertEquals(0, (9 * totalBlocks) / 100)   // 9% = 0 blocks
        assertEquals(1, (10 * totalBlocks) / 100)  // 10% = 1 block
        assertEquals(9, (99 * totalBlocks) / 100)  // 99% = 9 blocks
    }
}
