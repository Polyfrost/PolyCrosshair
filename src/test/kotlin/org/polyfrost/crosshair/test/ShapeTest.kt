package org.polyfrost.crosshair.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.polyfrost.crosshair.config.CrosshairShape

class ShapeTest {

    @Test
    fun `opposite arms line up at every thickness`() {
        for (thickness in 1..4) {
            val pixels = CrosshairShape(width = 4, height = 4, gap = 2, thickness = thickness).render(15, -1)
            for (i in 0 until 15) {
                for (d in 3..6) {
                    assertEquals(pixels[7 - d, i], pixels[7 + d, i], "thickness $thickness, row $i, distance $d")
                    assertEquals(pixels[i, 7 - d], pixels[i, 7 + d], "thickness $thickness, column $i, distance $d")
                }
            }
        }
    }
}
