package com.shonenada.pet.renderer

import com.shonenada.pet.model.PetStage
import org.junit.Assert.*
import org.junit.Test

class SpriteDataTest {

    @Test
    fun `pet sprites are 16x16`() {
        val sprites = listOf(
            SpriteData.EGG, SpriteData.BABY, SpriteData.CHILD,
            SpriteData.TEEN, SpriteData.ADULT, SpriteData.ELDER
        )
        for (sprite in sprites) {
            assertEquals(16, sprite.size)
            for (row in sprite) {
                assertEquals(16, row.size)
            }
        }
    }

    @Test
    fun `mood overlays are 8x8`() {
        val overlays = listOf(
            SpriteData.HAPPY_FACE, SpriteData.SAD_FACE,
            SpriteData.SICK_FACE, SpriteData.SLEEP_ZZZ
        )
        for (overlay in overlays) {
            assertEquals(8, overlay.size)
            for (row in overlay) {
                assertEquals(8, row.size)
            }
        }
    }

    @Test
    fun `action icons are 12x12`() {
        val icons = listOf(
            SpriteData.ICON_FEED, SpriteData.ICON_PLAY, SpriteData.ICON_CLEAN,
            SpriteData.ICON_SLEEP, SpriteData.ICON_STATUS, SpriteData.ICON_SETTINGS,
            SpriteData.MEDICINE
        )
        for (icon in icons) {
            assertEquals(12, icon.size)
            for (row in icon) {
                assertEquals(12, row.size)
            }
        }
    }

    @Test
    fun `poop sprite is 8x8`() {
        assertEquals(8, SpriteData.POOP.size)
        for (row in SpriteData.POOP) {
            assertEquals(8, row.size)
        }
    }

    @Test
    fun `gravestone sprite is 16x16`() {
        assertEquals(16, SpriteData.GRAVESTONE.size)
        for (row in SpriteData.GRAVESTONE) {
            assertEquals(16, row.size)
        }
    }

    @Test
    fun `getPetSprite returns correct sprite for each stage`() {
        assertEquals(SpriteData.EGG, SpriteData.getPetSprite(PetStage.EGG))
        assertEquals(SpriteData.BABY, SpriteData.getPetSprite(PetStage.BABY))
        assertEquals(SpriteData.CHILD, SpriteData.getPetSprite(PetStage.CHILD))
        assertEquals(SpriteData.TEEN, SpriteData.getPetSprite(PetStage.TEEN))
        assertEquals(SpriteData.ADULT, SpriteData.getPetSprite(PetStage.ADULT))
        assertEquals(SpriteData.ELDER, SpriteData.getPetSprite(PetStage.ELDER))
    }

    @Test
    fun `sprites contain black pixels`() {
        val sprites = listOf(
            SpriteData.EGG, SpriteData.BABY, SpriteData.CHILD,
            SpriteData.TEEN, SpriteData.ADULT, SpriteData.ELDER,
            SpriteData.POOP, SpriteData.GRAVESTONE
        )
        for (sprite in sprites) {
            val hasBlack = sprite.any { row -> row.any { it } }
            assertTrue("Sprite should contain at least one black pixel", hasBlack)
        }
    }
}
