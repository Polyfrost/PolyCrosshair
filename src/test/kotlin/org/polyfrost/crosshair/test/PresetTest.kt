package org.polyfrost.crosshair.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.polyfrost.crosshair.config.CrosshairPixels
import org.polyfrost.crosshair.config.CrosshairPreset
import org.polyfrost.crosshair.config.GridSize

class PresetTest {

    @Test
    fun `every preset fits every grid`() {
        for (preset in CrosshairPreset.entries) for (grid in GridSize.entries) for (stretch in listOf(true, false)) {
            val applied = CrosshairPixels.load(preset.pixels(grid.cells).toBase64(), grid.cells, stretch)
            val case = "${preset.label} on ${grid.label}, stretch $stretch"

            assertFalse(applied.isEmpty(), case)
            for (y in 0 until grid.cells) assertEquals(applied[0, y] == 0, applied[grid.cells - 1, y] == 0, case)
        }
    }

    @Test
    fun `digits set opacity and survive saving and tinting`() {
        val saved = CrosshairPreset.FADED_PLUS.pixels().toBase64()
        val pixels = CrosshairPixels.load(saved, 15)

        for (image in listOf(pixels, pixels.tintMask())) {
            assertEquals(230, image[7, 3] ushr 24)
            assertEquals(77, image[7, 7] ushr 24)
            assertEquals(0, image[7, 6])
        }
    }
}
