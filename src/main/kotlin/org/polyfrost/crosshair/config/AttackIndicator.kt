package org.polyfrost.crosshair.config

//? if >=1.21 {
import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.config.v1.color
import org.polyfrost.oneconfig.api.config.v1.dropdown
import org.polyfrost.oneconfig.api.config.v1.enableToggle
import org.polyfrost.oneconfig.api.config.v1.group
import org.polyfrost.oneconfig.api.config.v1.slider
import org.polyfrost.oneconfig.api.config.v1.switch

class AttackIndicator(root: Tree) {

    val enabled: Property<Boolean> = root.switch(
        id = "attack_indicator_enabled",
        title = "polycrosshair.config.attack-indicator.enabled",
        description = "polycrosshair.config.attack-indicator.enabled.description",
        category = CATEGORY,
        default = false,
    )

    private val blending = root.group(
        id = "attack_indicator_blending",
        title = "polycrosshair.config.attack-indicator.blending",
        description = "polycrosshair.config.attack-indicator.blending.description",
        category = CATEGORY,
        enableToggle = true,
        enabledByDefault = true,
    ) {}
    val blendingEnabled: Property<Boolean> = checkNotNull(blending.enableToggle)
    val blendMode: Property<Int> = blending.dropdown(
        id = "mode",
        title = "polycrosshair.config.attack-indicator.blend-mode",
        description = BLEND_MODE_DESCRIPTION,
        category = CATEGORY,
        options = BlendMode.LABELS,
        default = BlendMode.INVERT.ordinal,
    )
    val blend: BlendMode? get() = BlendMode.active(blendingEnabled, blendMode)
    val blendingColor: Property<PolyColor> = blending.color(
        id = "color",
        title = "polycrosshair.config.attack-indicator.blending-color",
        category = CATEGORY,
        default = PolyColor.rgba(255, 255, 255, 255),
    )

    val color: Property<PolyColor> = root.color(
        id = "attack_indicator_color",
        title = "polycrosshair.config.attack-indicator.color",
        description = "polycrosshair.config.attack-indicator.color.description",
        category = CATEGORY,
        default = PolyColor.rgba(255, 255, 255, 255),
    )

    private val chargeColors = root.group(
        id = "attack_indicator_charge_colors",
        title = "polycrosshair.config.attack-indicator.charge-colors",
        description = "polycrosshair.config.attack-indicator.charge-colors.description",
        category = CATEGORY,
        enableToggle = true,
        enabledByDefault = false,
    ) {}
    val chargeColorsEnabled: Property<Boolean> = checkNotNull(chargeColors.enableToggle)
    val chargingColor: Property<PolyColor> = chargeColors.color(
        id = "charging",
        title = "polycrosshair.config.attack-indicator.charging-color",
        category = CATEGORY,
        default = PolyColor.rgba(255, 85, 85, 255),
    )
    val readyColor: Property<PolyColor> = chargeColors.color(
        id = "ready",
        title = "polycrosshair.config.attack-indicator.ready-color",
        category = CATEGORY,
        default = PolyColor.rgba(85, 255, 85, 255),
    )
    val chargeColorsWithBlending: Property<Boolean> = chargeColors.switch(
        "blending",
        "polycrosshair.config.attack-indicator.charge-colors-with-blending",
        description = "polycrosshair.config.attack-indicator.charge-colors-with-blending.description",
        category = CATEGORY,
        default = false,
    )

    val offsetX: Property<Float> = root.slider(
        id = "attack_indicator_offset_x",
        title = "polycrosshair.config.attack-indicator.offset-x",
        description = "polycrosshair.config.attack-indicator.offset-x.description",
        category = CATEGORY,
        min = -64f,
        max = 64f,
        default = 0f,
        step = 1f,
    )

    val offsetY: Property<Float> = root.slider(
        id = "attack_indicator_offset_y",
        title = "polycrosshair.config.attack-indicator.offset-y",
        description = "polycrosshair.config.attack-indicator.offset-y.description",
        category = CATEGORY,
        min = -64f,
        max = 64f,
        default = 0f,
        step = 1f,
    )

