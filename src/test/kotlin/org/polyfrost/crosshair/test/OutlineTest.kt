package org.polyfrost.crosshair.test

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.polyfrost.crosshair.config.CrosshairPixels

class OutlineTest {

    @Test
    fun `hollow plus keeps square corners`() {
        val pixels = CrosshairPixels(7)
        for ((x, y) in listOf(3 to 2, 2 to 3, 4 to 3, 3 to 4)) pixels[x, y] = -1

        val outline = assertNotNull(pixels.outline(1f, 1))!!

        assertTrue(outline.isOpaque(2, 1))
        assertTrue(outline.isOpaque(1, 2))
        assertTrue(outline.isOpaque(3, 3))
        assertFalse(outline.isOpaque(1, 1))
        assertFalse(outline.isOpaque(3, 2))
    }
}
