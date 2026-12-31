package org.polyfrost.crosshair.config

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import org.polyfrost.compose.render.PolyColor
import org.polyfrost.crosshair.ui.CrosshairEditor
import org.polyfrost.oneconfig.api.config.v1.MetaKeys
import org.polyfrost.oneconfig.api.config.v1.Properties
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.ShareCodeResult
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.config.v1.Visualizer
import org.polyfrost.oneconfig.api.config.v1.applyShareCode
import org.polyfrost.oneconfig.api.config.v1.color
import org.polyfrost.oneconfig.api.config.v1.button
import org.polyfrost.oneconfig.api.config.v1.dropdown
import org.polyfrost.oneconfig.api.config.v1.enableToggle
import org.polyfrost.oneconfig.api.config.v1.group
import org.polyfrost.oneconfig.api.config.v1.hidden
import org.polyfrost.oneconfig.api.config.v1.set
import org.polyfrost.oneconfig.api.config.v1.slider
import org.polyfrost.oneconfig.api.config.v1.switch
import org.polyfrost.oneconfig.api.config.v1.toShareCode
import java.util.Base64
import java.util.function.Predicate
import java.util.zip.GZIPInputStream

class CrosshairProfile(
    root: Tree,
    val key: String,
    val category: String,
    val defaultImage: String = CrosshairPixels.DEFAULT,
    enabledDescription: String = "",
    enabledDefault: Boolean = false,
    indicator: Boolean = false,
    copySource: (() -> CrosshairProfile)? = null,
) {
    @Volatile
    var revision: Int = 0
        private set

    val enabled: Property<Boolean> = root.switch(
        id = "${key}_enabled",
        title = "polycrosshair.config.$key.enabled",
        description = enabledDescription.ifEmpty { "polycrosshair.config.$key.enabled.description" },
        category = category,
        default = enabledDefault,
    )

    // creating the property registers the button; nothing reads it afterwards
    @Suppress("unused")
    private val copyButton: Property<Void>? = copySource?.let { source ->
        root.button(
            id = "${key}_copy",
            title = "polycrosshair.config.profile.copy-button",
            description = "polycrosshair.config.$key.copy.description",
            category = category,
            text = "polycrosshair.config.profile.copy-button.text",
        ) { copyFrom(source()) }
    }

    val image: Property<String> = Properties.simple("${key}_image", "polycrosshair.config.profile.image", null, defaultImage, String::class.java).also {
        it[MetaKeys.VISUALIZER] = Visualizer { prop -> CrosshairEditor(this, prop) }
        it[MetaKeys.CATEGORY] = category
        it[MetaKeys.HIDE_LABEL] = true
        root.put(it)
    }

    val circles: Property<String> = root.hidden("${key}_circles", "")

    val rotation: Property<Float> = root.slider(
        id = "${key}_rotation",
        title = "polycrosshair.config.profile.rotation",
        description = "polycrosshair.config.profile.rotation.description",
        category = category,
        min = 0f, max = 360f, default = 0f, step = 1f, unit = "°",
    )

    val offsetX: Property<Float>? = if (indicator) root.slider(
        id = "${key}_offset_x",
        title = "polycrosshair.config.profile.offset-x",
        description = "polycrosshair.config.profile.offset-x.description",
        category = category,
        min = -32f,
        max = 32f,
        default = 0f,
        step = 1f,
    ) else null

    val offsetY: Property<Float>? = if (indicator) root.slider(
        id = "${key}_offset_y",
        title = "polycrosshair.config.profile.offset-y",
        description = "polycrosshair.config.profile.offset-y.description",
        category = category,
        min = -32f,
        max = 32f,
        default = 11f,
        step = 1f,
    ) else null

    private val orbit = if (indicator) root.group(
        id = "${key}_orbit",
        title = "polycrosshair.config.profile.orbit",
        description = "polycrosshair.config.profile.orbit.description",
        category = category,
        enableToggle = true,
        enabledByDefault = true,
    ) {} else null
    val orbitEnabled: Property<Boolean>? = orbit?.enableToggle
    val orbitRadius: Property<Float>? = orbit?.slider(
        id = "radius",
        title = "polycrosshair.config.profile.orbit-radius",
        description = "polycrosshair.config.profile.orbit-radius.description",
        category = category,
        min = 0f,
        max = 32f,
        default = 11f,
        step = 1f,
    )

    val attackIndicatorGap: Property<Float>? = if (indicator) root.slider(
        id = "${key}_attack_indicator_gap",
        title = "polycrosshair.config.profile.attack-indicator-gap",
        description = "polycrosshair.config.profile.attack-indicator-gap.description",
        category = category,
        min = -16f,
        max = 16f,
        default = -2f,
        step = 1f,
    ) else null

    val gridSize: Property<Int> = root.dropdown(
        id = "${key}_grid_size",
        title = "polycrosshair.config.profile.grid-size",
        description = "polycrosshair.config.profile.grid-size.description",
        category = category,
        options = GridSize.LABELS.asList(),
        default = GridSize.ONE.ordinal,
    )

    val resizeStretch: Property<Boolean> = root.switch(
        id = "${key}_resize_stretch",
        title = "polycrosshair.config.profile.resize-stretch",
        description = "polycrosshair.config.profile.resize-stretch.description",
        category = category,
        default = true,
    )

    private val outline = root.group(
        id = "${key}_outline",
        title = "polycrosshair.config.profile.outline",
        description = "polycrosshair.config.profile.outline.description",
        category = category,
        enableToggle = true,
        enabledByDefault = false,
    ) {}
    val outlineEnabled: Property<Boolean> = checkNotNull(outline.enableToggle)
    val outlineThickness: Property<Float> = outline.slider(
        id = "thickness",
        title = "polycrosshair.config.profile.outline-thickness",
        description = "polycrosshair.config.profile.outline-thickness.description",
        category = category,
        min = 0f,
        max = 1f,
        default = 0.5f,
        step = 0.01f,
    )
    val outlineColor: Property<PolyColor> = outline.color(
        id = "color",
        title = "polycrosshair.config.profile.outline-color",
        category = category,
        default = PolyColor.rgba(0, 0, 0, 255),
    )

    private val blending = root.group(
        id = "${key}_blending",
        title = "polycrosshair.config.profile.blending",
        description = "polycrosshair.config.profile.blending.description",
        category = category,
        enableToggle = true,
        enabledByDefault = true,
    ) {}
    val blendingEnabled: Property<Boolean> = checkNotNull(blending.enableToggle)
    val blendMode: Property<Int> = blending.dropdown(
        id = "mode",
        title = "polycrosshair.config.profile.blend-mode",
        description = BLEND_MODE_DESCRIPTION,
        category = category,
        options = BlendMode.LABELS,
        default = BlendMode.INVERT.ordinal,
    )
    val blend: BlendMode? get() = BlendMode.active(blendingEnabled, blendMode)
    val blendingColor: Property<PolyColor> = blending.color(
        id = "color",
        title = "polycrosshair.config.profile.blending-color",
        category = category,
        default = PolyColor.rgba(255, 255, 255, 255),
    )

    private val health = root.group(
        id = "${key}_health",
        title = "polycrosshair.config.profile.health",
        description = "polycrosshair.config.profile.health.description",
        category = category,
        enableToggle = true,
        enabledByDefault = false,
    ) {}
    val healthEnabled: Property<Boolean> = checkNotNull(health.enableToggle)
    val healthThreshold: Property<Float> = health.slider(
        id = "threshold",
        title = "polycrosshair.config.profile.health-threshold",
        description = "polycrosshair.config.profile.health-threshold.description",
        category = category,
        min = 1f,
        max = 20f,
        default = 6f,
        step = 1f,
    )
    val healthColor: Property<PolyColor> = health.color(
        id = "color",
        title = "polycrosshair.config.profile.health-color",
        category = category,
        default = PolyColor.rgba(255, 60, 60, 255),
    )

    private val bow = if (indicator) null else root.group(
        id = "${key}_bow",
        title = "polycrosshair.config.profile.bow",
        description = "polycrosshair.config.profile.bow.description",
        category = category,
        enableToggle = true,
        enabledByDefault = false,
    ) {}
    val bowEnabled: Property<Boolean>? = bow?.enableToggle
    val bowScale: Property<Float>? = bow?.slider(
        id = "animation_scale",
        title = "polycrosshair.config.profile.bow-scale",
        description = "polycrosshair.config.profile.bow-scale.description",
        category = category,
        min = 1f,
        max = 10f,
        default = 3f,
        step = 0.01f,
    )

    //? if >=1.21 {
    private val attack = if (indicator) null else root.group(
        id = "${key}_attack",
        title = "polycrosshair.config.profile.attack",
        description = "polycrosshair.config.profile.attack.description",
        category = category,
        enableToggle = true,
        enabledByDefault = false,
    ) {}
    val attackEnabled: Property<Boolean>? = attack?.enableToggle
    val attackScale: Property<Float>? = attack?.slider(
        id = "animation_scale",
        title = "polycrosshair.config.profile.attack-scale",
        description = "polycrosshair.config.profile.attack-scale.description",
        category = category,
        min = 1f,
        max = 10f,
        default = 3f,
        step = 0.01f,
    )
    //?}

    private val scale = root.group(
        id = "${key}_scale",
        title = "polycrosshair.config.profile.scale",
        description = "polycrosshair.config.profile.scale.description",
        category = category,
        enableToggle = true,
        enabledByDefault = false,
    ) {}
    val customScaleEnabled: Property<Boolean> = checkNotNull(scale.enableToggle)
    val customScale: Property<Float> = scale.slider(
        id = "scale",
        title = "polycrosshair.config.profile.custom-scale",
        description = "polycrosshair.config.profile.custom-scale.description",
        category = category,
        min = 0.5f,
        max = 6f,
        default = 2f,
        step = 0.5f,
    )
    val smoothScale: Property<Boolean> = scale.switch(
        id = "smooth",
        title = "polycrosshair.config.profile.smooth-scale",
        description = "polycrosshair.config.profile.smooth-scale.description",
        category = category,
        default = false,
    )

    val showInThirdPerson: Property<Boolean> = root.switch(
        id = "${key}_third_person",
        title = "polycrosshair.config.profile.show-in-third-person",
        description = "polycrosshair.config.profile.show-in-third-person.description",
        category = category,
        //? if >=1.21 {
        default = false,
        //?} else {
        /*default = true,
        *///?}
    )

    val visibleInSpectator: Property<Boolean> = root.switch(
        id = "${key}_spectator",
        title = "polycrosshair.config.profile.visible-in-spectator",
        description = "polycrosshair.config.profile.visible-in-spectator.description",
        category = category,
        default = false,
    )

    val grid: GridSize get() = GridSize.of(gridSize.get() ?: GridSize.ONE.ordinal)

    fun pixels(): CrosshairPixels = CrosshairPixels.load(image.get().orEmpty(), grid.cells, resizeStretch.get() == true)

    fun circles(): CrosshairCircles = CrosshairCircles.load(circles.get().orEmpty(), grid.cells, resizeStretch.get() == true)

    fun write(pixels: CrosshairPixels, circles: CrosshairCircles) {
        image.set(pixels.toBase64())
        this.circles.set(circles.encode())
        revision++
    }

    private val shared: Map<String, Property<*>> = buildMap {
        fun add(name: String, property: Property<*>?) {
            if (property != null) put(name, property)
        }
        add("grid", gridSize)
        add("stretch", resizeStretch)
        add("image", image)
        add("circles", circles)
        add("rotation", rotation)
        add("offset_x", offsetX)
        add("offset_y", offsetY)
        add("orbit", orbitEnabled)
        add("orbit_radius", orbitRadius)
        add("attack_indicator_gap", attackIndicatorGap)
        add("outline", outlineEnabled)
        add("outline_thickness", outlineThickness)
        add("outline_color", outlineColor)
        add("blending", blendingEnabled)
        add("blend_mode", blendMode)
        add("blending_color", blendingColor)
        add("health", healthEnabled)
        add("health_threshold", healthThreshold)
        add("health_color", healthColor)
        add("bow", bowEnabled)
        add("bow_scale", bowScale)
        //? if >=1.21 {
        add("attack", attackEnabled)
        add("attack_scale", attackScale)
        //?}
        add("scale", customScaleEnabled)
        add("scale_value", customScale)
        add("scale_smooth", smoothScale)
        add("third_person", showInThirdPerson)
        add("spectator", visibleInSpectator)
    }

    fun copyFrom(other: CrosshairProfile) {
        if (other === this) return
        for ((name, property) in shared) {
            other.shared[name]?.let { property.setAny(it.get()) }
        }
        revision++
        ModConfig.save()
    }

    private val shareTree: Tree = Tree.tree("${key}_share").also { tree ->
        for ((name, property) in shared) {
            tree.put(if (property === image) image.alias(name) { CrosshairPixels.fromBase64(it.orEmpty()) != null } else property.alias(name))
        }
    }

    fun export(): String = shareTree.toShareCode(SHARE_PREFIX)

    fun import(code: String): Boolean {
        val trimmed = code.trim()
        if (trimmed.startsWith(LUNAR_PREFIX)) return importLunar(trimmed)
        if (trimmed.startsWith(LEGACY_SHARE_PREFIX)) return importLegacy(trimmed)
        val checked = shareTree.applyShareCode(trimmed, SHARE_PREFIX) { it.id == "image" }
        if (checked !is ShareCodeResult.Success || "image" !in checked.applied) return false
        resetBlendMode()
        shareTree.applyShareCode(trimmed, SHARE_PREFIX)
        revision++
        ModConfig.save()
        return true
    }

    private fun resetBlendMode() = blendMode.set(BlendMode.INVERT.ordinal)

    private fun importLegacy(code: String): Boolean {
        val json = decodeShare(code) ?: return false
        val image = runCatching { json.get("image")?.asString }.getOrNull() ?: return false
        if (CrosshairPixels.fromBase64(image) == null) return false
        resetBlendMode()
        for ((name, property) in shared) {
            val element = json.get(name) ?: continue
            runCatching {
                when (property.get()) {
                    is Boolean -> element.asBoolean
                    is Int -> element.asInt
                    is Float -> element.asFloat
                    is String -> element.asString
                    is PolyColor -> element.asJsonArray.let { PolyColor(it[0].asInt, it[1].asBoolean, it[2].asFloat) }
                    else -> null
                }
            }.getOrNull()?.let(property::setAny)
        }
        revision++
        ModConfig.save()
        return true
    }

    private fun importLunar(code: String): Boolean {
        val pixels = CrosshairPixels.fromLunar(code) ?: return false
        val grid = GridSize.fitting(pixels.size)
        gridSize.set(grid.ordinal)
        write(pixels.resized(grid.cells, stretch = false), CrosshairCircles(grid.cells))
        ModConfig.save()
        return true
    }
}

