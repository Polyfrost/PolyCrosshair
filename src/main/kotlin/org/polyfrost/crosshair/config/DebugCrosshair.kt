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

class DebugCrosshair(root: Tree) {

    val enabled: Property<Boolean> = root.switch(
        id = "debug_crosshair_enabled",
        title = "polycrosshair.config.debug.enabled",
        description = "polycrosshair.config.debug.enabled.description",
        category = CATEGORY,
        default = false,
    )

    val displayMode: Property<Int> = root.dropdown(
        id = "debug_crosshair_display_mode",
        title = "polycrosshair.config.debug.display-mode",
        description = "polycrosshair.config.debug.display-mode.description",
        category = CATEGORY,
        options = DebugDisplayMode.LABELS.asList(),
        default = DebugDisplayMode.OVERLAY.ordinal,
    )

    val hideCrosshair: Property<Boolean> = root.switch(
        id = "debug_crosshair_hide_crosshair",
        title = "polycrosshair.config.debug.hide-crosshair",
        description = "polycrosshair.config.debug.hide-crosshair.description",
        category = CATEGORY,
        default = true,
    )

    val showInThirdPerson: Property<Boolean> = root.switch(
        id = "debug_crosshair_third_person",
        title = "polycrosshair.config.debug.show-in-third-person",
        description = "polycrosshair.config.debug.show-in-third-person.description",
        category = CATEGORY,
        default = false,
    )

    val perspective: Property<Boolean> = root.switch(
        id = "debug_crosshair_perspective",
        title = "polycrosshair.config.debug.perspective",
        description = "polycrosshair.config.debug.perspective.description",
        category = CATEGORY,
        default = true,
    )

    val axisWidth: Property<Float> = root.slider(
        id = "debug_crosshair_axis_width",
        title = "polycrosshair.config.debug.axis-width",
        description = "polycrosshair.config.debug.axis-width.description",
        category = CATEGORY,
        min = 1f,
        max = 10f,
        default = 2f,
        step = 1f,
    )

    val outlineWidth: Property<Float> = root.slider(
        id = "debug_crosshair_outline_width",
        title = "polycrosshair.config.debug.outline-width",
        description = "polycrosshair.config.debug.outline-width.description",
        category = CATEGORY,
        min = 1f,
        max = 20f,
        default = 4f,
        step = 1f,
    )

    val xAxis = DebugAxis(root, "x", PolyColor.rgba(255, 0, 0, 255))

    val yAxis = DebugAxis(root, "y", PolyColor.rgba(0, 255, 0, 255))

    val zAxis = DebugAxis(root, "z", PolyColor.rgba(127, 127, 255, 255))
}

class DebugAxis(root: Tree, key: String, defaultColor: PolyColor) {

    private val axis = root.group(
        id = "debug_crosshair_$key",
        title = "polycrosshair.config.debug.axis.$key",
        description = "polycrosshair.config.debug.axis.$key.description",
        category = CATEGORY,
        enableToggle = true,
        enabledByDefault = true,
    ) {}
    val enabled: Property<Boolean> = checkNotNull(axis.enableToggle)
    val length: Property<Float> = axis.slider(
        id = "length",
        title = "polycrosshair.config.debug.length",
        description = "polycrosshair.config.debug.length.description",
        category = CATEGORY,
        min = 1f,
        max = 50f,
        default = 10f,
        step = 1f,
    )
    val color: Property<PolyColor> = axis.color(
        id = "color",
        title = "polycrosshair.config.debug.color",
        category = CATEGORY,
        default = defaultColor,
    )
    val outline: Property<Boolean> = axis.switch(
        id = "outline",
        title = "polycrosshair.config.debug.outline",
        category = CATEGORY,
        default = true,
    )
    val outlineColor: Property<PolyColor> = axis.color(
        id = "outline_color",
        title = "polycrosshair.config.debug.outline-color",
        category = CATEGORY,
        default = PolyColor.rgba(0, 0, 0, 255),
    )
}

private const val CATEGORY = "polycrosshair.config.category.debug-crosshair"
