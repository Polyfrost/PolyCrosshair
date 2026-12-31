package org.polyfrost.crosshair.config

import org.polyfrost.oneconfig.api.config.v1.Property

enum class GridSize(val cells: Int, val label: String) {
    HALF(7, "0.5x"),
    ONE(15, "1x"),
    TWO(31, "2x"),
    THREE(63, "3x");

    companion object {
        val LABELS: Array<String> = entries.map { it.label }.toTypedArray()

        val MAX: Int = entries.maxOf { it.cells }

        fun of(ordinal: Int): GridSize = entries.getOrElse(ordinal) { TWO }

        fun fitting(cells: Int): GridSize = entries.firstOrNull { it.cells >= cells } ?: THREE
    }
}

enum class MirrorMode(val label: String) {
    NONE("polycrosshair.config.mirror-mode.option.none"),
    HORIZONTAL("polycrosshair.config.mirror-mode.option.horizontal"),
    VERTICAL("polycrosshair.config.mirror-mode.option.vertical"),
    QUADRANT("polycrosshair.config.mirror-mode.option.quadrant");

    fun next(): MirrorMode = entries[(ordinal + 1) % entries.size]

    companion object {
        val LABELS: Array<String> = entries.map { it.label }.toTypedArray()

        fun of(ordinal: Int): MirrorMode = entries.getOrElse(ordinal) { NONE }
    }
}

enum class DebugDisplayMode(val label: String) {
    NEVER("polycrosshair.config.debug-display-mode.option.never"),
    OVERLAY("polycrosshair.config.debug-display-mode.option.overlay"),
    ALWAYS("polycrosshair.config.debug-display-mode.option.always");

    companion object {
        val LABELS: Array<String> = entries.map { it.label }.toTypedArray()

        fun of(ordinal: Int): DebugDisplayMode = entries.getOrElse(ordinal) { OVERLAY }
    }
}

enum class BlendMode(val label: String) {
    INVERT("polycrosshair.config.blend-mode.option.invert"),
    ADDITIVE("polycrosshair.config.blend-mode.option.additive"),
    MULTIPLY("polycrosshair.config.blend-mode.option.multiply"),
    SCREEN("polycrosshair.config.blend-mode.option.screen"),
    SUBTRACT("polycrosshair.config.blend-mode.option.subtract"),
    DARKEN("polycrosshair.config.blend-mode.option.darken"),
    LIGHTEN("polycrosshair.config.blend-mode.option.lighten");

    companion object {
        val LABELS: List<String> = entries.map { it.label }

        fun of(ordinal: Int): BlendMode = entries.getOrElse(ordinal) { INVERT }

        fun active(enabled: Property<Boolean>, mode: Property<Int>): BlendMode? =
            if (enabled.get() == true) of(mode.get() ?: 0) else null
    }
}

enum class TargetKind {
    NORMAL,
    FRIENDLY,
    ENEMY,
}
