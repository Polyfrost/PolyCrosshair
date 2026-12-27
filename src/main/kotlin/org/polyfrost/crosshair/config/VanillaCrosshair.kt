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
        title = "polycrosshair.config.vanilla.enabled",
        description = "polycrosshair.config.vanilla.enabled.description",
        category = CATEGORY,
        default = false,
    )

    val fixCentering: Property<Boolean> = root.switch(
        id = "vanilla_centered",
        title = "polycrosshair.config.vanilla.fix-centering",
        description = "polycrosshair.config.vanilla.fix-centering.description",
        category = CATEGORY,
        default = true,
    )

    private val blending = root.group(
        id = "vanilla_blending",
        title = "polycrosshair.config.vanilla.blending",
        description = "polycrosshair.config.vanilla.blending.description",
        category = CATEGORY,
        enableToggle = true,
        enabledByDefault = true,
    ) {}
    val blendingEnabled: Property<Boolean> = checkNotNull(blending.enableToggle)
    val blendMode: Property<Int> = blending.dropdown(
        id = "mode",
        title = "polycrosshair.config.vanilla.blend-mode",
        description = BLEND_MODE_DESCRIPTION,
        category = CATEGORY,
        options = BlendMode.LABELS,
        default = BlendMode.INVERT.ordinal,
    )
    val blend: BlendMode? get() = BlendMode.active(blendingEnabled, blendMode)
    val blendingColor: Property<PolyColor> = blending.color(
        id = "color",
        title = "polycrosshair.config.vanilla.blending-color",
        category = CATEGORY,
        default = PolyColor.rgba(255, 255, 255, 255),
    )

    val color: Property<PolyColor> = root.color(
        id = "vanilla_color",
        title = "polycrosshair.config.vanilla.color",
        description = "polycrosshair.config.vanilla.color.description",
        category = CATEGORY,
        default = PolyColor.rgba(255, 255, 255, 255),
    )

    private val scale = root.group(
        id = "vanilla_scale",
        title = "polycrosshair.config.vanilla.scale",
        description = "polycrosshair.config.vanilla.scale.description",
        category = CATEGORY,
        enableToggle = true,
        enabledByDefault = false,
    ) {}
    val customScaleEnabled: Property<Boolean> = checkNotNull(scale.enableToggle)
    val customScale: Property<Float> = scale.slider(
        id = "scale",
        title = "polycrosshair.config.vanilla.custom-scale",
        description = "polycrosshair.config.vanilla.custom-scale.description",
        category = CATEGORY,
        min = 0.5f,
        max = 6f,
        default = 2f,
        step = 0.5f,
    )

    val showInThirdPerson: Property<Boolean> = root.switch(
        id = "vanilla_third_person",
        title = "polycrosshair.config.vanilla.show-in-third-person",
        description = "polycrosshair.config.vanilla.show-in-third-person.description",
        category = CATEGORY,
        //? if >=1.21 {
        default = false,
        //?} else {
        /*default = true,
        *///?}
    )

    val visibleInSpectator: Property<Boolean> = root.switch(
        id = "vanilla_spectator",
        title = "polycrosshair.config.vanilla.visible-in-spectator",
        description = "polycrosshair.config.vanilla.visible-in-spectator.description",
        category = CATEGORY,
        default = false,
    )
}

private const val CATEGORY = "polycrosshair.config.category.general"
