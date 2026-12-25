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
        title = "Customize Attack Indicator",
        description = "Replaces the vanilla crosshair attack indicator with this one. The attack cooldown still follows the vanilla Attack Indicator setting.",
        category = CATEGORY,
        default = false,
    )

    private val blending = root.group(
        id = "attack_indicator_blending",
        title = "Blending",
        description = "Blends the indicator with what's behind it instead of drawing over it. Invert matches vanilla and shows up on any background.",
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
        id = "attack_indicator_color",
        title = "Color",
        description = "The indicator's color while Blending and Charge Colors are off.",
        category = CATEGORY,
        default = PolyColor.rgba(255, 255, 255, 255),
    )

    private val chargeColors = root.group(
        id = "attack_indicator_charge_colors",
        title = "Charge Colors",
        description = "Colors the indicator one way while it fills up and another once it's full.",
        category = CATEGORY,
        enableToggle = true,
        enabledByDefault = false,
    ) {}
    val chargeColorsEnabled: Property<Boolean> = checkNotNull(chargeColors.enableToggle)
    val chargingColor: Property<PolyColor> = chargeColors.color(
        id = "charging",
        title = "Charging Color",
        category = CATEGORY,
        default = PolyColor.rgba(255, 85, 85, 255),
    )
    val readyColor: Property<PolyColor> = chargeColors.color(
        id = "ready",
        title = "Ready Color",
        category = CATEGORY,
        default = PolyColor.rgba(85, 255, 85, 255),
    )
    val chargeColorsWithBlending: Property<Boolean> = chargeColors.switch(
        "blending",
        "Use With Blending",
        description = "Uses these colors instead of the Blending Color while Blending is on.",
        category = CATEGORY,
        default = false,
    )

    val offsetX: Property<Float> = root.slider(
        id = "attack_indicator_offset_x",
        title = "Offset X",
        description = "How far right of its vanilla spot the indicator is drawn, in GUI pixels.",
        category = CATEGORY,
        min = -64f,
        max = 64f,
        default = 0f,
        step = 1f,
    )

    val offsetY: Property<Float> = root.slider(
        id = "attack_indicator_offset_y",
        title = "Offset Y",
        description = "How far below its vanilla spot the indicator is drawn, in GUI pixels.",
        category = CATEGORY,
        min = -64f,
        max = 64f,
        default = 0f,
        step = 1f,
    )

    private val scale = root.group(
        id = "attack_indicator_scale",
        title = "Use Custom Scale",
        description = "Draws the indicator at the scale you pick here, whatever the game's GUI scale is.",
        category = CATEGORY,
        enableToggle = true,
        enabledByDefault = false,
    ) {}
    val customScaleEnabled: Property<Boolean> = checkNotNull(scale.enableToggle)
    val customScale: Property<Float> = scale.slider(
        id = "scale",
        title = "Scale",
        description = "The GUI scale to draw the indicator at. 2 matches the Normal GUI scale.",
        category = CATEGORY,
        min = 0.5f,
        max = 16f,
        default = 2f,
        step = 0.5f,
    )

    private val attack = root.group(
        id = "attack_indicator_attack",
        title = "Attack Cooldown",
        description = "Shows the attack cooldown for the item types picked here.",
        category = CATEGORY,
        enableToggle = true,
        enabledByDefault = true,
    ) {}
    val attackEnabled: Property<Boolean> = checkNotNull(attack.enableToggle)
    val attackSwords: Property<Boolean> = attack.switch("swords", "Swords", category = CATEGORY, default = true)
    val attackAxes: Property<Boolean> = attack.switch("axes", "Axes", category = CATEGORY, default = true)
    val attackTools: Property<Boolean> = attack.switch(
        "tools",
        "Tools",
        description = "Pickaxes, shovels and hoes.",
        category = CATEGORY,
        default = true,
    )
    val attackHeavy: Property<Boolean> = attack.switch(
        "heavy",
        "Tridents, Maces and Spears",
        category = CATEGORY,
        default = true,
    )
    val attackOther: Property<Boolean> = attack.switch(
        "other",
        "Other Items",
        description = "Everything else, including an empty hand.",
        category = CATEGORY,
        default = true,
    )
    val attackAlwaysReady: Property<Boolean> = attack.switch(
        "always_ready",
        "Always Show When Ready",
        description = "Keeps the full indicator on screen once you can attack again, on every item and whether or not you're aiming at a mob.",
        category = CATEGORY,
        default = false,
    )

    val sleep: Property<Boolean> = root.switch(
        id = "attack_indicator_sleep",
        title = "Sleep Progress",
        description = "Fills up while you fall asleep in a bed.",
        category = CATEGORY,
        default = false,
    )

    val blockBreaking: Property<Boolean> = root.switch(
        id = "attack_indicator_block_breaking",
        title = "Block Breaking",
        description = "Fills up as the block you're mining breaks.",
        category = CATEGORY,
        default = false,
    )

    val itemCooldown: Property<Boolean> = root.switch(
        id = "attack_indicator_item_cooldown",
        title = "Item Cooldown",
        description = "Shows the cooldown of held items like ender pearls, chorus fruit and wind charges.",
        category = CATEGORY,
        default = false,
    )

    val bowCharge: Property<Boolean> = root.switch(
        id = "attack_indicator_bow_charge",
        title = "Bow Charge",
        description = "Fills up as you draw a bow or load a crossbow.",
        category = CATEGORY,
        default = false,
    )

    val shieldCooldown: Property<Boolean> = root.switch(
        id = "attack_indicator_shield_cooldown",
        title = "Shield Cooldown",
        description = "Shows how long your shield stays disabled after an axe hit.",
        category = CATEGORY,
        default = false,
    )

    val consumables: Property<Boolean> = root.switch(
        id = "attack_indicator_consumables",
        title = "Consumables",
        description = "Fills up while you eat or drink.",
        category = CATEGORY,
        default = false,
    )

    val storage: Property<Boolean> = root.switch(
        id = "attack_indicator_storage",
        title = "Storage Capacity",
        description = "Shows how full the bundle or shulker box you're holding is.",
        category = CATEGORY,
        default = false,
    )
}

private const val CATEGORY = "Attack Indicator"
//?}
