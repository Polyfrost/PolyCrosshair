package org.polyfrost.crosshair.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.polyfrost.crosshair.config.CrosshairPixels
import org.polyfrost.crosshair.config.CrosshairPreset
import org.polyfrost.crosshair.config.GridSize

class PresetTest {

    @Test
    fun `every preset that fits a grid keeps its shape on it`() {
        for (preset in CrosshairPreset.entries) for (grid in GridSize.entries) for (stretch in listOf(true, false)) {
            if (!preset.fits(grid.cells)) continue
            val applied = CrosshairPixels.load(preset.pixels(grid.cells).toBase64(), grid.cells, stretch)
            val case = "${preset.label} on ${grid.label}, stretch $stretch"

            assertFalse(applied.isEmpty(), case)
            if (!stretch || grid.cells <= GridSize.ONE.cells) {
                assertEquals(preset.pixels().argb.filter { it != 0 }, applied.argb.filter { it != 0 }, case)
            }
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
