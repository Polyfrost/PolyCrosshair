package org.polyfrost.crosshair.render

import net.minecraft.client.Minecraft
import net.minecraft.world.item.BowItem
//? if >=1.21 {
import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.CrossbowItem
import net.minecraft.world.item.Items
//?} else {
/*import com.mojang.blaze3d.platform.GlStateManager
import net.minecraft.client.gui.GuiElement
import net.minecraft.client.render.Window as GuiGraphicsExtractor
import org.lwjgl.opengl.GL11
*///?}
//? if >=1.21.11 {
import net.minecraft.resources.Identifier as ResourceLocation
//?} else {
/*import net.minecraft.resources.ResourceLocation
*///?}
//? if >=1.21.11 {
import net.minecraft.client.renderer.rendertype.RenderType
//?}
import org.polyfrost.crosshair.Compat
import org.polyfrost.crosshair.config.BlendMode
import org.polyfrost.crosshair.config.CrosshairProfile
import org.polyfrost.crosshair.config.ModConfig
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.hud.v1.HudManager
//? if >=1.21 && <1.21.6
/*import org.joml.Quaternionf*/
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.max
import kotlin.math.roundToInt

object CrosshairRenderer {

    private const val MAX_TEXELS_PER_CELL = 16

    private const val VANILLA_ART = 15

    private const val FULL_SWING_PITCH = 30f

    // stands in for a missing coordinate, since a nullable Float would be boxed every frame
    private const val WINDOW_CENTER = Float.NaN

    // keeps float error from moving an exact screen pixel down to the one before it
    private const val SNAP_TOLERANCE = 1e-3

    // fully transparent, so drawing it would change nothing anyway
    private const val NO_TINT = 0

    //? if >=1.21 {
    private val VANILLA_SPRITE = ResourceLocation.withDefaultNamespace("hud/crosshair")
    //?}

    private val mc: Minecraft get() = Minecraft.getInstance()

    internal class Bounds(val left: Int, val top: Int, val size: Int)

    private var indicator: Bounds? = null
    private var indicatorGap = 0
    private var indicatorGuiWidth = 0

    fun render(graphics: GuiGraphicsExtractor, vanillaVisible: Boolean): Boolean {
        indicator = null
        if (Compat.forcedOff) return false
        if (DebugCrosshairRenderer.hidesCrosshair()) return true
        val profile = if (ModConfig.enabled) {
            //? if >=1.21 {
            val elytra = ModConfig.elytra
            if (elytra.enabled.get() == true && !Compat.addonsElytra && mc.player?.getItemBySlot(EquipmentSlot.CHEST)?.`is`(Items.ELYTRA) == true) {
                indicator = draw(graphics, elytra, vanillaVisible)
                indicatorGap = elytra.attackIndicatorGap?.get()?.roundToInt() ?: 0
                indicatorGuiWidth = graphics.guiWidth()
            }
            //?}
            ModConfig.profile(TargetClassifier.current())
        } else null

        val replaced = when {
            profile != null -> {
                if (draw(graphics, profile, vanillaVisible) == null && indicator == null) return true
                true
            }

            ModConfig.vanilla.enabled.get() == true -> {
                if (!drawVanilla(graphics, vanillaVisible) && indicator == null) return true
                true
            }

            indicator == null -> return false

            else -> false
        }

        //? if <1.21 {
        /*Blending.apply(null)
        GlStateManager.color4f(1f, 1f, 1f, 1f)
        mc.textureManager.bind(GuiElement.ICONS_LOCATION)
        *///?} else if <1.21.4 {
        /*if (vanillaVisible) {
            Blending.apply(BlendMode.INVERT, fade = false)
        } else {
            Blending.apply(null)
            RenderSystem.disableBlend()
        }
        *///?}

        return replaced
    }

    @JvmOverloads
    fun attackIndicatorY(y: Int, x: Int = indicatorGuiWidth / 2 - 8, size: Int = 16): Int {
        val bounds = indicator ?: return y
        val overlaps = bounds.left < x + size && bounds.left + bounds.size > x && bounds.top < y + size && bounds.top + bounds.size > y
        return if (overlaps) max(y, bounds.top + bounds.size + indicatorGap) else y
    }

