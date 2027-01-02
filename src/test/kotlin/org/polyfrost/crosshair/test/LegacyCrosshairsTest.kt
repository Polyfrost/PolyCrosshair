package org.polyfrost.crosshair.test

import com.google.gson.Gson
import com.google.gson.JsonObject
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.polyfrost.crosshair.config.CrosshairCircles
import org.polyfrost.crosshair.config.CrosshairPixels
import org.polyfrost.crosshair.config.GridSize
import org.polyfrost.crosshair.config.LegacyCrosshairs
import org.polyfrost.crosshair.config.ModConfig
import org.polyfrost.crosshair.ui.EditorState
import org.polyfrost.oneconfig.api.config.v1.migrate.MigrationRunner
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.nio.file.Path
import java.util.Base64
import java.util.zip.GZIPOutputStream

class LegacyCrosshairsTest {

    @Test
    fun `importing only changes the saved crosshairs`(@TempDir root: Path) {
        val game = root.resolve("game")
        val design = filled(16, 15)
        write(game, "Default Profile", listOf(design), CrosshairPixels(15))
        val old = game.resolve("OneConfig/profiles/Default Profile/polycrosshair/config.json")
        val profile = Files.createDirectories(root.resolve("profile"))
        Files.write(profile.resolve("other.json"), "{}".toByteArray())
        val image = filled(15, 3).toBase64()
        Files.write(profile.resolve(FILE), """{"enabled":true,"normal_image":"$image","normal_grid_size":1,"normal_scale":{"scale":3.5},"favorites":"$image"}""".toByteArray())
        val before = files(root)

        migrate(game, profile)

        val after = files(root)
        assertEquals(setOf("profile/$FILE", "profile/$VERSIONS"), (after.keys + before.keys).filterTo(HashSet()) { after[it] != before[it] })
        assertEquals(before[root.relativize(old).joinToString("/")], after[root.relativize(old).joinToString("/")])
        val expected = json("""{"enabled":true,"normal_image":"$image","normal_grid_size":1,"normal_scale":{"scale":3.5},"favorites":"$image,${design.toBase64()}"}""")
        assertEquals(expected, json(after.getValue("profile/$FILE")))
        assertEquals(1, json(after.getValue("profile/$VERSIONS"))["polycrosshair"].asInt)
    }

    @Test
    fun `an unreadable config is left alone and tried again later`(@TempDir root: Path) {
        val game = root.resolve("game")
        write(game, "Default Profile", listOf(filled(16, 15)), CrosshairPixels(15))
        val profile = Files.createDirectories(root.resolve("profile"))
        Files.write(profile.resolve(FILE), "{".toByteArray())

        migrate(game, profile)

        assertEquals("{", files(root)["profile/$FILE"])
        assertFalse(json(files(root).getValue("profile/$VERSIONS")).has("polycrosshair"))
    }

    @Test
    fun `nothing is written without crosshairs to change`(@TempDir root: Path) {
        val profile = Files.createDirectories(root.resolve("profile"))

        migrate(Files.createDirectories(root.resolve("game")), profile)

        assertEquals(setOf("profile/$VERSIONS"), files(root).keys)
    }

    @Test
    fun `stored 16x16 images only move to a larger grid`(@TempDir root: Path) {
        val profile = Files.createDirectories(root.resolve("profile"))
        val small = filled(16, 15)
        val large = filled(16, 16)
        Files.write(profile.resolve(FILE), """{"normal_image":"${large.toBase64()}","normal_grid_size":1,"enemy_image":"${small.toBase64()}","enemy_grid_size":2}""".toByteArray())

        migrate(Files.createDirectories(root.resolve("game")), profile)

        val stored = json(files(root).getValue("profile/$FILE"))
        assertEquals(GridSize.TWO.ordinal, stored["normal_grid_size"].asInt)
        assertArrayEquals(large.art(), CrosshairPixels.load(stored["normal_image"].asString, 31).art())
        assertEquals(GridSize.TWO.ordinal, stored["enemy_grid_size"].asInt)
        assertEquals(31, CrosshairPixels.fromBase64(stored["enemy_image"].asString)?.size)
        assertArrayEquals(small.art(), CrosshairPixels.load(stored["enemy_image"].asString, 31, stretch = true).art())
    }