    private val scale = root.group(
        id = "attack_indicator_scale",
        title = "polycrosshair.config.attack-indicator.scale",
        description = "polycrosshair.config.attack-indicator.scale.description",
        category = CATEGORY,
        enableToggle = true,
        enabledByDefault = false,
    ) {}
    val customScaleEnabled: Property<Boolean> = checkNotNull(scale.enableToggle)
    val customScale: Property<Float> = scale.slider(
        id = "scale",
        title = "polycrosshair.config.attack-indicator.custom-scale",
        description = "polycrosshair.config.attack-indicator.custom-scale.description",
        category = CATEGORY,
        min = 0.5f,
        max = 6f,
        default = 2f,
        step = 0.5f,
    )

    private val attack = root.group(
        id = "attack_indicator_attack",
        title = "polycrosshair.config.attack-indicator.attack",
        description = "polycrosshair.config.attack-indicator.attack.description",
        category = CATEGORY,
        enableToggle = true,
        enabledByDefault = true,
    ) {}
    val attackEnabled: Property<Boolean> = checkNotNull(attack.enableToggle)
    val attackSwords: Property<Boolean> = attack.switch("swords", "polycrosshair.config.attack-indicator.attack-swords", category = CATEGORY, default = true)
    val attackAxes: Property<Boolean> = attack.switch("axes", "polycrosshair.config.attack-indicator.attack-axes", category = CATEGORY, default = true)
    val attackTools: Property<Boolean> = attack.switch(
        "tools",
        "polycrosshair.config.attack-indicator.attack-tools",
        description = "polycrosshair.config.attack-indicator.attack-tools.description",
        category = CATEGORY,
        default = true,
    )
    val attackHeavy: Property<Boolean> = attack.switch(
        "heavy",
        "polycrosshair.config.attack-indicator.attack-heavy",
        category = CATEGORY,
        default = true,
    )
    val attackOther: Property<Boolean> = attack.switch(
        "other",
        "polycrosshair.config.attack-indicator.attack-other",
        description = "polycrosshair.config.attack-indicator.attack-other.description",
        category = CATEGORY,
        default = true,
    )
    val attackAlwaysReady: Property<Boolean> = attack.switch(
        "always_ready",
        "polycrosshair.config.attack-indicator.attack-always-ready",
        description = "polycrosshair.config.attack-indicator.attack-always-ready.description",
        category = CATEGORY,
        default = false,
    )

    val sleep: Property<Boolean> = root.switch(
        id = "attack_indicator_sleep",
        title = "polycrosshair.config.attack-indicator.sleep",
        description = "polycrosshair.config.attack-indicator.sleep.description",
        category = CATEGORY,
        default = false,
    )

    val blockBreaking: Property<Boolean> = root.switch(
        id = "attack_indicator_block_breaking",
        title = "polycrosshair.config.attack-indicator.block-breaking",
        description = "polycrosshair.config.attack-indicator.block-breaking.description",
        category = CATEGORY,
        default = false,
    )

    val itemCooldown: Property<Boolean> = root.switch(
        id = "attack_indicator_item_cooldown",
        title = "polycrosshair.config.attack-indicator.item-cooldown",
        description = "polycrosshair.config.attack-indicator.item-cooldown.description",
        category = CATEGORY,
        default = false,
    )

    val bowCharge: Property<Boolean> = root.switch(
        id = "attack_indicator_bow_charge",
        title = "polycrosshair.config.attack-indicator.bow-charge",
        description = "polycrosshair.config.attack-indicator.bow-charge.description",
        category = CATEGORY,
        default = false,
    )

    val shieldCooldown: Property<Boolean> = root.switch(
        id = "attack_indicator_shield_cooldown",
        title = "polycrosshair.config.attack-indicator.shield-cooldown",
        description = "polycrosshair.config.attack-indicator.shield-cooldown.description",
        category = CATEGORY,
        default = false,
    )

    val consumables: Property<Boolean> = root.switch(
        id = "attack_indicator_consumables",
        title = "polycrosshair.config.attack-indicator.consumables",
        description = "polycrosshair.config.attack-indicator.consumables.description",
        category = CATEGORY,
        default = false,
    )

    val storage: Property<Boolean> = root.switch(
        id = "attack_indicator_storage",
        title = "polycrosshair.config.attack-indicator.storage",
        description = "polycrosshair.config.attack-indicator.storage.description",
        category = CATEGORY,
        default = false,
    )
}

private const val CATEGORY = "polycrosshair.config.category.attack-indicator"
//?}