    private fun draw(graphics: GuiGraphicsExtractor, profile: CrosshairProfile, vanillaVisible: Boolean): Bounds? {
        if (!visible(profile.showInThirdPerson, profile.visibleInSpectator, vanillaVisible)) return null
        return drawProfile(graphics, profile, WINDOW_CENTER, WINDOW_CENTER)
    }

    internal fun drawProfile(graphics: GuiGraphicsExtractor, profile: CrosshairProfile, centerX: Float, centerY: Float): Bounds? {
        val cells = profile.grid.cells
        val factor = scaleFactor(profile)
        val texels = ceil(guiScale() * factor).toInt().coerceIn(1, MAX_TEXELS_PER_CELL)
        val texture = CrosshairTextures.get(profile, texels) ?: return null

        val offsetX = offsetX(profile)
        val offsetY = offsetY(profile)
        val centering = profile.center.get() == true
        val centeringX = if (centering) texture.centeringX else 0f
        val centeringY = if (centering) texture.centeringY else 0f
        //? if <1.21 {
        /*GlStateManager.enableAlphaTest()
        *///?}

        val smooth = profile.smoothScale.get() == true
        val scale = if (smooth) factor else 1f
        val drawn: Int
        val left: Float
        val top: Float
        if (smooth) {
            drawn = cells
            left = centeredX(cells * factor, centerX, centeringX * factor) + offsetX.roundToInt() * factor
            top = centeredY(cells * factor, centerY, centeringY * factor) + offsetY.roundToInt() * factor
        } else {
            drawn = (cells * factor).roundToInt().coerceAtLeast(1)
            val perCell = drawn.toFloat() / cells
            val shiftX = (offsetX * perCell).roundToInt()
            val shiftY = (offsetY * perCell).roundToInt()
            left = centeredX(drawn.toFloat(), centerX, centeringX * perCell) + shiftX
            top = centeredY(drawn.toFloat(), centerY, centeringY * perCell) + shiftY
        }
        val spread = spread(profile, factor / scale)

        val pivotX = drawn * (0.5f - centeringX / cells)
        val pivotY = drawn * (0.5f - centeringY / cells)
        transformed(graphics, left, top, scale, profile.rotation.get() ?: 0f, pivotX, pivotY) {
            texture.outline?.let { outline ->
                drawLayer(graphics, outline, drawn, cells, spread, profile.outlineColor.get()?.argb ?: -0x1000000, blend = null)
            }

            val blend = profile.blend
            val tint = if (blend != null) profile.blendingColor.get()?.argb ?: -0x1 else -0x1
            val healthTint = healthTint(profile)
            // An opaque tint replaces the art. Drawing both would add up the opacity of see-through pixels.
            if (healthTint ushr 24 != 0xFF) drawLayer(graphics, texture.art, drawn, cells, spread, tint, blend)
            if (healthTint != NO_TINT) drawLayer(graphics, texture.tintMask, drawn, cells, spread, healthTint, blend = null)
        }

        return Bounds(floor(left).toInt(), floor(top).toInt(), ceil(drawn * scale).toInt())
    }

    internal inline fun transformed(
        graphics: GuiGraphicsExtractor,
        left: Float,
        top: Float,
        factor: Float,
        degrees: Float,
        pivotX: Float,
        pivotY: Float,
        block: () -> Unit,
    ) {
        //? if >=1.21.6 {
        val pose = graphics.pose()
        pose.pushMatrix()
        pose.translate(left, top)
        pose.scale(factor, factor)
        pose.translate(pivotX, pivotY)
        pose.rotate(Math.toRadians(degrees.toDouble()).toFloat())
        pose.translate(-pivotX, -pivotY)
        block()
        pose.popMatrix()
        //?} else if >=1.21 {
        /*val pose = graphics.pose()
        pose.pushMatrix()
        pose.translate(left, top, 0f)
        pose.scale(factor, factor, 1f)
        pose.translate(pivotX, pivotY, 0f)
        pose.mulPose(Quaternionf().rotateZ(Math.toRadians(degrees.toDouble()).toFloat()))
        pose.translate(-pivotX, -pivotY, 0f)
        block()
        pose.popMatrix()
        *///?} else {
        /*GL11.glPushMatrix()
        GL11.glTranslatef(left, top, 0f)
        GL11.glScalef(factor, factor, 1f)
        GL11.glTranslatef(pivotX, pivotY, 0f)
        GL11.glRotatef(degrees, 0f, 0f, 1f)
        GL11.glTranslatef(-pivotX, -pivotY, 0f)
        block()
        GL11.glPopMatrix()
        *///?}
    }

