package org.polyfrost.crosshair.render

import kotlin.math.max
import kotlin.math.min

internal class GradientFade {
    private var shown = 0f
    private var last = 0L

    fun alpha(on: Boolean, now: Long): Int {
        val step = min((now - last) / FADE_NANOS, 0.1f)
        last = now
        shown = if (on) min(shown + step, 1f) else max(shown - step, 0f)
        return (shown * 255).toInt()
    }

    private companion object {
        const val FADE_NANOS = 0.25e9f
    }
}
