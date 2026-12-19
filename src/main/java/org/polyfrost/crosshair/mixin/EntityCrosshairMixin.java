package org.polyfrost.crosshair.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//? if >=1.21 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.renderer.GameRenderer;
*///?}
import org.polyfrost.crosshair.Compat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "tomeko.entitycrosshair.config.CrosshairRenderer", remap = false)
public abstract class EntityCrosshairMixin {

    //? if >=1.21 {
    @WrapMethod(method = "render")
    private void polycrosshair$inline$override(GuiGraphicsExtractor graphics, Operation<Void> original) {
        if (!Compat.overriding()) original.call(graphics);
    }
    //?} else {
    /*@WrapMethod(method = "drawCrosshair")
    private void polycrosshair$inline$override(GameRenderer renderer, Operation<Void> original) {
        if (!Compat.overriding()) original.call(renderer);
    }
    *///?}
}
