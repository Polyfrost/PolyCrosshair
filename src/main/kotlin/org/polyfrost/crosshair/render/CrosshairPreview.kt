package org.polyfrost.crosshair.render

//? if >=1.21 {
import net.minecraft.client.gui.GuiGraphicsExtractor
//?} else {
/*import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiElement
import net.minecraft.client.render.Window as GuiGraphicsExtractor
*///?}
//? if >=1.21.11 {
import net.minecraft.resources.Identifier as ResourceLocation
//?} else if >=1.21 {
/*import net.minecraft.resources.ResourceLocation
*///?} else {
/*import net.minecraft.resource.Identifier as ResourceLocation
*///?}
import org.polyfrost.crosshair.Compat
import org.polyfrost.crosshair.config.ModConfig
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.platform.ConfigPreview
import org.polyfrost.oneconfig.internal.ui.shell.ShellController
import kotlin.math.max

@OptIn(ExperimentalOneConfigUiApi::class)
object CrosshairPreview : ConfigPreview {

    private class Block(name: String, legacyName: String = name, val tint: Int = -1) {
        //? if >=1.21 {
        val texture: ResourceLocation = ResourceLocation.withDefaultNamespace("textures/block/$name.png")
        //?} else
        //val texture = ResourceLocation("textures/blocks/$legacyName.png")
    }

    private val BLOCKS = listOf(
        Block("obsidian"),
        Block("netherrack"),
        Block("stone"),
        Block("grass_block_top", "grass_top", tint = 0xFF91BD59.toInt()),
        Block("snow"),
    )

    private val gradient = GradientFade()

    //? if >=1.21 {
    override fun render(graphics: GuiGraphicsExtractor, width: Int, height: Int, mouseX: Int, mouseY: Int, tickDelta: Float) =
        draw(graphics, width, height, mouseX, mouseY)
    //?} else {
    /*override fun render(width: Int, height: Int, mouseX: Int, mouseY: Int, tickDelta: Float) {
        draw(GuiGraphicsExtractor(Minecraft.getInstance()), width, height, mouseX, mouseY)
    }
    *///?}

    private fun draw(graphics: GuiGraphicsExtractor, width: Int, height: Int, mouseX: Int, mouseY: Int) {
        val tab = openTab()
        val profile = when (tab) {
            "General", null -> if (Compat.overriding()) ModConfig.profile(TargetClassifier.current()) else null
            "Normal" -> ModConfig.normal
            "Friendly" -> ModConfig.friendly
            "Enemy" -> ModConfig.enemy
            //? if >=1.21
            "Elytra" -> ModConfig.elytra
            else -> null
        }
        val blend = when {
            profile != null -> profile.blend
            //? if >=1.21
            tab == "Attack Indicator" -> ModConfig.attackIndicator.blend
            tab == "Debug Crosshair" -> null
            else -> CrosshairRenderer.vanillaBlend()
        }

        val blocksTop = height - width / BLOCKS.size
        val alpha = gradient.alpha(blend != null, System.nanoTime())
        if (alpha > 0) for (x in 0 until width) {
            val position = x / max(width - 1, 1).toFloat()
            val gray = (position * position * 255).toInt()
            //~ if <1.21 'graphics.fill' -> 'GuiElement.fill'
            graphics.fill(x, 0, x + 1, blocksTop, alpha shl 24 or gray * 0x010101)
        }
        for ((i, block) in BLOCKS.withIndex()) {
            val left = i * width / BLOCKS.size
            val right = (i + 1) * width / BLOCKS.size
            CrosshairRenderer.blit(graphics, block.texture, left, blocksTop, right - left, height - blocksTop, 0f, 0f, 16, 16, 16, 16, block.tint, blend = null)
        }

        val hovered = mouseX in 0 until width && mouseY in 0 until height
        val x = if (hovered) mouseX.toFloat() else width / 2f
        val y = if (hovered) mouseY.toFloat() else height / 2f
        when {
            profile != null -> CrosshairRenderer.drawProfile(graphics, profile, x to y)
            //? if >=1.21
            tab == "Attack Indicator" -> AttackIndicatorRenderer.drawPreview(graphics, x, y)
            tab == "Debug Crosshair" -> DebugCrosshairRenderer.drawPreview(graphics, x, y)
            else -> CrosshairRenderer.drawVanillaAt(graphics, x to y)
        }
        //? if <1.21.6
        /*Blending.apply(null)*/
    }

    private fun openTab(): String? = try {
        ShellController.shared.navigation.selectedCategory(ModConfig.id)
    } catch (_: LinkageError) {
        null
    }
}
