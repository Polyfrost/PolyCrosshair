package org.polyfrost.crosshair.mixin;

//? if >=1.21 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//? if <26.4
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else {
/*import net.minecraft.client.gui.Gui;
*///?}
//? if >=26.4 {
/*import net.minecraft.client.gui.GuiPipeline;
*///?} else if >=1.21.6 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
//?}
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import org.polyfrost.crosshair.render.AttackIndicatorRenderer;
import org.polyfrost.crosshair.render.CrosshairRenderer;
import org.polyfrost.crosshair.render.DebugCrosshairRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(
        //? if >=26.2 {
        value = Hud.class,
        //?} else {
        /*value = Gui.class,
        *///?}
        priority = 1500
)
public abstract class CrosshairMixin {

    @Unique
    private static final String CROSSHAIR_METHOD =
            //? if >=26 {
            "extractCrosshair";
            //?} else {
            /*"renderCrosshair";
            *///?}

    //? if >=1.21.11 {
    @Unique
    private static final String PIPELINE =
            //? if >=26.4 {
            /*"Lnet/minecraft/client/gui/GuiPipeline;";
            *///?} else {
            "Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;";
            //?}
    //?}

    @Unique
    private static final String BLIT_SPRITE =
            //? if >=1.21.11 {
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(" + PIPELINE + "Lnet/minecraft/resources/Identifier;IIII)V";
            //?} else {
            /*"Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V";
            *///?}

    @Unique
    private static final String BLIT_SPRITE_REGION =
            //? if >=1.21.11 {
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(" + PIPELINE + "Lnet/minecraft/resources/Identifier;IIIIIIII)V";
            //?} else {
            /*"Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V";
            *///?}

    @Unique
    private static final int BLIT_Y =
            //? if >=1.21.4 {
            3;
            //?} else {
            /*2;
            *///?}

    @Unique
    private boolean polycrosshair$spriteReached;

    //? if >=1.21.11 {
    //~ if >=26.4 'Identifier;)Z' -> 'ResourceKey;)Z'
    @ModifyExpressionValue(method = CROSSHAIR_METHOD, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntryList;isCurrentlyEnabled(Lnet/minecraft/resources/Identifier;)Z"))
    private boolean polycrosshair$keepSpriteBranch(boolean debug) {
        return debug && !DebugCrosshairRenderer.INSTANCE.customized();
    }
    //?}

    @WrapWithCondition(
            method =
            //? if >=26 {
            "extractCrosshair"
            //?} else {
            /*"renderCrosshair"
            *///?}
            , at = @At(value = "INVOKE", ordinal = 0, target =
            //? if >=1.21.11 {
            "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(" + PIPELINE + "Lnet/minecraft/resources/Identifier;IIII)V"
            //?} else {
            /*"Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
            *///?}
            ))
    private boolean polycrosshair$replaceSprite(
            GuiGraphicsExtractor graphics,
            //? if >=1.21.6 {
            //~ if >=26.4 'RenderPipeline' -> 'GuiPipeline'
            RenderPipeline pipeline,
            //?}
            //? if >=1.21.11 {
            Identifier sprite,
            //?} else {
            /*ResourceLocation sprite,
            *///?}
            int x, int y, int width, int height) {
        polycrosshair$spriteReached = true;
        return !CrosshairRenderer.INSTANCE.render(graphics, true);
    }

    @WrapWithCondition(method = CROSSHAIR_METHOD, at = {
            @At(value = "INVOKE", target = BLIT_SPRITE, ordinal = 1),
            @At(value = "INVOKE", target = BLIT_SPRITE, ordinal = 2),
    })
    private boolean polycrosshair$hideVanillaAttackIndicator(
            GuiGraphicsExtractor graphics,
            //? if >=1.21.6 {
            //~ if >=26.4 'RenderPipeline' -> 'GuiPipeline'
            RenderPipeline pipeline,
            //?}
            //? if >=1.21.11 {
            Identifier sprite,
            //?} else {
            /*ResourceLocation sprite,
            *///?}
            int x, int y, int width, int height) {
        return !AttackIndicatorRenderer.INSTANCE.replacesVanilla();
    }

    @WrapWithCondition(method = CROSSHAIR_METHOD, at = @At(value = "INVOKE", target = BLIT_SPRITE_REGION))
    private boolean polycrosshair$hideVanillaAttackIndicatorProgress(
            GuiGraphicsExtractor graphics,
            //? if >=1.21.6 {
            //~ if >=26.4 'RenderPipeline' -> 'GuiPipeline'
            RenderPipeline pipeline,
            //?}
            //? if >=1.21.11 {
            Identifier sprite,
            //?} else {
            /*ResourceLocation sprite,
            *///?}
            int spriteWidth, int spriteHeight, int u, int v, int x, int y, int width, int height) {
        return !AttackIndicatorRenderer.INSTANCE.replacesVanilla();
    }

    @ModifyArg(method = CROSSHAIR_METHOD, at = @At(value = "INVOKE", target = BLIT_SPRITE, ordinal = 1), index = BLIT_Y)
    private int polycrosshair$moveAttackIndicator(int y) {
        return CrosshairRenderer.INSTANCE.attackIndicatorY(y);
    }

    @ModifyArg(method = CROSSHAIR_METHOD, at = @At(value = "INVOKE", target = BLIT_SPRITE, ordinal = 2), index = BLIT_Y)
    private int polycrosshair$moveAttackIndicatorBackground(int y) {
        return CrosshairRenderer.INSTANCE.attackIndicatorY(y);
    }

    @ModifyArg(method = CROSSHAIR_METHOD, at = @At(value = "INVOKE", target = BLIT_SPRITE_REGION), index = BLIT_Y + 4)
    private int polycrosshair$moveAttackIndicatorProgress(int y) {
        return CrosshairRenderer.INSTANCE.attackIndicatorY(y);
    }

    @WrapMethod(method = CROSSHAIR_METHOD)
    //~ if >=26.4 'graphics, DeltaTracker deltaTracker,' -> 'graphics,'
    private void polycrosshair$drawWhenVanillaHides(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> original) {
        //~ if >=26.4 'graphics, deltaTracker' -> 'graphics'
        original.call(graphics, deltaTracker);
        if (polycrosshair$spriteReached) AttackIndicatorRenderer.INSTANCE.render(graphics);
        else CrosshairRenderer.INSTANCE.render(graphics, false);
        polycrosshair$spriteReached = false;
        //~ if >=26.4 'deltaTracker.' -> 'graphics.deltaTracker().'
        DebugCrosshairRenderer.INSTANCE.render(graphics, deltaTracker.getGameTimeDeltaPartialTick(true));
    }
}
//?} else {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.render.Window;
import org.polyfrost.crosshair.render.CrosshairRenderer;
import org.polyfrost.crosshair.render.DebugCrosshairRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Gui.class)
public abstract class CrosshairMixin {

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;hasCrosshair()Z"))
    private boolean polycrosshair$replaceCrosshair(Gui gui, Operation<Boolean> operation, @Local Window window) {
        boolean original = operation.call(gui);
        // not the method's partialTick: Polydium's HUD cache replays this call on later frames with old arguments
        DebugCrosshairRenderer.INSTANCE.render(window, Minecraft.getInstance().timer.partialTick);
        return !CrosshairRenderer.INSTANCE.render(window, original) && original;
    }

    @ModifyExpressionValue(method = "hasCrosshair", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Options;debugEnabled:Z"))
    private boolean polycrosshair$keepCrosshair(boolean debug) {
        return debug && !DebugCrosshairRenderer.INSTANCE.customized();
    }
}
*///?}
