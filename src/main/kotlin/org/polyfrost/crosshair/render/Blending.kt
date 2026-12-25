package org.polyfrost.crosshair.render

import org.polyfrost.crosshair.config.BlendMode
//? if >=26.3 {
import com.mojang.renderpearl.api.pipeline.BlendFactor as SrcFactor
import com.mojang.renderpearl.api.pipeline.BlendFactor as DstFactor
//?} elif >=26.2 {
/*import com.mojang.blaze3d.platform.BlendFactor as SrcFactor
import com.mojang.blaze3d.platform.BlendFactor as DstFactor
*///?} elif >=1.21.6 {
/*import com.mojang.blaze3d.platform.SourceFactor as SrcFactor
import com.mojang.blaze3d.platform.DestFactor as DstFactor
*///?}
//? if >=1.21.6
import com.mojang.renderpearl.api.pipeline.BlendFunction
//? if >=26.1
import com.mojang.renderpearl.api.pipeline.ColorTargetState
//? if >=26.3 {
import com.mojang.renderpearl.api.pipeline.BlendOp
//?} elif >=26.2
/*import com.mojang.blaze3d.platform.BlendOp*/
//? if >=26.4 {
/*import com.mojang.blaze3d.`pipeline`.RenderPipeline
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.renderer.BindGroupLayouts
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.resources.Identifier
*///?} elif >=1.21.6 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.resources.Identifier
//?} elif >=1.21 {
/*import com.mojang.blaze3d.systems.RenderSystem
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.ShaderInstance
import org.lwjgl.opengl.GL
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL14
import org.lwjgl.opengl.GL20
import org.lwjgl.opengl.GL41
*///?} else {
/*import com.mojang.blaze3d.platform.GlStateManager
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiElement
import org.lwjgl.BufferUtils
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL13
import org.lwjgl.opengl.GL14
import org.lwjgl.opengl.GL20
*///?}

object Blending {
    private const val NO_FADE = -1

    // the shade (0 or 1) that leaves the background unchanged, which transparent pixels fade to
    private fun neutral(mode: BlendMode?): Int = when (mode) {
        BlendMode.MULTIPLY, BlendMode.DARKEN -> 1
        BlendMode.SCREEN, BlendMode.INVERT, BlendMode.LIGHTEN -> 0
        else -> NO_FADE
    }

    //? if >=1.21.6 {
    private val custom = mapOf(
        variant(BlendMode.INVERT, BlendFunction(SrcFactor.ONE_MINUS_DST_COLOR, DstFactor.ONE_MINUS_SRC_COLOR, SrcFactor.ZERO, DstFactor.ONE)),
        variant(BlendMode.ADDITIVE, BlendFunction(SrcFactor.SRC_ALPHA, DstFactor.ONE, SrcFactor.ONE, DstFactor.ONE_MINUS_SRC_ALPHA)),
        variant(BlendMode.MULTIPLY, BlendFunction(SrcFactor.ZERO, DstFactor.SRC_COLOR, SrcFactor.ZERO, DstFactor.ONE)),
        variant(BlendMode.SCREEN, BlendFunction(SrcFactor.ONE, DstFactor.ONE_MINUS_SRC_COLOR, SrcFactor.ONE, DstFactor.ONE_MINUS_SRC_ALPHA)),
        //? if >=26.2 {
        variant(BlendMode.SUBTRACT, BlendFunction(SrcFactor.SRC_ALPHA, DstFactor.ONE, BlendOp.REVERSE_SUBTRACT, SrcFactor.ZERO, DstFactor.ONE, BlendOp.ADD)),
        variant(BlendMode.DARKEN, BlendFunction(SrcFactor.ONE, DstFactor.ONE, BlendOp.MIN, SrcFactor.ZERO, DstFactor.ONE, BlendOp.ADD)),
        variant(BlendMode.LIGHTEN, BlendFunction(SrcFactor.ONE, DstFactor.ONE, BlendOp.MAX, SrcFactor.ZERO, DstFactor.ONE, BlendOp.ADD)),
        //?} else {
        /*variant(BlendMode.SUBTRACT, BlendFunction(SrcFactor.SRC_ALPHA, DstFactor.ONE, SrcFactor.ZERO, DstFactor.ONE), "_op_reverse_subtract"),
        variant(BlendMode.DARKEN, BlendFunction(SrcFactor.ONE, DstFactor.ONE, SrcFactor.ZERO, DstFactor.ONE), "_op_min"),
        variant(BlendMode.LIGHTEN, BlendFunction(SrcFactor.ONE, DstFactor.ONE, SrcFactor.ZERO, DstFactor.ONE), "_op_max"),
        *///?}
    )

    fun pipeline(mode: BlendMode?) = if (mode == null) RenderPipelines.GUI_TEXTURED else custom.getValue(mode)

