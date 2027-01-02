package org.polyfrost.crosshair.config

import kotlin.math.roundToInt

/** The settings a saved crosshair restores. With [guiRelative], [scale] is a multiple of the game's GUI scale. */
internal data class SavedSettings(
    val customScale: Boolean,
    val scale: Float,
    val smooth: Boolean,
    val center: Boolean,
    val guiRelative: Boolean = false,
) {

    fun resolved(guiScale: Double): SavedSettings {
        if (!guiRelative) return this
        val steps = (scale * guiScale / CUSTOM_SCALE_STEP).roundToInt()
        return copy(scale = (steps * CUSTOM_SCALE_STEP).coerceIn(CUSTOM_SCALE_MIN, CUSTOM_SCALE_MAX), guiRelative = false)
    }

    fun encode(): String = listOf(flag(customScale), if (guiRelative) "$RELATIVE$scale" else "$scale", flag(smooth), flag(center)).joinToString(":")

    companion object {
        private const val RELATIVE = "x"
        private const val FIELDS = 4

        fun decode(encoded: String): SavedSettings? {
            val fields = encoded.split(":")
            if (fields.size < FIELDS) return null
            val scale = fields[1].removePrefix(RELATIVE).toFloatOrNull()?.takeIf { it > 0f && it <= Float.MAX_VALUE } ?: return null
            return SavedSettings(fields[0] == "1", scale, fields[2] == "1", fields[3] == "1", guiRelative = fields[1].startsWith(RELATIVE))
        }

        private fun flag(value: Boolean) = if (value) "1" else "0"
    }
}
