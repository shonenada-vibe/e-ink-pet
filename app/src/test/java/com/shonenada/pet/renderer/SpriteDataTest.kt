package com.shonenada.pet.renderer

import com.shonenada.pet.animation.PetAnimationAction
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
            SpriteData.SICK_FACE, SpriteData.SLEEP_ZZZ, SpriteData.COIN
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
        assertSame(SpriteData.EGG, SpriteData.getPetSprite(PetStage.EGG))
        assertSame(SpriteData.BABY, SpriteData.getPetSprite(PetStage.BABY))
        assertSame(SpriteData.CHILD, SpriteData.getPetSprite(PetStage.CHILD))
        assertSame(SpriteData.TEEN, SpriteData.getPetSprite(PetStage.TEEN))
        assertSame(SpriteData.ADULT, SpriteData.getPetSprite(PetStage.ADULT))
        assertSame(SpriteData.ELDER, SpriteData.getPetSprite(PetStage.ELDER))
    }

    @Test
    fun `sprites contain black pixels`() {
        val sprites = listOf(
            SpriteData.EGG, SpriteData.BABY, SpriteData.CHILD,
            SpriteData.TEEN, SpriteData.ADULT, SpriteData.ELDER,
            SpriteData.POOP, SpriteData.GRAVESTONE, SpriteData.COIN
        )
        for (sprite in sprites) {
            val hasBlack = sprite.any { row -> row.any { it } }
            assertTrue("Sprite should contain at least one black pixel", hasBlack)
        }
    }

    @Test
    fun `all animation actions expose multi frame sequences`() {
        for (action in PetAnimationAction.entries) {
            val frames = SpriteData.getAnimationFrames(PetStage.ADULT, action)
            assertTrue("Animation $action should have at least 2 frames", frames.size >= 2)
            for (frame in frames) {
                assertEquals(16, frame.sprite.size)
                assertEquals(16, frame.sprite[0].size)
            }
        }
    }

    @Test
    fun `animation overlays stay black and white`() {
        val frame = SpriteData.getAnimationFrames(PetStage.ADULT, PetAnimationAction.SLEEP).first()
        assertTrue(frame.overlays.isNotEmpty())
        val hasBlackPixels = frame.overlays
            .flatMap { it.sprite.asList() }
            .any { row -> row.any { pixel -> pixel } }
        assertTrue(hasBlackPixels)
    }
}
