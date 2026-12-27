package org.polyfrost.crosshair.render

//? if >=1.21 {
import net.minecraft.client.AttackIndicatorStatus
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.player.LocalPlayer
import net.minecraft.core.component.DataComponents
import net.minecraft.tags.ItemTags
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.BowItem
import net.minecraft.world.item.BundleItem
import net.minecraft.world.item.CrossbowItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.ShulkerBoxBlock
import org.polyfrost.crosshair.Compat
import org.polyfrost.crosshair.config.BlendMode
import org.polyfrost.crosshair.config.ModConfig
//? if >=1.21.11 {
import net.minecraft.resources.Identifier as ResourceLocation
//?} else {
/*import net.minecraft.resources.ResourceLocation
*///?}
//? if <1.21.6 {
/*import com.mojang.blaze3d.systems.RenderSystem
*///?}
import kotlin.math.roundToInt

object AttackIndicatorRenderer {

    private val FULL = ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_full")
    private val BACKGROUND = ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_background")
    private val PROGRESS = ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_progress")

    private const val SHULKER_SLOTS = 27

    private val mc: Minecraft get() = Minecraft.getInstance()

    fun replacesVanilla(): Boolean = customized() || DebugCrosshairRenderer.hidesCrosshair()

    private fun customized(): Boolean = !Compat.forcedOff && ModConfig.attackIndicator.enabled.get() == true

    fun render(graphics: GuiGraphicsExtractor) {
        if (!customized() || DebugCrosshairRenderer.hidesCrosshair()) return
        val player = mc.player ?: return
        val status = mc.options.attackIndicator().get()
        if (status == AttackIndicatorStatus.OFF) return
        val showAttack = status == AttackIndicatorStatus.CROSSHAIR &&
            ModConfig.attackIndicator.attackEnabled.get() == true && attackApplies(player.mainHandItem)

        val factor = scaleFactor()
        val size = (16 * factor).roundToInt().coerceAtLeast(1)
        val x = graphics.guiWidth() / 2 - size / 2 + (ModConfig.attackIndicator.offsetX.get() ?: 0f).roundToInt()
        val baseY = vanillaY(graphics) + (ModConfig.attackIndicator.offsetY.get() ?: 0f).roundToInt()
        val y = CrosshairRenderer.attackIndicatorY(baseY, x, size)

        val progress = customProgress(player)
        if (progress == null && !showAttack) return

        val strength = player.getAttackStrengthScale(0f)
        val alwaysReady = ModConfig.attackIndicator.attackAlwaysReady.get() == true && strength >= 1f
        val full = progress == null && (alwaysReady || fullyCharged(player, strength))
        if (progress == null && !full && strength >= 1f) return
        draw(graphics, x.toFloat(), y.toFloat(), factor, progress ?: strength, full)
    }

    internal fun drawPreview(graphics: GuiGraphicsExtractor, centerX: Float, centerY: Float) {
        val factor = scaleFactor()
        val progress = System.currentTimeMillis() % 1500 / 1000f
        val x = centerX - 8 * factor + (ModConfig.attackIndicator.offsetX.get() ?: 0f).roundToInt()
        val y = centerY - 8 * factor + (ModConfig.attackIndicator.offsetY.get() ?: 0f).roundToInt()
        draw(graphics, x, y, factor, progress, full = progress >= 1f)
    }

    private fun draw(graphics: GuiGraphicsExtractor, x: Float, y: Float, factor: Float, progress: Float, full: Boolean) {
        val ready = full || progress >= 1f

        val blend = ModConfig.attackIndicator.blend
        val blending = blend != null
        val color = with(ModConfig.attackIndicator) {
            val charge = chargeColorsEnabled.get() == true && (!blending || chargeColorsWithBlending.get() == true)
            when {
                charge -> if (ready) readyColor else chargingColor
                blending -> blendingColor
                else -> color
            }
        }
        val argb = color.get()?.argb ?: -0x1
        //? if <1.21.4 {
        /*RenderSystem.enableBlend()
        Blending.apply(blend)
        RenderSystem.setShaderColor(
            (argb ushr 16 and 0xFF) / 255f,
            (argb ushr 8 and 0xFF) / 255f,
            (argb and 0xFF) / 255f,
            (argb ushr 24 and 0xFF) / 255f,
        )
        *///?}
        // Crosshair Addons replaces vanilla's y of these sprites with its own, so only the difference may move them
        val spriteY = vanillaY(graphics)
        val pose = graphics.pose()
        pose.pushMatrix()
        //? if >=1.21.6 {
        pose.translate(x, y - spriteY * factor)
        pose.scale(factor, factor)
        //?} else {
        /*pose.translate(x, y - spriteY * factor, 0f)
        pose.scale(factor, factor, 1f)
        *///?}
        if (full) {
            sprite(graphics, FULL, 0, spriteY, 16, 16, blend, argb)
        } else {
            bar(graphics, 0, spriteY, progress, blend, argb)
        }
        pose.popMatrix()
        //? if <1.21.4 {
        /*RenderSystem.setShaderColor(1f, 1f, 1f, 1f)
        Blending.apply(null)
        RenderSystem.disableBlend()
        *///?}
    }

    private fun vanillaY(graphics: GuiGraphicsExtractor): Int = graphics.guiHeight() / 2 - 7 + 16

