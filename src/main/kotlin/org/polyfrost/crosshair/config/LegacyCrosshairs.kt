package org.polyfrost.crosshair.config

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import net.fabricmc.loader.api.FabricLoader
import org.polyfrost.oneconfig.api.config.v1.migrate.ConfigMigrations
import java.nio.file.Files
import java.nio.file.Path

internal object LegacyCrosshairs {

    fun register() = ConfigMigrations.register("polycrosshair", 1) {
        val designs = find(FabricLoader.getInstance().gameDir)
        if (designs.isEmpty()) return@register
        val saved = editJson(ModConfig.FILE, create = true) {
            this["favorites"] = merge(this["favorites"] as? String, designs)
        }
        check(saved) { "${ModConfig.FILE} is not readable" }
    }

    fun merge(favorites: String?, designs: List<String>): String =
        (favorites.orEmpty().split(FAVORITE_SEPARATOR).filter { it.isNotEmpty() } + designs).distinct().joinToString(FAVORITE_SEPARATOR)

    fun find(gameDir: Path): List<String> = instances(gameDir.toAbsolutePath().normalize())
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
        return pixels.fitted().toBase64().takeIf { it != CrosshairPixels.DEFAULT }
    }
}