    // one function per axis, since returning both would allocate every frame
    private fun offsetX(profile: CrosshairProfile): Float {
        //? if >=1.21 {
        if (profile.orbitEnabled?.get() == true) return (cos(orbitAngle()) * (profile.orbitRadius?.get() ?: 0f)).toFloat()
        //?}
        return profile.offsetX?.get() ?: 0f
    }

    private fun offsetY(profile: CrosshairProfile): Float {
        //? if >=1.21 {
        if (profile.orbitEnabled?.get() == true) return (sin(orbitAngle()) * (profile.orbitRadius?.get() ?: 0f)).toFloat()
        //?}
        return profile.offsetY?.get() ?: 0f
    }

    //? if >=1.21 {
    private fun orbitAngle(): Double =
        Math.toRadians((-(mc.player?.xRot ?: 0f) * 90f / FULL_SWING_PITCH).coerceIn(-90f, 90f).toDouble())
    //?}

    private fun drawVanilla(graphics: GuiGraphicsExtractor, vanillaVisible: Boolean): Boolean {
        val options = ModConfig.vanilla
        if (!visible(options.showInThirdPerson, options.visibleInSpectator, vanillaVisible)) return false
        drawVanillaAt(graphics, WINDOW_CENTER, WINDOW_CENTER)
        return true
    }

    internal fun vanillaBlend(): BlendMode? =
        if (ModConfig.vanilla.enabled.get() == true) ModConfig.vanilla.blend else BlendMode.INVERT

    internal fun drawVanillaAt(graphics: GuiGraphicsExtractor, centerX: Float, centerY: Float) {
        val options = ModConfig.vanilla
        val customized = options.enabled.get() == true
        val guiScale = guiScale()
        val texelSize = if (customized && options.customScaleEnabled.get() == true) options.customScale.get()?.toDouble() ?: guiScale else guiScale
        val factor = (texelSize / guiScale).toFloat()

        val left: Float
        val top: Float
        if (!centerX.isNaN() || options.fixCentering.get() == true) {
            left = centeredX(VANILLA_ART * factor, centerX)
            top = centeredY(VANILLA_ART * factor, centerY)
        } else {
            //? if >=1.21 {
            val vanillaLeft = (graphics.guiWidth() - VANILLA_ART) / 2
            val vanillaTop = (graphics.guiHeight() - VANILLA_ART) / 2
            //?} else {
            /*val vanillaLeft = graphics.width / 2 - 7
            val vanillaTop = graphics.height / 2 - 7
            *///?}
            val shift = VANILLA_ART / 2f * (1f - factor)
            left = vanillaLeft + shift
            top = vanillaTop + shift
        }

        val blend = vanillaBlend()
        val argb = if (customized) (if (blend != null) options.blendingColor else options.color).get()?.argb ?: -0x1 else -0x1

        //? if >=1.21 {
        val pose = graphics.pose()
        pose.pushMatrix()
        //? if >=1.21.6 {
        pose.translate(left, top)
        pose.scale(factor, factor)
        //?} else {
        /*pose.translate(left, top, 0f)
        pose.scale(factor, factor, 1f)
        *///?}
        //? if >=1.21.6 {
        graphics.blitSprite(Blending.pipeline(blend), VANILLA_SPRITE, 0, 0, VANILLA_ART, VANILLA_ART, argb)
        //?} else {
        /*RenderSystem.enableBlend()
        Blending.apply(blend)
        RenderSystem.setShaderColor(
            (argb ushr 16 and 0xFF) / 255f,
            (argb ushr 8 and 0xFF) / 255f,
            (argb and 0xFF) / 255f,
            (argb ushr 24 and 0xFF) / 255f,
        )
        graphics.blitSprite(VANILLA_SPRITE, 0, 0, VANILLA_ART, VANILLA_ART)
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f)
        *///?}
        pose.popMatrix()
        //?} else {
        /*GlStateManager.enableAlphaTest()
        GL11.glPushMatrix()
        GL11.glTranslatef(left, top, 0f)
        GL11.glScalef(factor, factor, 1f)
        blit(graphics, GuiElement.ICONS_LOCATION, 0, 0, 16, 16, 0f, 0f, 16, 16, 256, 256, argb, blend)
        GL11.glPopMatrix()
        *///?}
    }

