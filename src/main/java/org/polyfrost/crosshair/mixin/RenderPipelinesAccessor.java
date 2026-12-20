package org.polyfrost.crosshair.mixin;

//? if >=1.21.6 && <26.4 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderPipelines.class)
public interface RenderPipelinesAccessor {
    @Accessor("GUI_TEXTURED_SNIPPET")
    static RenderPipeline.Snippet polycrosshair$guiTexturedSnippet() {
        throw new AssertionError();
    }
}
//?}
