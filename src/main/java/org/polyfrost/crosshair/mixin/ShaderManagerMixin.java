package org.polyfrost.crosshair.mixin;

//? if >=1.21.6 {
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.resources.Identifier;
import org.polyfrost.crosshair.render.BlendShader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ShaderManager.class)
public class ShaderManagerMixin {
    @ModifyArg(
            method = "loadShader",
            at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableMap$Builder;put(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;", remap = false),
            index = 1
    )
    private static Object polycrosshair$fadeBlendModes(Object source, @Local(argsOnly = true) Identifier file) {
        return file.getPath().equals("shaders/core/position_tex_color.fsh") ? BlendShader.patch((String) source) : source;
    }
}
//?}
