package org.polyfrost.crosshair.test

import androidx.compose.runtime.mutableStateOf
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.polyfrost.crosshair.config.CrosshairCircles
import org.polyfrost.crosshair.config.CrosshairPixels
import org.polyfrost.crosshair.config.CrosshairShape
import org.polyfrost.crosshair.config.MirrorMode
import org.polyfrost.crosshair.ui.EditorState

class EditorStateTest {

    @Test
    fun `undo and redo restore the generator with the canvas`() {
        val first = CrosshairShape(width = 3)
        val second = CrosshairShape(width = 4)
        val state = EditorState(CrosshairPixels(15), CrosshairCircles.load("", 15, false), mutableStateOf(first))

        fun generate(shape: CrosshairShape) {
            state.snapshot()
            state.pixels.copyFrom(shape.render(15, -1))
            state.shape = shape
            state.generated = true
        }

        generate(first)
        generate(second)
        state.snapshot()
        state.paint(0, 0, -1, MirrorMode.NONE)
        assertFalse(state.generated)

        state.undo()
        assertEquals(second, state.shape)
        assertTrue(state.generated)

        state.undo()
        assertEquals(first, state.shape)
        assertTrue(state.generated)

        state.redo()
        assertEquals(second, state.shape)
        assertTrue(state.generated)

        state.redo()
        assertFalse(state.generated)
    }
}
