package org.polyfrost.crosshair.config

import kotlin.math.abs
import kotlin.math.sqrt

enum class ShapeType(val label: String, val usesHeight: Boolean, val usesGap: Boolean) {
    CROSS("Cross", true, true),
    T("T", true, true),
    X("X", false, true),
    CIRCLE("Circle", false, false),
    SQUARE("Square", true, false),
    DIAMOND("Diamond", false, false),
    DOT("Dot", false, false),
}

data class CrosshairShape(
    val type: ShapeType = ShapeType.CROSS,
    val width: Int = 5,
    val height: Int = 5,
    val gap: Int = 2,
    val thickness: Int = 1,
    val centerDot: Boolean = false,
) {
    fun fit(cells: Int): CrosshairShape {
        val reach = reach(cells)
        return copy(width = width.coerceAtMost(reach), height = height.coerceAtMost(reach), gap = gap.coerceAtMost(maxGap(cells)), thickness = thickness.coerceAtMost(maxThickness(cells)))
    }

    fun maxThickness(cells: Int): Int = (cells / 4).coerceAtLeast(1)

    fun maxGap(cells: Int): Int {
        val sideways = if (type == ShapeType.X) thickness.coerceAtMost(maxThickness(cells)) / 2 else 0
        return cells / 2 - sideways - 1
    }

    fun reach(cells: Int): Int {
        val maxGap = maxGap(cells)
        return maxGap + 1 - if (type.usesGap) gap.coerceAtMost(maxGap) else 0
    }

    fun render(cells: Int, color: Int): CrosshairPixels {
        val out = CrosshairPixels(cells)
        val c = cells / 2
        val band = -((thickness - 1) / 2)..thickness / 2

        fun plot(dx: Int, dy: Int) = out.set(c + dx, c + dy, color)

        fun arm(length: Int, dirX: Int, dirY: Int) {
            for (d in gap + 1..gap + length) {
                for (o in band) plot(dirX * d + abs(dirY) * o, dirY * d + abs(dirX) * o)
            }
        }

        when (type) {
            ShapeType.CROSS, ShapeType.T -> {
                arm(width, -1, 0)
                arm(width, 1, 0)
                arm(height, 0, 1)
                if (type == ShapeType.CROSS) arm(height, 0, -1)
                if (gap == 0) for (x in band) for (y in band) plot(x, y)
            }

            ShapeType.X -> {
                for (d in gap + 1..gap + width) {
                    for (o in band) {
                        for ((sx, sy) in DIAGONALS) plot(sx * d + o, sy * d)
                    }
                }
                if (gap == 0) for (o in band) plot(o, 0)
            }

            ShapeType.CIRCLE -> {
                val outer = width + 0.5f
                val inner = outer - thickness
                for (dy in -width..width) {
                    for (dx in -width..width) {
                        val r = sqrt((dx * dx + dy * dy).toFloat())
                        if (r < outer && r >= inner) plot(dx, dy)
                    }
                }
            }

            ShapeType.SQUARE -> {
                for (dy in -height..height) {
                    for (dx in -width..width) {
                        if (abs(dx) > width - thickness || abs(dy) > height - thickness) plot(dx, dy)
                    }
                }
            }

            ShapeType.DIAMOND -> {
                for (dy in -width..width) {
                    for (dx in -width..width) {
                        if (abs(dx) + abs(dy) in width - thickness + 1..width) plot(dx, dy)
                    }
                }
            }

            ShapeType.DOT -> {
                for (dy in -width..width) {
                    for (dx in -width..width) {
                        if (dx * dx + dy * dy <= width * width + width) plot(dx, dy)
                    }
                }
            }
        }

        if (centerDot) for (x in band) for (y in band) plot(x, y)
        return out
    }

    private companion object {
        val DIAGONALS = listOf(-1 to -1, 1 to -1, -1 to 1, 1 to 1)
    }
}
