package org.polyfrost.crosshair.mixin;

//? if >=1.21.6 && <26.2 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.mojang.blaze3d.opengl.GlCommandEncoder")
public class GlCommandEncoderMixin {
    @Shadow
    private RenderPipeline lastPipeline;

    @Unique
    private static int polycrosshair$equation = GL14.GL_FUNC_ADD;

    // identity is how the game itself decides whether the pipeline changed
    @SuppressWarnings("ReferenceEquality")
    @Inject(method = "applyPipelineState", at = @At("HEAD"))
    private void polycrosshair$applyBlendOp(RenderPipeline pipeline, CallbackInfo ci) {
        if (pipeline == lastPipeline) return;
        String path = pipeline.getLocation().getPath();
        int equation = path.endsWith("_op_reverse_subtract") ? GL14.GL_FUNC_REVERSE_SUBTRACT
                : path.endsWith("_op_min") ? GL14.GL_MIN
                : path.endsWith("_op_max") ? GL14.GL_MAX
                : GL14.GL_FUNC_ADD;
        if (equation != polycrosshair$equation) {
            polycrosshair$equation = equation;
            GL20.glBlendEquationSeparate(equation, GL14.GL_FUNC_ADD);
        }
    }
}
*///?}
