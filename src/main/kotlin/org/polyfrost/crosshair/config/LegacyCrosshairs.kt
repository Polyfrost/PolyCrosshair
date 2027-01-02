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
        val fitted = saved.fitted()
        if (fitted === saved) return emptyList()
        return buildList {
            add("${profile}_image" to fitted.toBase64())
            add("${profile}_grid_size" to GridSize.fitting(fitted.size).ordinal)
            if (saved.centeredOnEvenCanvas()) add("${profile}_center" to true)
        }
    }

    fun merge(favorites: String?, designs: List<SavedCrosshair>): String {
        val saved = favorites.orEmpty().split(FAVORITE_SEPARATOR).filter { it.isNotEmpty() }.distinct()
        return designs.fold(saved) { entries, design -> design.addTo(entries) }.joinToString(FAVORITE_SEPARATOR)
    }

    fun find(gameDir: Path): List<SavedCrosshair> = instances(gameDir.toAbsolutePath().normalize())
        .flatMap { folders(it.resolve("OneConfig/profiles")) }
        .flatMap { read(it.resolve("polycrosshair/config.json")) }
        .distinct()

    private fun instances(gameDir: Path): List<Path> {
        val parent = gameDir.parent?.takeIf { it.fileName?.toString() == "clusters" } ?: return listOf(gameDir)
        return (listOf(gameDir) + folders(parent)).distinct()
    }

    private fun folders(dir: Path): List<Path> = runCatching {
        Files.newDirectoryStream(dir) { Files.isDirectory(it) }.use { it.sorted() }
    }.getOrDefault(emptyList())

    private fun read(file: Path): List<SavedCrosshair> {
        if (!Files.isRegularFile(file)) return emptyList()
        val json = runCatching {
            Files.newBufferedReader(file).use { Gson().fromJson(it, JsonObject::class.java) }
        }.getOrNull() ?: return emptyList()
        val saved = runCatching { json.getAsJsonArray("newCrosshairs")?.toList() }.getOrNull().orEmpty()
        return (saved + listOfNotNull(json.get("newCurrentCrosshair"))).mapNotNull(::convert)
    }

    private fun convert(entry: JsonElement): SavedCrosshair? {
        val image = runCatching { entry.asJsonObject.get("img").asString }.getOrNull() ?: return null
        val pixels = CrosshairPixels.fromBase64(image) ?: return null
        if (pixels.isEmpty() || pixels.size > GridSize.MAX) return null
        val fitted = pixels.fitted()
        if (fitted.argb.contentEquals(DEFAULT)) return null
        val percent = runCatching { entry.asJsonObject.get("scale").asFloat }.getOrNull()?.takeIf { it > 0f } ?: 100f
        val scale = percent / 100f * drawnCells(pixels.size) / pixels.size
        val scaled = scale != 1f
        return SavedCrosshair(fitted.toBase64(), settings = SavedSettings(scaled, scale, smooth = scaled, pixels.centeredOnEvenCanvas(), guiRelative = true))
    }

    // 1.0 drew every canvas at the size of a 15x15 or 16x16 one, so larger canvases had smaller cells
    private fun drawnCells(canvas: Int) = if (canvas % 2 == 0) 16 else 15
}
