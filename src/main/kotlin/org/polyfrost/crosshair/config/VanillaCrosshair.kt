package org.polyfrost.crosshair.config

import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.config.v1.color
import org.polyfrost.oneconfig.api.config.v1.dropdown
import org.polyfrost.oneconfig.api.config.v1.enableToggle
import org.polyfrost.oneconfig.api.config.v1.group
import org.polyfrost.oneconfig.api.config.v1.slider
import org.polyfrost.oneconfig.api.config.v1.switch

class VanillaCrosshair(root: Tree) {

    val enabled: Property<Boolean> = root.switch(
        id = "vanilla_enabled",
        title = "Customize Vanilla Crosshair",
        description = "Applies these settings to the vanilla crosshair. Only used while Enabled or Use Normal Crosshair is off; otherwise your custom crosshair's settings apply.",
        category = CATEGORY,
        default = false,
    )

    val fixCentering: Property<Boolean> = root.switch(
        id = "vanilla_centered",
        title = "Fix Centering",
        description = "Centers the crosshair on the screen's exact middle pixel. Vanilla can sit half a pixel off depending on window size and GUI scale.",
        category = CATEGORY,
        default = true,
    )

    private val blending = root.group(
        id = "vanilla_blending",
        title = "Blending",
        description = "Blends the crosshair with what's behind it instead of drawing over it. Invert matches vanilla and shows up on any background.",
        category = CATEGORY,
        enableToggle = true,
        enabledByDefault = true,
    ) {}
    val blendingEnabled: Property<Boolean> = checkNotNull(blending.enableToggle)
    val blendMode: Property<Int> = blending.dropdown(
        id = "mode",
        title = "Blend Mode",
        description = BLEND_MODE_DESCRIPTION,
        category = CATEGORY,
        options = BlendMode.LABELS,
        default = BlendMode.INVERT.ordinal,
    )
    val blend: BlendMode? get() = BlendMode.active(blendingEnabled, blendMode)
    val blendingColor: Property<PolyColor> = blending.color(
        id = "color",
        title = "Blending Color",
        category = CATEGORY,
        default = PolyColor.rgba(255, 255, 255, 255),
    )

    val color: Property<PolyColor> = root.color(
        id = "vanilla_color",
        title = "Color",
        description = "The crosshair's color while Blending is off.",
        category = CATEGORY,
        default = PolyColor.rgba(255, 255, 255, 255),
    )

    private val scale = root.group(
        id = "vanilla_scale",
        title = "Use Custom Scale",
        description = "Draws the crosshair at the scale you pick here, whatever the game's GUI scale is.",
        category = CATEGORY,
        enableToggle = true,
        enabledByDefault = false,
    ) {}
    val customScaleEnabled: Property<Boolean> = checkNotNull(scale.enableToggle)
    val customScale: Property<Float> = scale.slider(
        id = "scale",
        title = "Scale",
        description = "The GUI scale to draw the crosshair at. 2 matches the Normal GUI scale.",
        category = CATEGORY,
        min = 0.5f,
        max = 16f,
        default = 2f,
        step = 0.5f,
    )

    val showInThirdPerson: Property<Boolean> = root.switch(
        id = "vanilla_third_person",
        title = "Show in Third Person",
        description = "Shows the crosshair in third person too.",
        category = CATEGORY,
        //? if >=1.21 {
        default = false,
        //?} else {
        /*default = true,
        *///?}
    )

    val visibleInSpectator: Property<Boolean> = root.switch(
        id = "vanilla_spectator",
        title = "Always Visible in Spectator",
        description = "Shows the crosshair the whole time you're spectating. Vanilla only shows it when you look at something you can interact with.",
        category = CATEGORY,
        default = false,
    )
}

private const val CATEGORY = "General"
