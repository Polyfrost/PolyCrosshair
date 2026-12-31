package org.polyfrost.crosshair.test

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.polyfrost.crosshair.config.CrosshairPixels
import org.polyfrost.crosshair.config.GridSize
import org.polyfrost.crosshair.config.LegacyCrosshairs
import java.nio.file.Files
import java.nio.file.Path

class LegacyCrosshairsTest {

    @Test
    fun `every legacy canvas keeps all of its pixels`() {
        for (size in 15..32) {
            val full = filled(size, size)
            val fitted = full.fitted()
            assertEquals(GridSize.fitting(size).cells, fitted.size, "$size")
            assertArrayEquals(full.art(), fitted.art(), "$size")
        }
    }

    @Test
    fun `a 16x16 canvas with an empty edge moves to the 1x grid unchanged`() {
        val fitted = filled(16, 15).fitted()

        assertEquals(15, fitted.size)
        assertArrayEquals(filled(15, 15).argb, fitted.argb)
    }

    @Test
    fun `designs are found once in every profile and cluster`(@TempDir root: Path) {
        val game = root.resolve("clusters/1.8.9 Fabric")
        val first = filled(16, 15)
        val second = filled(16, 16)
        val current = filled(15, 3)
        write(game, "Default Profile", listOf(first, first, CrosshairPixels(15)), current)
        write(root.resolve("clusters/1.8.9 Forge"), "PvP", listOf(first, second), CrosshairPixels(15))
        val broken = Files.createDirectories(game.resolve("OneConfig/profiles/Broken/polycrosshair"))
        Files.write(broken.resolve("config.json"), "{".toByteArray())

        assertEquals(listOf(first, current, second).map { it.fitted().toBase64() }, LegacyCrosshairs.find(game))
    }

    @Test
    fun `other game folders are left alone outside clusters`(@TempDir root: Path) {
        val game = Files.createDirectories(root.resolve("instances/new"))
        write(root.resolve("instances/old"), "Default Profile", listOf(filled(16, 15)), CrosshairPixels(15))

        assertEquals(emptyList<String>(), LegacyCrosshairs.find(game))
    }

    @Test
    fun `saved crosshairs come first and are not repeated`() {
        assertEquals("a,b,c", LegacyCrosshairs.merge("a,b", listOf("b", "c")))
        assertEquals("c", LegacyCrosshairs.merge(null, listOf("c")))
    }

    private fun filled(size: Int, art: Int) = CrosshairPixels(size).also {
        for (y in 0 until art) for (x in 0 until art) it[x, y] = 0xFF000000.toInt() or (y shl 8) or x
    }

    private fun CrosshairPixels.art() = argb.filter { it != 0 }.toIntArray()

    private fun write(game: Path, profile: String, saved: List<CrosshairPixels>, current: CrosshairPixels) {
        val folder = Files.createDirectories(game.resolve("OneConfig/profiles/$profile/polycrosshair"))
        val entries = saved.joinToString(",") { entry(it) }
        Files.write(folder.resolve("config.json"), """{"newCrosshairs":[$entries],"newCurrentCrosshair":${entry(current)}}""".toByteArray())
    }

    private fun entry(pixels: CrosshairPixels) = """{"img":"${pixels.toBase64()}","scale":100}"""
}