    private fun centeredX(size: Float, center: Float, shift: Float = 0f): Float =
        if (!center.isNaN()) centeredOn(center, size, shift) else
            //? if >=1.21 {
            centered(mc.window.width, size, shift)
            //?} else {
            /*centered(mc.width, size, shift)
            *///?}

    private fun centeredY(size: Float, center: Float, shift: Float = 0f): Float =
        if (!center.isNaN()) centeredOn(center, size, shift) else
            //? if >=1.21 {
            centered(mc.window.height, size, shift)
            //?} else {
            /*centered(mc.height, size, shift)
            *///?}

    private fun centeredOn(center: Float, size: Float, shift: Float): Float {
        val guiScale = guiScale()
        return (floor((center - size / 2 + shift) * guiScale + SNAP_TOLERANCE) / guiScale).toFloat()
    }

    private fun centered(screenPixels: Int, size: Float, shift: Float): Float {
        val guiScale = guiScale()
        return (floor((screenPixels - size * guiScale) / 2 + shift * guiScale + SNAP_TOLERANCE) / guiScale).toFloat()
    }

    // options is still null while the game starts, even though modern Minecraft marks it non-null
    internal fun firstPerson(): Boolean =
        //? if >=1.21 {
        mc.options?.cameraType?.isFirstPerson ?: true
        //?} else {
        /*(mc.options?.perspective ?: 0) == 0
        *///?}

    private fun visible(showInThirdPerson: Property<Boolean>, visibleInSpectator: Property<Boolean>, vanillaVisible: Boolean): Boolean {
        //? if >=1.21 {
        // Vanilla only reaches the sprite in third person when another mod forces it (e.g. OverflowAnimations' third person crosshair).
        if (vanillaVisible) return true
        //?}
        val firstPerson = firstPerson()
        if (!firstPerson && showInThirdPerson.get() != true) return false
        if (vanillaVisible) return true
        if (HudManager.isDebugScreenVisible && !DebugCrosshairRenderer.customized()) return false
        if (mc.player?.isSpectator == true) return visibleInSpectator.get() == true
        return !firstPerson
    }

    internal fun guiScale(): Double {
        //? if >=1.21 {
        val window = mc.window
        //~ if <1.21.11 '.guiScale.toDouble(),' -> '.guiScale,'
        return effectiveScale(window.guiScale.toDouble(), window.width, window.height, window.guiScaledWidth, window.guiScaledHeight)
        //?} else {
        /*val window = GuiGraphicsExtractor(mc)
        if (window.scaledWidth <= 0.0) return window.scale.toDouble()
        return mc.width / window.scaledWidth
        *///?}
    }

    private fun effectiveScale(scale: Double, screenWidth: Int, screenHeight: Int, guiWidth: Int, guiHeight: Int): Double {
        if (scale <= 0.0 || guiWidth <= 0 || guiHeight <= 0) return scale
        if (ceil(screenWidth / scale).toInt() == guiWidth && ceil(screenHeight / scale).toInt() == guiHeight) return scale
        return max(screenWidth.toDouble() / guiWidth, screenHeight.toDouble() / guiHeight)
    }

    private fun scaleFactor(profile: CrosshairProfile): Float {
        if (profile.customScaleEnabled.get() != true) return 1f
        val scale = profile.customScale.get() ?: return 1f
        val current = guiScale()
        if (current <= 0.0) return 1f
        return (scale / current).toFloat()
    }