    private fun scaleFactor(): Float = with(ModConfig.attackIndicator) {
        if (customScaleEnabled.get() != true) return 1f
        val scale = customScale.get() ?: return 1f
        val current = CrosshairRenderer.guiScale()
        if (current <= 0.0) return 1f
        (scale / current).toFloat()
    }

    private fun customProgress(player: LocalPlayer): Float? = with(ModConfig.attackIndicator) {
        if (sleep.get() == true && player.isSleeping) {
            return (player.sleepTimer / Player.SLEEP_DURATION.toFloat()).coerceIn(0f, 1f)
        }
        if (blockBreaking.get() == true && mc.gameMode?.isDestroying == true) {
            val stage = mc.gameMode?.destroyStage ?: -1
            if (stage >= 0) return (stage + 1) / 10f
        }
        if (player.isUsingItem) {
            val stack = player.useItem
            val item = stack.item
            if (bowCharge.get() == true) {
                if (item is BowItem) return (player.ticksUsingItem / 20f).coerceAtMost(1f)
                if (item is CrossbowItem) {
                    return (player.ticksUsingItem / CrossbowItem.getChargeDuration(stack, player).toFloat()).coerceAtMost(1f)
                }
            }
            if (consumables.get() == true && stack.useAnimation.name.let { it == "EAT" || it == "DRINK" }) {
                val duration = stack.getUseDuration(player)
                if (duration > 0) return (player.ticksUsingItem / duration.toFloat()).coerceAtMost(1f)
            }
        }
        for (hand in InteractionHand.entries) {
            val stack = player.getItemInHand(hand)
            if (stack.isEmpty) continue
            val enabled = if (stack.`is`(Items.SHIELD)) shieldCooldown else itemCooldown
            if (enabled.get() != true) continue
            val remaining = cooldown(player, stack)
            if (remaining > 0f) return 1f - remaining
        }
        if (storage.get() == true) {
            storageFullness(player.mainHandItem)?.let { return it }
        }
        return null
    }

    private fun cooldown(player: LocalPlayer, stack: ItemStack): Float =
        //? if >=1.21.4 {
        player.cooldowns.getCooldownPercent(stack, 0f)
        //?} else {
        /*player.cooldowns.getCooldownPercent(stack.item, 0f)
        *///?}

    private fun storageFullness(stack: ItemStack): Float? {
        if (stack.item is BundleItem) return BundleItem.getFullnessDisplay(stack)
        if ((stack.item as? BlockItem)?.block !is ShulkerBoxBlock) return null
        val used = stack.get(DataComponents.CONTAINER)?.nonEmptyItems()?.count() ?: 0
        return used / SHULKER_SLOTS.toFloat()
    }

    private fun attackApplies(stack: ItemStack): Boolean = with(ModConfig.attackIndicator) {
        val toggle = when {
            stack.`is`(ItemTags.SWORDS) -> attackSwords

            stack.`is`(ItemTags.AXES) -> attackAxes

            stack.`is`(ItemTags.PICKAXES) || stack.`is`(ItemTags.SHOVELS) || stack.`is`(ItemTags.HOES) -> attackTools

            //? if >=1.21.11 {
            stack.`is`(ItemTags.SPEARS) -> attackHeavy

            //?}
            stack.`is`(Items.TRIDENT) || stack.`is`(Items.MACE) -> attackHeavy

            else -> attackOther
        }
        toggle.get() == true
    }

    private fun fullyCharged(player: LocalPlayer, strength: Float): Boolean {
        val target = mc.crosshairPickEntity as? LivingEntity ?: return false
        return strength >= 1f && player.currentItemAttackStrengthDelay > 5f && target.isAlive
    }

    private fun bar(graphics: GuiGraphicsExtractor, x: Int, y: Int, progress: Float, blend: BlendMode?, argb: Int) {
        sprite(graphics, BACKGROUND, x, y, 16, 4, blend, argb)
        val width = (progress.coerceIn(0f, 1f) * 17f).toInt()
        if (width > 0) spriteRegion(graphics, PROGRESS, 16, 4, 0, 0, x, y, width, 4, blend, argb)
    }

    private fun sprite(graphics: GuiGraphicsExtractor, id: ResourceLocation, x: Int, y: Int, width: Int, height: Int, blend: BlendMode?, argb: Int) {
        //? if >=1.21.6 {
        graphics.blitSprite(Blending.pipeline(blend), id, x, y, width, height, argb)
        //?} else {
        /*graphics.blitSprite(id, x, y, width, height)
        *///?}
    }

    // flat arguments mirror blitSprite and avoid allocating a holder every frame
    @Suppress("LongParameterList")
    private fun spriteRegion(
        graphics: GuiGraphicsExtractor,
        id: ResourceLocation,
        spriteWidth: Int,
        spriteHeight: Int,
        u: Int,
        v: Int,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        blend: BlendMode?,
        argb: Int,
    ) {
        //? if >=1.21.6 {
        graphics.blitSprite(Blending.pipeline(blend), id, spriteWidth, spriteHeight, u, v, x, y, width, height, argb)
        //?} else {
        /*graphics.blitSprite(id, spriteWidth, spriteHeight, u, v, x, y, width, height)
        *///?}
    }
}
//?}
