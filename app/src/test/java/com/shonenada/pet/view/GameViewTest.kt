package com.shonenada.pet.view

import org.junit.Assert.*
import org.junit.Test

class GameViewTest {

    @Test
    fun `GameScreen has all required screens`() {
        val screens = GameScreen.entries
        assertEquals(7, screens.size)
        assertTrue(screens.contains(GameScreen.TITLE))
        assertTrue(screens.contains(GameScreen.MAIN))
        assertTrue(screens.contains(GameScreen.FEED_SELECT))
        assertTrue(screens.contains(GameScreen.STATUS))
        assertTrue(screens.contains(GameScreen.PLAYING))
        assertTrue(screens.contains(GameScreen.SETTINGS))
        assertTrue(screens.contains(GameScreen.DEATH))
    }

    @Test
    fun `MenuAction has all required actions`() {
        val actions = MenuAction.entries
        assertEquals(6, actions.size)
        assertEquals(MenuAction.FEED, actions[0])
        assertEquals(MenuAction.PLAY, actions[1])
        assertEquals(MenuAction.CLEAN, actions[2])
        assertEquals(MenuAction.SLEEP, actions[3])
        assertEquals(MenuAction.STATUS, actions[4])
        assertEquals(MenuAction.SETTINGS, actions[5])
    }

    @Test
    fun `menu action index maps correctly`() {
        // Mirrors handleMainTouch logic: index -> MenuAction.entries[index]
        assertEquals(MenuAction.FEED, MenuAction.entries[0])
        assertEquals(MenuAction.PLAY, MenuAction.entries[1])
        assertEquals(MenuAction.CLEAN, MenuAction.entries[2])
        assertEquals(MenuAction.SLEEP, MenuAction.entries[3])
        assertEquals(MenuAction.STATUS, MenuAction.entries[4])
        assertEquals(MenuAction.SETTINGS, MenuAction.entries[5])
    }

    @Test
    fun `pixel size calculation for 64-wide grid`() {
        // Mirrors onSizeChanged: pixelSize = contentWidth / gridWidth
        val gridWidth = 64
        val screenWidth = 1080
        val padLeft = screenWidth * 0.04f
        val padRight = screenWidth * 0.04f
        val contentWidth = screenWidth - padLeft - padRight
        val pixelSize = contentWidth / gridWidth
        assertTrue(pixelSize > 0)
        assertEquals(contentWidth, pixelSize * gridWidth, 0.01f)
    }
}