    @Test
    fun `circles keep their size when the grid grows`(@TempDir root: Path) {
        val profile = Files.createDirectories(root.resolve("profile"))
        val circles = "15;7.5:7.5:3.0:1.0:ffffffff"
        Files.write(profile.resolve(FILE), """{"normal_image":"${filled(16, 16).toBase64()}","normal_grid_size":1,"normal_circles":"$circles"}""".toByteArray())

        migrate(Files.createDirectories(root.resolve("game")), profile)

        val stored = json(files(root).getValue("profile/$FILE"))
        assertEquals(
            CrosshairCircles.load(circles, 31).encode(),
            CrosshairCircles.load(stored["normal_circles"].asString, 31, stretch = true).encode(),
        )
    }

    @Test
    fun `a 16x16 image loads without resampling on the grid that holds it`() {
        for (art in listOf(15, 16)) for (stretch in listOf(true, false)) {
            val saved = filled(16, art)
            val loaded = CrosshairPixels.load(saved.toBase64(), GridSize.fitting(art).cells, stretch)
            assertArrayEquals(saved.art(), loaded.art(), "$art, stretch $stretch")
        }
    }

    @Test
    fun `share codes of both formats move 16x16 images to the grid that holds them`() {
        val profile = ModConfig.normal
        for (image in listOf(filled(16, 15), filled(16, 16))) for (legacy in listOf(true, false)) {
            val code = if (legacy) {
                "PolyCrosshair-" + gzip("""{"grid":1,"image":"${image.toBase64()}"}""")
            } else {
                profile.gridSize.set(GridSize.ONE.ordinal)
                profile.image.set(image.toBase64())
                profile.export()
            }
            profile.image.set(CrosshairPixels.DEFAULT)
            assertTrue(profile.import(code))
            assertEquals(GridSize.fitting(if (image.art().size == 225) 15 else 16), profile.grid)
            assertArrayEquals(image.art(), profile.pixels().art())
        }
    }

    @Test
    fun `undo returns to the grid the drawing was on`() {
        val small = filled(15, 3)
        val large = filled(31, 20)
        val state = EditorState(small.copy(), CrosshairCircles(15))
        state.snapshot()
        state.pixels = large.copy()
        state.circles = CrosshairCircles(31)

        assertTrue(state.undo())
        assertArrayEquals(small.argb, state.pixels.argb)
        assertTrue(state.redo())
        assertArrayEquals(large.argb, state.pixels.argb)
    }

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

        val art = filled(15, 15)
        for (dx in 0..1) for (dy in 0..1) {
            val moved = CrosshairPixels(16)
            for (y in 0 until 15) for (x in 0 until 15) moved[x + dx, y + dy] = art[x, y]
            assertArrayEquals(art.argb, moved.fitted().argb, "$dx, $dy")
        }
    }

    @Test
    fun `a 16x16 image on a larger grid is not stretched`() {
        val loaded = CrosshairPixels.load(filled(16, 15).toBase64(), GridSize.TWO.cells, stretch = true)
        assertArrayEquals(filled(16, 15).art(), loaded.art())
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

        assertEquals(listOf(first, current, second).map { it.toBase64() }, LegacyCrosshairs.find(game))
    }

    @Test
    fun `designs are found between the shared and dedicated folders of the launcher`(@TempDir root: Path) {
        val folders = listOf(".minecraft", "clusters/1.8.9 Forge", "shared/pvp")
        val designs = folders.mapIndexed { index, folder ->
            filled(15, index + 2).also { write(root.resolve(folder), "Default Profile", listOf(it), CrosshairPixels(15)) }.toBase64()
        }

        for (folder in folders) assertEquals(designs.toSet(), LegacyCrosshairs.find(root.resolve(folder)).toSet(), folder)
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

    private fun migrate(game: Path, profile: Path) {
        gameDir = game
        MigrationRunner.profileOpened(profile)
    }

    private fun files(root: Path): Map<String, String> = Files.walk(root).use { all ->
        all.filter(Files::isRegularFile).toList().associate { root.relativize(it).joinToString("/") to String(Files.readAllBytes(it)) }
    }

    private fun json(text: String) = Gson().fromJson(text, JsonObject::class.java)

    private fun gzip(text: String): String {
        val out = ByteArrayOutputStream()
        GZIPOutputStream(out).use { it.write(text.toByteArray()) }
        return Base64.getEncoder().encodeToString(out.toByteArray())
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

    companion object {
        private const val FILE = "polycrosshair.json"
        private const val VERSIONS = "oneconfig-migrations.json"
        private lateinit var gameDir: Path

        @JvmStatic
        @BeforeAll
        fun register() = LegacyCrosshairs.register { gameDir }
    }
}
