package org.polyfrost.crosshair.config

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import net.fabricmc.loader.api.FabricLoader
import org.polyfrost.oneconfig.api.config.v1.migrate.ConfigMigrations
import java.nio.file.Files
import java.nio.file.Path

internal object LegacyCrosshairs {

    private val PROFILES = listOf("normal", "friendly", "enemy", "elytra")
    private val LAUNCHER_FOLDERS = listOf("clusters", "shared")
    private const val SHARED_GAME = ".minecraft"
    private val DEFAULT by lazy { CrosshairPixels.fromBase64(CrosshairPixels.DEFAULT)?.argb }

    fun register(gameDir: () -> Path = { FabricLoader.getInstance().gameDir }) = ConfigMigrations.register("polycrosshair", 1) {
        val stored = if (exists(ModConfig.FILE)) checkNotNull(readJson(ModConfig.FILE)) { "${ModConfig.FILE} is not readable" } else emptyMap()
        val designs = find(gameDir())
        val changes = PROFILES.flatMap { fitImage(stored, it) }.toMap().toMutableMap()
        if (designs.isNotEmpty()) changes["favorites"] = merge(stored["favorites"] as? String, designs)
        if (changes.isNotEmpty()) writeJson(ModConfig.FILE, stored + changes)
    }

    private fun fitImage(stored: Map<String, Any?>, profile: String): List<Pair<String, Any>> {
        val saved = (stored["${profile}_image"] as? String)?.let(CrosshairPixels::fromBase64) ?: return emptyList()
        val current = GridSize.of((stored["${profile}_grid_size"] as? Number)?.toInt() ?: GridSize.ONE.ordinal)
        val fitted = saved.fitted(current)
        if (fitted === saved) return emptyList()
        val grid = GridSize.fitting(fitted.size)
        val changes = listOf("${profile}_image" to fitted.toBase64(), "${profile}_grid_size" to grid.ordinal)
        val circles = stored["${profile}_circles"] as? String
        if (circles.isNullOrEmpty() || grid == current) return changes
        val shown = CrosshairCircles.load(circles, current.cells, stored["${profile}_resize_stretch"] as? Boolean ?: true)
        return changes + ("${profile}_circles" to shown.resized(grid.cells, stretch = false).encode())
    }

    fun merge(favorites: String?, designs: List<String>): String =
        (favorites.orEmpty().split(FAVORITE_SEPARATOR).filter { it.isNotEmpty() } + designs).distinct().joinToString(FAVORITE_SEPARATOR)

    fun find(gameDir: Path): List<String> = instances(gameDir.toAbsolutePath().normalize())
        .flatMap { folders(it.resolve("OneConfig/profiles")) }
        .flatMap { read(it.resolve("polycrosshair/config.json")) }
        .distinct()

    private fun instances(gameDir: Path): List<Path> {
        val parent = gameDir.parent ?: return listOf(gameDir)
        val launcher = when {
            parent.fileName?.toString() in LAUNCHER_FOLDERS -> parent.parent
            gameDir.fileName.toString() == SHARED_GAME -> parent
            else -> null
        }
        if (launcher == null || !Files.isDirectory(launcher.resolve("clusters"))) return listOf(gameDir)
        return (listOf(gameDir, launcher.resolve(SHARED_GAME)) + LAUNCHER_FOLDERS.flatMap { folders(launcher.resolve(it)) }).distinct()
    }

    private fun folders(dir: Path): List<Path> = runCatching {
        Files.newDirectoryStream(dir) { Files.isDirectory(it) }.use { it.sorted() }
    }.getOrDefault(emptyList())

    private fun read(file: Path): List<String> {
        if (!Files.isRegularFile(file)) return emptyList()
        val json = runCatching {
            Files.newBufferedReader(file).use { Gson().fromJson(it, JsonObject::class.java) }
        }.getOrNull() ?: return emptyList()
        val saved = runCatching { json.getAsJsonArray("newCrosshairs")?.toList() }.getOrNull().orEmpty()
        return (saved + listOfNotNull(json.get("newCurrentCrosshair"))).mapNotNull(::convert)
    }

    private fun convert(entry: JsonElement): String? {
        val image = runCatching { entry.asJsonObject.get("img").asString }.getOrNull() ?: return null
        val pixels = CrosshairPixels.fromBase64(image) ?: return null
        if (pixels.isEmpty() || pixels.size > GridSize.MAX) return null
        return pixels.takeUnless { it.fitted().argb.contentEquals(DEFAULT) }?.toBase64()
    }
}