    private fun spread(profile: CrosshairProfile, factor: Float): Int {
        val player = mc.player ?: return 0
        var spread = 0f

        if (profile.bowEnabled?.get() == true) {
            //? if >=1.21 {
            val stack = if (player.isUsingItem) player.useItem else null
            val item = stack?.item
            val drawing = item is BowItem || item is CrossbowItem
            val ticks = player.ticksUsingItem
            //?} else {
            /*val drawing = player.useItem?.item is BowItem
            val ticks = player.remainingItemUseDuration
            *///?}
            if (drawing) {
                val charge = (ticks / 20f).coerceIn(0f, 1f)
                spread = max(spread, (1f - charge) * (profile.bowScale?.get() ?: 1f))
            }
        }

        //? if >=1.21 {
        if (profile.attackEnabled?.get() == true) {
            val recovered = player.getAttackStrengthScale(0f).coerceIn(0f, 1f)
            spread = max(spread, (1f - recovered) * (profile.attackScale?.get() ?: 1f))
        }
        //?}

        return (spread * factor).roundToInt()
    }

    private fun healthTint(profile: CrosshairProfile): Int {
        if (profile.healthEnabled.get() != true) return NO_TINT
        val player = mc.player ?: return NO_TINT
        val threshold = profile.healthThreshold.get() ?: return NO_TINT
        if (player.health > threshold) return NO_TINT
        return profile.healthColor.get()?.argb ?: NO_TINT
    }

    private fun drawLayer(
        graphics: GuiGraphicsExtractor,
        layer: CrosshairTexture.Layer,
        drawn: Int,
        cells: Int,
        spread: Int,
        argb: Int,
        blend: BlendMode?,
    ) {
        if (spread <= 0) {
            blit(graphics, layer.location, 0, 0, drawn, drawn, 0f, 0f, layer.width, layer.height, layer.width, layer.height, argb, blend)
            return
        }

        val span = (cells + 1) / 2
        val texels = layer.width / cells
        val pixels = drawn.toFloat() / cells
        val size = (span * pixels).roundToInt()

        for (qy in 0..1) {
            for (qx in 0..1) {
                val cx = qx * (cells - span)
                val cy = qy * (cells - span)
                val dx = (cx * pixels).roundToInt() + if (qx == 0) -spread else spread
                val dy = (cy * pixels).roundToInt() + if (qy == 0) -spread else spread
                blit(
                    graphics, layer.location, dx, dy, size, size,
                    (cx * texels).toFloat(), (cy * texels).toFloat(), span * texels, span * texels,
                    layer.width, layer.height, argb, blend,
                )
            }
        }
    }

    // flat arguments mirror GuiGraphics.blit and avoid allocating a holder every frame
    @Suppress("LongParameterList")
    internal fun blit(
        graphics: GuiGraphicsExtractor,
        location: ResourceLocation,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        u: Float,
        v: Float,
        uWidth: Int,
        vHeight: Int,
        textureWidth: Int,
        textureHeight: Int,
        argb: Int,
        blend: BlendMode?,
    ) {
        //? if <1.21 {
        /*mc.textureManager.bind(location)
        GlStateManager.enableBlend()
        Blending.apply(blend)
        GlStateManager.color4f(
            (argb ushr 16 and 0xFF) / 255f,
            (argb ushr 8 and 0xFF) / 255f,
            (argb and 0xFF) / 255f,
            (argb ushr 24 and 0xFF) / 255f,
        )
        GuiElement.drawTexture(x, y, u, v, uWidth, vHeight, width, height, textureWidth.toFloat(), textureHeight.toFloat())
        *///?} else if <1.21.4 {
        /*RenderSystem.enableBlend()
        Blending.apply(blend)
        RenderSystem.setShaderColor(
            (argb ushr 16 and 0xFF) / 255f,
            (argb ushr 8 and 0xFF) / 255f,
            (argb and 0xFF) / 255f,
            (argb ushr 24 and 0xFF) / 255f,
        )
        graphics.blit(location, x, y, width, height, u, v, uWidth, vHeight, textureWidth, textureHeight)
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f)
        *///?} else {
        graphics.blit(Blending.pipeline(blend), location, x, y, u, v, width, height, uWidth, vHeight, textureWidth, textureHeight, argb)
        //?}
    }
}
