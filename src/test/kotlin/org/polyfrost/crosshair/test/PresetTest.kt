package org.polyfrost.crosshair.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.polyfrost.crosshair.config.CrosshairPixels
import org.polyfrost.crosshair.config.CrosshairPreset

class PresetTest {

    @Test
    fun `every preset draws something`() {
        for (preset in CrosshairPreset.entries) assertFalse(preset.pixels().isEmpty(), preset.label)
    }

    @Test
    fun `digits set opacity and survive saving and tinting`() {
        val saved = CrosshairPreset.FADED_PLUS.pixels().toBase64()
        val pixels = CrosshairPixels.load(saved, 15)

        for (image in listOf(pixels, pixels.silhouette())) {
            assertEquals(229, image[7, 3] ushr 24)
            assertEquals(76, image[7, 7] ushr 24)
            assertEquals(0, image[7, 6])
        }
    }
}