    //? if >=26.4 {
    /*private fun variant(mode: BlendMode, function: BlendFunction, opSuffix: String = ""): Pair<BlendMode, GuiPipeline> {
        val pipeline = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withColorTargetState(ColorTargetState(function))
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withVertexShader("core/position_tex_color")
            .withFragmentShader("core/position_tex_color")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .withLocation(Identifier.fromNamespaceAndPath("polycrosshair", "pipeline/gui_textured_${mode.name.lowercase()}$opSuffix"))
            .apply { if (neutral(mode) != NO_FADE) withShaderDefine(BlendShader.NEUTRAL, neutral(mode).toFloat()) }
            .build()
        return mode to GuiPipeline.of { pipeline }
    }
    *///?} else {
    private fun variant(mode: BlendMode, function: BlendFunction, opSuffix: String = "") =
        mode to RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("polycrosshair", "pipeline/gui_textured_${mode.name.lowercase()}$opSuffix"))
            //? if >=26.1 {
            .withColorTargetState(ColorTargetState(function))
            //?} else
            //.withBlend(function)
            .apply { if (neutral(mode) != NO_FADE) withShaderDefine(BlendShader.NEUTRAL, neutral(mode).toFloat()) }
            .build()
    //?}
    //?} else {
    /*private var faded = NO_FADE

    //? if >=1.21 {
    // VulkanMod has no OpenGL context, so a raw GL call crashes
    private val vulkan = FabricLoader.getInstance().isModLoaded("vulkanmod")
    private var shader: ShaderInstance? = null
    private var uniform = -1

    private fun fade(neutral: Int) {
        if (vulkan || neutral == faded || GL.getCapabilities().glProgramUniform1i == 0L) return
        val current = GameRenderer.getPositionTexShader() ?: return
        if (current !== shader) {
            shader = current
            uniform = GL20.glGetUniformLocation(current.id, BlendShader.NEUTRAL)
        }
        GL41.glProgramUniform1i(current.id, uniform, neutral + 1)
        faded = neutral
    }
    //?} else {
    /^private val black = BufferUtils.createFloatBuffer(4)

    private fun fade(neutral: Int) {
        if (neutral == faded) return
        faded = neutral
        GlStateManager.activeTexture(GL13.GL_TEXTURE2)
        if (neutral == NO_FADE) {
            GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE)
            GlStateManager.disableTexture()
        } else {
            GlStateManager.enableTexture()
            Minecraft.getInstance().textureManager.bind(GuiElement.ICONS_LOCATION)
            GL11.glTexEnv(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_COLOR, black)
            combine(GL11.GL_TEXTURE_ENV_MODE, GL13.GL_COMBINE)
            combine(GL13.GL_COMBINE_RGB, GL13.GL_INTERPOLATE)
            combine(GL13.GL_SOURCE0_RGB, GL13.GL_PREVIOUS)
            combine(GL13.GL_OPERAND0_RGB, GL11.GL_SRC_COLOR)
            combine(GL13.GL_SOURCE1_RGB, GL13.GL_CONSTANT)
            combine(GL13.GL_OPERAND1_RGB, if (neutral == 1) GL11.GL_ONE_MINUS_SRC_COLOR else GL11.GL_SRC_COLOR)
            combine(GL13.GL_SOURCE2_RGB, GL13.GL_PREVIOUS)
            combine(GL13.GL_OPERAND2_RGB, GL11.GL_SRC_ALPHA)
            combine(GL13.GL_COMBINE_ALPHA, GL11.GL_REPLACE)
            combine(GL13.GL_SOURCE0_ALPHA, GL13.GL_PREVIOUS)
            combine(GL13.GL_OPERAND0_ALPHA, GL11.GL_SRC_ALPHA)
        }
        GlStateManager.activeTexture(GL13.GL_TEXTURE0)
    }

    private fun combine(name: Int, value: Int) = GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, name, value)
    ^///?}

    fun apply(mode: BlendMode?, fade: Boolean = true) {
        fade(if (fade) neutral(mode) else NO_FADE)
        val equation = when (mode) {
            BlendMode.SUBTRACT -> GL14.GL_FUNC_REVERSE_SUBTRACT
            BlendMode.DARKEN -> GL14.GL_MIN
            BlendMode.LIGHTEN -> GL14.GL_MAX
            else -> GL14.GL_FUNC_ADD
        }
        //? if >=1.21
        if (vulkan) RenderSystem.blendEquation(equation) else
        GL20.glBlendEquationSeparate(equation, GL14.GL_FUNC_ADD)
        when (mode) {
            null -> blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA)
            BlendMode.INVERT -> blendFunc(GL11.GL_ONE_MINUS_DST_COLOR, GL11.GL_ONE_MINUS_SRC_COLOR, GL11.GL_ZERO, GL11.GL_ONE)
            BlendMode.ADDITIVE -> blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA)
            BlendMode.MULTIPLY -> blendFunc(GL11.GL_ZERO, GL11.GL_SRC_COLOR, GL11.GL_ZERO, GL11.GL_ONE)
            BlendMode.SCREEN -> blendFunc(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_COLOR, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA)
            BlendMode.SUBTRACT -> blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO, GL11.GL_ONE)
            BlendMode.DARKEN, BlendMode.LIGHTEN -> blendFunc(GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO, GL11.GL_ONE)
        }
    }

    private fun blendFunc(src: Int, dst: Int, srcAlpha: Int, dstAlpha: Int) =
        //? if >=1.21 {
        RenderSystem.blendFuncSeparate(src, dst, srcAlpha, dstAlpha)
        //?} else
        //GlStateManager.blendFuncSeparate(src, dst, srcAlpha, dstAlpha)
    *///?}
}
