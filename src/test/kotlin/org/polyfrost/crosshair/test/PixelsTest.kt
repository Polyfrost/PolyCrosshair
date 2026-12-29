package org.polyfrost.crosshair.test

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.polyfrost.crosshair.config.CrosshairPixels

class PixelsTest {

    @Test
    fun `saved crosshairs keep every color channel`() {
        val argb = intArrayOf(0xFF102030.toInt(), 0x80AABBCC.toInt(), 0, -1)

        assertArrayEquals(argb, CrosshairPixels.fromBase64(CrosshairPixels(2, argb).toBase64())?.argb)
    }

    @Test
    fun `broken images are rejected`() {
        for (image in listOf("", "not base64", "AAAA", CrosshairPixels.DEFAULT.take(40))) assertNull(CrosshairPixels.fromBase64(image), image)
    }
}
