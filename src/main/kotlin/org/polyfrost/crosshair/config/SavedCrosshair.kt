package org.polyfrost.crosshair.config

/** One entry of the saved list. [settings] is null for entries saved before they were stored. */
internal data class SavedCrosshair(val image: String, val circles: String = "", val settings: SavedSettings? = null) {

    fun encode(): String = when {
        settings != null -> listOf(image, circles, settings.encode()).joinToString(SEPARATOR)
        circles.isNotEmpty() -> image + SEPARATOR + circles
        else -> image
    }

    /** Adds this to [entries], in place of the same drawing saved without settings if there is one. */
    fun addTo(entries: List<String>): List<String> {
        val encoded = encode()
        if (encoded in entries) return entries
        val plain = entries.indexOf(copy(settings = null).encode())
        return if (plain < 0) entries + encoded else entries.toMutableList().also { it[plain] = encoded }
    }

    companion object {
        private const val SEPARATOR = "|"

        fun decode(entry: String): SavedCrosshair {
            val parts = entry.split(SEPARATOR, limit = 3)
            return SavedCrosshair(parts[0], parts.getOrElse(1) { "" }, parts.getOrNull(2)?.let(SavedSettings::decode))
        }
    }
}