internal const val BLEND_MODE_DESCRIPTION = "polycrosshair.config.blend-mode.description"

private const val SHARE_PREFIX = "PolyCrosshair2-"
private const val LEGACY_SHARE_PREFIX = "PolyCrosshair-"
private const val LUNAR_PREFIX = "LCCH-"

// a star-projected Property cannot take a value, and callers pass one of its own type
@Suppress("UNCHECKED_CAST")
private fun Property<*>.setAny(value: Any?) {
    (this as Property<Any?>).set(value)
}

private fun <T> Property<T>.alias(name: String, accept: (T?) -> Boolean = { true }): Property<T> {
    // the alias wraps this property, so its type and values are T
    @Suppress("UNCHECKED_CAST")
    val alias = Properties.functional({ get() as T }, { if (accept(it)) set(it) }, name, null, null, type as Class<T>)
    alias.addCallback(Predicate<T> { !accept(it) })
    return alias
}

// JsonParser.parseString needs Gson 2.8.6, newer than the Gson Minecraft 1.8.9 ships
@Suppress("DEPRECATION")
private fun decodeShare(code: String): JsonObject? = runCatching {
    val bytes = Base64.getDecoder().decode(code.trim().removePrefix(LEGACY_SHARE_PREFIX))
    val text = GZIPInputStream(bytes.inputStream()).use { String(it.readBytes(), Charsets.UTF_8) }
    JsonParser().parse(text).asJsonObject
}.getOrNull()
