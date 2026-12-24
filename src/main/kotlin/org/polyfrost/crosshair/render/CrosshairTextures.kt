package org.polyfrost.crosshair.render

import net.minecraft.client.Minecraft
//? if >=26.4 {
/*import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.client.renderer.texture.ExternalTextureProvider
import net.minecraft.client.renderer.texture.TextureResources
*///?} else if >=1.21 {
import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.client.renderer.texture.DynamicTexture
//?} else {
/*import net.minecraft.client.render.texture.DynamicTexture
*///?}
//? if >=1.21.11 {
import net.minecraft.resources.Identifier as ResourceLocation
//?} else if >=1.21 {
/*import net.minecraft.resources.ResourceLocation
*///?} else {
/*import net.minecraft.resource.Identifier as ResourceLocation
*///?}
//? if >=1.21 && <1.21.2 {
/*import net.minecraft.util.FastColor
*///?}
import org.polyfrost.crosshair.PolyCrosshair
import org.polyfrost.crosshair.config.CrosshairCircles
import org.polyfrost.crosshair.config.CrosshairPixels
import org.polyfrost.crosshair.config.CrosshairProfile
import kotlin.math.roundToInt

class CrosshairTexture(
    val art: Layer,
    val tintMask: Layer,
    val outline: Layer?,
) {
    //~ if >=26.4 'DynamicTexture' -> 'TextureResources'
    class Layer(val location: ResourceLocation, val texture: DynamicTexture, val width: Int, val height: Int) {
        fun close() {
            //? if >=1.21 {
            texture.close()
            //?} else {
            /*texture.clearGlId()
            *///?}
        }
    }

    fun close() {
        runCatching { art.close() }
        runCatching { tintMask.close() }
        outline?.let { runCatching { it.close() } }
    }
}

object CrosshairTextures {

    private class Entry(val key: Key, val texture: CrosshairTexture?)

    private data class Key(
        val image: String,
        val circles: String,
        val cells: Int,
        val scale: Int,
        val stretch: Boolean,
        val outlineEnabled: Boolean,
        val thickness: Float,
    )

    private val cache = HashMap<String, Entry>()

    fun get(profile: CrosshairProfile, scale: Int): CrosshairTexture? {
        val key = Key(
            profile.image.get().orEmpty(),
            profile.circles.get().orEmpty(),
            profile.grid.cells,
            scale,
            profile.resizeStretch.get() == true,
            profile.outlineEnabled.get() == true,
            profile.outlineThickness.get() ?: 0f,
        )
        cache[profile.key]?.let { if (it.key == key) return it.texture }

        val pixels = profile.pixels()
        val circles = profile.circles()
        val built = if (pixels.isEmpty() && circles.isEmpty()) {
            null
        } else {
            runCatching { build(profile.key, pixels, circles, key) }.getOrElse {
                PolyCrosshair.LOGGER.error("failed to build crosshair textures for '{}'", profile.key, it)
                null
            }
        }

        cache.put(profile.key, Entry(key, built))?.texture?.close()
        return built
    }

    private fun build(id: String, pixels: CrosshairPixels, circles: CrosshairCircles, key: Key): CrosshairTexture {
        val scale = key.scale
        val art = pixels.scaled(scale).also { circles.paint(it, scale) }
        val outline = if (key.outlineEnabled) outline(pixels, circles, key.thickness, scale) else null
        return CrosshairTexture(
            upload("${id}_art", art),
            upload("${id}_mask", art.tintMask()),
            outline?.let { upload("${id}_outline", it) },
        )
    }

    private fun outline(
        pixels: CrosshairPixels,
        circles: CrosshairCircles,
        thickness: Float,
        scale: Int,
    ): CrosshairPixels? {
        val square = pixels.outline(thickness, scale)
        if (circles.isEmpty()) return square
        val silhouette = pixels.silhouette().scaled(scale).also { circles.paint(it, scale, override = -1) }
        val rings = circles.coverage(scale, thickness)
        val out = CrosshairPixels(silhouette.size)
        var drew = false
        for (i in out.argb.indices) {
            val grown = if (square != null && square.argb[i] != 0) 1f else rings[i]
            val alpha = grown * (1f - (silhouette.argb[i] ushr 24) / 255f)
            if (alpha <= 0f) continue
            out.argb[i] = ((alpha * 255f).roundToInt() shl 24) or 0xFFFFFF
            drew = true
        }
        return if (drew) out else null
    }

    private fun upload(id: String, pixels: CrosshairPixels): CrosshairTexture.Layer {
        //? if >=1.21 {
        val native = pixels.toNativeImage()
        //? if >=26.4 {
        /*val texture = native.use { TextureResources.from2dImage({ id }, it) }
        *///?} else if >=1.21.5 {
        val texture = DynamicTexture({ id }, native)
        //?} else {
        /*val texture = DynamicTexture(native)
        *///?}
        val location = ResourceLocation.fromNamespaceAndPath("polycrosshair", id)
        //?} else {
        /*val texture = DynamicTexture(pixels.toImage())
        val location = ResourceLocation("polycrosshair", id)
        *///?}
        //? if >=26.4 {
        /*// ExternalTextureProvider never closes the texture, so CrosshairTexture.close() does
        Minecraft.getInstance().textureManager.registerProvider(location, ExternalTextureProvider(texture))
        *///?} else
        Minecraft.getInstance().textureManager.register(location, texture)
        return CrosshairTexture.Layer(location, texture, pixels.size, pixels.size)
    }

    //? if >=1.21 {
    private fun CrosshairPixels.toNativeImage(): NativeImage {
        val image = NativeImage(size, size, false)
        for (y in 0 until size) {
            for (x in 0 until size) {
                val color = argb[y * size + x]
                //? if >=1.21.2 {
                image.setPixel(x, y, color)
                //?} else {
                /*image.setPixelRGBA(x, y, FastColor.ABGR32.fromArgb32(color))
                *///?}
            }
        }
        return image
    }
    //?}
}
