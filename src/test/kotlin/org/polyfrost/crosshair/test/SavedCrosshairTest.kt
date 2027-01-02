package org.polyfrost.crosshair.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.polyfrost.crosshair.config.CrosshairCircles
import org.polyfrost.crosshair.config.CrosshairPixels
import org.polyfrost.crosshair.config.SavedCrosshair
import org.polyfrost.crosshair.config.SavedSettings
import org.polyfrost.crosshair.ui.EditorState

class SavedCrosshairTest {

    private val settings = SavedSettings(customScale = true, scale = 2.5f, smooth = true, center = false)

    @Test
    fun `entries saved before settings were stored still load`() {
        assertEquals(SavedCrosshair("abc="), SavedCrosshair.decode("abc="))
        assertEquals(SavedCrosshair("abc=", CIRCLES), SavedCrosshair.decode("abc=|$CIRCLES"))
        for (entry in listOf("abc=", "abc=|$CIRCLES")) assertEquals(entry, SavedCrosshair.decode(entry).encode())
    }

    @Test
    fun `settings are read back from every kind of entry`() {
        for (circles in listOf("", CIRCLES)) for (stored in listOf(settings, settings.copy(guiRelative = true), SavedSettings(false, 2f, false, true))) {
            val saved = SavedCrosshair("abc=", circles, stored)
            assertEquals(saved, SavedCrosshair.decode(saved.encode()))
        }
    }

    @Test
    fun `broken settings leave the drawing usable`() {
        for (broken in listOf("", "1", "1:big:1:0", "1:NaN:1:0", "1:-2:1:0")) {
            assertEquals(SavedCrosshair("abc=", CIRCLES), SavedCrosshair.decode("abc=|$CIRCLES|$broken"))
        }
    }

    @Test
    fun `saving again gives an old entry its settings without repeating it`() {
        val saved = SavedCrosshair("b", settings = settings)
        val once = saved.addTo(listOf("a", "b", "c"))

        assertEquals(listOf("a", saved.encode(), "c"), once)
        assertEquals(once, saved.addTo(once))
        assertEquals(once + saved.copy(settings = settings.copy(scale = 3f)).encode(), saved.copy(settings = settings.copy(scale = 3f)).addTo(once))
    }

    @Test
    fun `undo only restores settings for steps that changed them`() {
        var current = settings
        val state = EditorState(CrosshairPixels(15), CrosshairCircles(15), { current }, { current = it })
        state.snapshot(withSettings = true)
        val loaded = settings.copy(scale = 1f)
        current = loaded
        state.snapshot()
        val moved = settings.copy(scale = 4f)
        current = moved

        assertTrue(state.undo())
        assertEquals(moved, current)
        assertTrue(state.undo())
        assertEquals(settings, current)
        assertTrue(state.redo())
        assertEquals(moved, current)
    }

    @Test
    fun `only art half a cell off is centered`() {
        fun shift(size: Int, from: Int, until: Int, scale: Int = 1): Float {
            val pixels = CrosshairPixels(size)
            for (x in from until until) pixels[x, size / 2] = -1
            return pixels.scaled(scale).centeringShift(scale, horizontal = true)
        }

        for (scale in listOf(1, 2, 3)) {
            assertEquals(-0.5f, shift(31, 8, 24, scale))
            assertEquals(0.5f, shift(31, 7, 23, scale))
            assertEquals(0f, shift(31, 8, 23, scale))
            assertEquals(0f, shift(15, 2, 15, scale))
        }
    }

    private companion object {
        const val CIRCLES = "15;7.5:7.5:3.0:1.0:ffffffff"
    }
}
