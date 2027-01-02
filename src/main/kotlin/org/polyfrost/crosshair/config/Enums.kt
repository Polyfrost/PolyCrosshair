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

        fun exactly(cells: Int): GridSize? = entries.firstOrNull { it.cells == cells }

        fun fitting(cells: Int): GridSize = entries.firstOrNull { it.cells >= cells } ?: THREE
    }
}

enum class MirrorMode(val label: String) {
    NONE("None"),
    HORIZONTAL("Horizontal"),
    VERTICAL("Vertical"),
    QUADRANT("Quadrant");

    fun next(): MirrorMode = entries[(ordinal + 1) % entries.size]

    companion object {
        val LABELS: Array<String> = entries.map { it.label }.toTypedArray()

        fun of(ordinal: Int): MirrorMode = entries.getOrElse(ordinal) { NONE }
    }
}

enum class DebugDisplayMode(val label: String) {
    NEVER("Never"),
    OVERLAY("Overlay"),
    ALWAYS("Always");

    companion object {
        val LABELS: Array<String> = entries.map { it.label }.toTypedArray()

        fun of(ordinal: Int): DebugDisplayMode = entries.getOrElse(ordinal) { OVERLAY }
    }
}

enum class BlendMode(val label: String) {
    INVERT("Invert"),
    ADDITIVE("Additive"),
    MULTIPLY("Multiply"),
    SCREEN("Screen"),
    SUBTRACT("Subtract"),
    DARKEN("Darken"),
    LIGHTEN("Lighten");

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
