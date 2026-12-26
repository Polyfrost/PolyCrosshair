package org.polyfrost.crosshair.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.polyfrost.crosshair.config.CrosshairShape
import org.polyfrost.crosshair.config.ShapeType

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

    @Test
    fun `fitted arms end on the grid at every gap`() {
        for (cells in listOf(7, 15, 31, 63)) {
            for (gap in 0..cells) {
                val shape = CrosshairShape(width = cells, height = cells, gap = gap).fit(cells)
                assertEquals(cells / 2, shape.gap + shape.width, "$cells cells, gap $gap")
                assertNotEquals(0, shape.render(cells, -1)[0, cells / 2], "$cells cells, gap $gap")
            }
        }
    }

    @Test
    fun `fitted X arms are never cut off`() {
        for (cells in listOf(7, 15, 31, 63)) {
            for (thickness in 1..cells) {
                for (gap in 0..cells) {
                    val shape = CrosshairShape(ShapeType.X, width = cells, gap = gap, thickness = thickness).fit(cells)
                    assertTrue(shape.width > 0, "$cells cells, $shape")
                    val roomy = shape.render(cells * 3, -1).argb.count { it != 0 }
                    assertEquals(roomy, shape.render(cells, -1).argb.count { it != 0 }, "$cells cells, $shape")
                }
            }
        }
    }
}
