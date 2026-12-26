// the editor is built on OneConfig's and design-ui's experimental UI APIs
@file:OptIn(ExperimentalOneConfigUiApi::class, ExperimentalDesignUiApi::class)

package org.polyfrost.crosshair.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.polyfrost.crosshair.config.Circle
import org.polyfrost.crosshair.config.CrosshairCircles
import org.polyfrost.crosshair.config.CrosshairPixels
import org.polyfrost.crosshair.config.CrosshairPreset
import org.polyfrost.crosshair.config.CrosshairProfile
import org.polyfrost.crosshair.config.CrosshairShape
import org.polyfrost.crosshair.config.Line
import org.polyfrost.crosshair.config.MirrorMode
import org.polyfrost.crosshair.config.ModConfig
import org.polyfrost.crosshair.config.ShapeType
import org.polyfrost.crosshair.config.VectorShape
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.Chip
import org.polyfrost.design.ui.components.ColorPickerPopup
import org.polyfrost.design.ui.components.ControlSize
import org.polyfrost.design.ui.components.ControlStyle
import org.polyfrost.design.ui.components.Icon
import org.polyfrost.design.ui.components.IconButton
import org.polyfrost.design.ui.components.MouseGesture
import org.polyfrost.design.ui.components.Placement
import org.polyfrost.design.ui.components.Shortcut
import org.polyfrost.design.ui.components.ShortcutGroup
import org.polyfrost.design.ui.components.ShortcutInput
import org.polyfrost.design.ui.components.ShortcutSheetPanel
import org.polyfrost.design.ui.components.Slider
import org.polyfrost.design.ui.components.StatusText
import org.polyfrost.design.ui.components.StatusTone
import org.polyfrost.design.ui.components.SurfaceKind
import org.polyfrost.design.ui.components.Switch
import org.polyfrost.design.ui.components.Text
import org.polyfrost.design.ui.components.TextButton
import org.polyfrost.design.ui.components.captureKeybinds
import org.polyfrost.design.ui.components.colorToHex
import org.polyfrost.design.ui.components.control
import org.polyfrost.design.ui.components.rememberColorPickerModel
import org.polyfrost.design.ui.components.rememberInteractionSource
import org.polyfrost.design.ui.components.rememberStatusMessage
import org.polyfrost.design.ui.components.themedSurface
import org.polyfrost.design.ui.components.transparencyCheckerboard
import org.polyfrost.oneconfig.api.ui.v1.config.collectAsState
import org.polyfrost.design.ui.theme.PolyTheme
import java.util.function.Predicate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private val CANVAS_SIZE = 304.dp
private val FAVORITE_SIZE = 96.dp
private val FAVORITE_GAP = 8.dp
private val PRESET_SIZE = 48.dp
private val PRESET_GAP = 6.dp

@Composable
internal fun CrosshairEditor(profile: CrosshairProfile, prop: Property<*>) {
    val theme = PolyTheme.current

    var reloads by remember(prop) { mutableIntStateOf(0) }
    val writing = remember(prop) { booleanArrayOf(false) }
    DisposableEffect(prop) {
        val gridListener = Predicate<Int> {
            reloads++
            false
        }
        val imageListener = Predicate<String> {
            if (!writing[0]) reloads++
            false
        }
        profile.gridSize.addCallback(gridListener)
        profile.image.addCallback(imageListener)
        profile.circles.addCallback(imageListener)
        onDispose {
            profile.gridSize.removeCallback(gridListener)
            profile.image.removeCallback(imageListener)
            profile.circles.removeCallback(imageListener)
        }
    }
    val cells = remember(reloads) { profile.grid.cells }

    val state = remember(prop, reloads) { EditorState(profile.pixels(), profile.circles()) }
    var version by remember(state) { mutableIntStateOf(0) }
    var mirror by remember(prop) { mutableStateOf(MirrorMode.NONE) }
    var tool by remember(prop) { mutableStateOf(Tool.PEN) }
    var thickness by remember(prop) { mutableFloatStateOf(1f) }
    var draft by remember(state) { mutableStateOf<VectorShape?>(null) }
    var guides by remember(prop) { mutableStateOf(true) }
    val pen = ModConfig.penColor.collectAsState().value ?: -0x1
    val favorites = remember(ModConfig.favorites.collectAsState().value) { ModConfig.favoriteList() }
    var helpOpen by remember(prop) { mutableStateOf(false) }
    var rawShape by remember(prop) { mutableStateOf(CrosshairShape()) }
    var generated by remember(state) { mutableStateOf<IntArray?>(null) }
    val shape = rawShape.fit(cells)
    val shaping = remember(state) { booleanArrayOf(false) }

    // LocalClipboard only has suspend functions, and the editor copies and pastes from click handlers
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val shareStatus = rememberStatusMessage(SHARE_STATUS_MILLIS)

    val interaction = rememberInteractionSource()
    val hovered by interaction.collectIsHoveredAsState()
    val focus = remember(prop) { FocusRequester() }
    var editorFocused by remember { mutableStateOf(false) }
    var canvasFocused by remember { mutableStateOf(false) }

    fun persist() {
        shaping[0] = false
        writing[0] = true
        try {
            profile.write(state.pixels, state.circles)
        } finally {
            writing[0] = false
        }
        ModConfig.save()
        if (hovered && !editorFocused) {
            val _ = runCatching { focus.requestFocus() }
        }
    }

    fun mutate(block: () -> Unit) {
        block()
        version++
    }

    fun replace(entry: String) {
        val stretch = profile.resizeStretch.get() == true
        val (image, circles) = splitFavorite(entry)
        mutate {
            state.snapshot()
            state.pixels.copyFrom(CrosshairPixels.load(image, cells, stretch))
            state.circles.list.clear()
            state.circles.list.addAll(CrosshairCircles.load(circles, cells, stretch).list)
        }
        persist()
    }

    fun generate(next: CrosshairShape, commit: Boolean, overwrite: Boolean = false) {
        rawShape = next
        val untouched = state.circles.isEmpty() && state.pixels.argb.contentEquals(generated)
        if (!overwrite && !untouched && !state.isEmpty()) return
        if (!shaping[0]) {
            state.snapshot()
            shaping[0] = true
        }
        mutate {
            state.pixels.copyFrom(next.fit(cells).render(cells, pen))
            state.circles.list.clear()
        }
        generated = state.pixels.argb.copyOf()
        if (commit) persist()
    }

    val focusManager = LocalFocusManager.current
    LaunchedEffect(hovered) {
        if (hovered) {
            val _ = runCatching { focus.requestFocus() }
        } else if (canvasFocused) {
            focusManager.clearFocus()
        }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .hoverable(interaction)
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                when (event.key) {
                    Key.Escape -> helpOpen.also { helpOpen = false }

                    Key.Delete -> {
                        mutate {
                            state.snapshot()
                            state.clear()
                        }
                        persist()
                        true
                    }

                    Key.S -> {
                        guides = !guides
                        true
                    }

                    Key.Z -> {
                        if (state.undo()) {
                            version++
                            persist()
                        }
                        true
                    }

                    Key.Y -> {
                        if (state.redo()) {
                            version++
                            persist()
                        }
                        true
                    }

                    Key.W -> {
                        mirror = mirror.next()
                        true
                    }

                    Key.C -> {
                        tool = tool.next()
                        true
                    }

                    else -> false
                }
            }
            .onFocusChanged { editorFocused = it.hasFocus }
            .captureKeybinds()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier
                    .size(CANVAS_SIZE)
                    .clip(theme.backgroundShape)
                    .border(1.dp, theme.borderColor, theme.backgroundShape)
                    .pointerHoverIcon(PointerIcon.Crosshair)
                    .onFocusChanged { canvasFocused = it.isFocused }
                    .focusRequester(focus)
                    .focusTarget()
                    .pointerInput(state, mirror, pen, tool, thickness) {
                        awaitEachGesture {
                            val cell = size.width / cells.toFloat()
                            var origin: Pair<Int, Int>? = null
                            var painted = false

                            fun paint(position: Offset, erase: Boolean, lockAxis: Boolean) {
                                var x = (position.x / cell).toInt()
                                var y = (position.y / cell).toInt()
                                val start = origin
                                if (lockAxis && start != null) {
                                    if (abs(x - start.first) >= abs(y - start.second)) y = start.second else x = start.first
                                }
                                if (x !in 0 until cells || y !in 0 until cells) return
                                if (origin == null) origin = x to y
                                if (!painted) {
                                    state.snapshot()
                                    painted = true
                                }
                                state.paint(x, y, if (erase) 0 else pen, mirror)
                            }

                            var press: PointerEvent
                            do {
                                press = awaitPointerEvent()
                            } while (press.type != PointerEventType.Press)
                            val down = press.changes.first()
                            val erasing = press.buttons.isSecondaryPressed

                            if (tool != Tool.PEN) {
                                down.consume()
                                val x = down.position.x / cell
                                val y = down.position.y / cell
                                if (erasing) {
                                    val hit = state.circles.list.lastOrNull { it.distanceTo(x, y) <= it.thickness / 2f + 0.5f }
                                    if (hit != null) {
                                        mutate {
                                            state.snapshot()
                                            removeMirrored(state.circles.list, hit, mirror, cells)
                                        }
                                        persist()
                                    }
                                    do {
                                        val event = awaitPointerEvent()
                                        event.changes.forEach { it.consume() }
                                    } while (event.changes.any { it.pressed })
                                    return@awaitEachGesture
                                }
                                val cx = (x * 2f).roundToInt() / 2f
                                val cy = (y * 2f).roundToInt() / 2f
                                do {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.first()
                                    if (change.pressed) {
                                        var dx = change.position.x / cell - cx
                                        var dy = change.position.y / cell - cy
                                        draft = if (tool == Tool.CIRCLE) {
                                            Circle(cx, cy, sqrt(dx * dx + dy * dy), thickness, pen)
                                        } else {
                                            if (event.keyboardModifiers.isShiftPressed) {
                                                val angle = (atan2(dy, dx) / SNAP_ANGLE).roundToInt() * SNAP_ANGLE
                                                val length = sqrt(dx * dx + dy * dy)
                                                dx = cos(angle) * length
                                                dy = sin(angle) * length
                                            }
                                            Line(cx, cy, ((cx + dx) * 2f).roundToInt() / 2f, ((cy + dy) * 2f).roundToInt() / 2f, thickness, pen)
                                        }
                                        change.consume()
                                    }
                                } while (event.changes.any { it.pressed })
                                val made = draft
                                draft = null
                                val big = when (made) {
                                    is Circle -> made.radius >= MIN_SHAPE_SIZE
                                    is Line -> made.length >= MIN_SHAPE_SIZE
                                    null -> false
                                }
                                if (made != null && big) {
                                    mutate {
                                        state.snapshot()
                                        state.circles.list.addAll(mirrorShape(made, mirror, cells))
                                    }
                                    persist()
                                }
                                return@awaitEachGesture
                            }

                            mutate { paint(down.position, erasing, lockAxis = false) }
                            down.consume()

                            do {
                                val event = awaitPointerEvent()
                                val shift = event.keyboardModifiers.isShiftPressed
                                val erase = erasing || event.buttons.isSecondaryPressed
                                mutate {
                                    event.changes.forEach { change ->
                                        if (change.pressed) {
                                            paint(change.position, erase, shift)
                                            change.consume()
                                        }
                                    }
                                }
                            } while (event.changes.any { it.pressed })

                            if (painted) persist()
                        }
                    }
            ) {
                val guideColor = PolyTheme.accent.copy(alpha = 0.35f)
                val gridColor = theme.borderColor.copy(alpha = 0.25f)

                Canvas(Modifier.size(CANVAS_SIZE).transparencyCheckerboard(CANVAS_SIZE / cells)) {
                    version
                    val cell = this.size.width / cells

                    for (y in 0 until cells) {
                        for (x in 0 until cells) {
                            val argb = state.pixels[x, y]
                            if (argb ushr 24 != 0) {
                                drawRect(Color(argb), Offset(x * cell, y * cell), Size(cell, cell))
                            }
                        }
                    }

                    drawShapes(state.circles.list, cell)
                    draft?.let { drawShapes(mirrorShape(it, mirror, cells), cell) }

                    if (cells <= 32) {
                        for (i in 1 until cells) {
                            val at = i * cell
                            drawLine(gridColor, Offset(at, 0f), Offset(at, this.size.height), 1f)
                            drawLine(gridColor, Offset(0f, at), Offset(this.size.width, at), 1f)
                        }
                    }

                    if (guides) {
                        val mid = this.size.width / 2f
                        drawLine(guideColor, Offset(mid, 0f), Offset(mid, this.size.height), 1.5f)
                        drawLine(guideColor, Offset(0f, mid), Offset(this.size.width, mid), 1.5f)
                        drawLine(guideColor, Offset.Zero, Offset(this.size.width, this.size.height), 1f)
                        drawLine(guideColor, Offset(this.size.width, 0f), Offset(0f, this.size.height), 1f)
                    }
                }

                if (helpOpen) {
                    ShortcutSheetPanel(SHORTCUTS, Modifier.align(Alignment.BottomStart).padding(8.dp))
                }
            }

            Column(Modifier.width(IntrinsicSize.Max).height(CANVAS_SIZE), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EditorButton("Undo", onClick = {
                    if (state.undo()) {
                        version++
                        persist()
                    }
                }, enabled = state.canUndo)
                EditorButton("Redo", onClick = {
                    if (state.redo()) {
                        version++
                        persist()
                    }
                }, enabled = state.canRedo)
                EditorButton("Clear", onClick = {
                    mutate {
                        state.snapshot()
                        state.clear()
                    }
                    persist()
                })
                EditorButton("Reset", onClick = { replace(profile.defaultImage) })
                PenColor()
                EditorButton("Save", onClick = {
                    val current = favoriteOf(state.pixels, state.circles)
                    when {
                        state.isEmpty() -> shareStatus.show(EMPTY, StatusTone.Danger)

                        current in favorites -> shareStatus.show(ALREADY_SAVED, StatusTone.Info)

                        else -> {
                            ModConfig.setFavorites(favorites + current)
                            shareStatus.show(SAVED, StatusTone.Success)
                        }
                    }
                })
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EditorButton("Copy", onClick = {
                        clipboard.setText(AnnotatedString(profile.export()))
                        shareStatus.show(COPIED, StatusTone.Success)
                    }, Modifier.weight(1f))
                    EditorButton("Paste", onClick = {
                        val code = clipboard.getText()?.text
                        if (code != null && profile.import(code)) shareStatus.clear() else shareStatus.show(INVALID, StatusTone.Danger)
                    }, Modifier.weight(1f))
                }
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        "info",
                        contentDescription = "Keyboard shortcuts",
                        onClick = { helpOpen = !helpOpen },
                        size = ControlSize.Compact,
                        selected = helpOpen,
                    )
                    StatusText(shareStatus, Modifier.weight(1f))
                }
            }

            BoxWithConstraints(Modifier.weight(1f)) {
                val perRow = ((maxWidth + FAVORITE_GAP) / (FAVORITE_SIZE + FAVORITE_GAP)).toInt().coerceAtLeast(1)
                Column(verticalArrangement = Arrangement.spacedBy(FAVORITE_GAP)) {
                    if (favorites.isEmpty()) {
                        Text("Saved crosshairs show up here.", modifier = Modifier, color = theme.textColorSecondary, style = PolyTheme.typography.body.copy(fontSize = 12.sp))
                    }
                    favorites.chunked(perRow).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(FAVORITE_GAP)) {
                            row.forEach { favorite ->
                                key(favorite) {
                                    Favorite(
                                        favorite,
                                        onLoad = { replace(favorite) },
                                        onRemove = { ModConfig.setFavorites(favorites - favorite) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Generator", modifier = Modifier, color = theme.textColorSecondary, style = PolyTheme.typography.body.copy(fontSize = 12.sp))
                ShapeType.entries.forEach { type ->
                    Chip(type.label, selected = shape.type == type, onClick = { generate(rawShape.copy(type = type), commit = true) })
                }
                Spacer(Modifier.width(12.dp))
                Text("Center dot", modifier = Modifier, color = theme.textColorSecondary, style = PolyTheme.typography.body.copy(fontSize = 12.sp))
                Switch(shape.centerDot, { generate(rawShape.copy(centerDot = it), commit = true) }, label = "Center dot")
                Spacer(Modifier.width(12.dp))
                TextButton("Generate", { generate(rawShape, commit = true, overwrite = true) }, style = ControlStyle.Primary, size = ControlSize.Compact)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val reach = shape.reach(cells)
                val done = { if (shaping[0]) persist() }
                ShapeSlider("Width", shape.width, 0..reach, { generate(rawShape.copy(width = it), commit = false) }, done, Modifier.weight(1f))
                ShapeSlider("Height", shape.height, 0..reach, { generate(rawShape.copy(height = it), commit = false) }, done, Modifier.weight(1f), shape.type.usesHeight)
                ShapeSlider("Gap", shape.gap, 0..shape.maxGap(cells), { generate(rawShape.copy(gap = it), commit = false) }, done, Modifier.weight(1f), shape.type.usesGap)
                ShapeSlider("Thickness", shape.thickness, 1..shape.maxThickness(cells), { generate(rawShape.copy(thickness = it), commit = false) }, done, Modifier.weight(1f), shape.type != ShapeType.DOT || shape.centerDot)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Tool", modifier = Modifier, color = theme.textColorSecondary, style = PolyTheme.typography.body.copy(fontSize = 12.sp))
            Tool.entries.forEach { entry ->
                Chip(entry.label, selected = tool == entry, onClick = { tool = entry })
            }
            if (tool != Tool.PEN) {
                Spacer(Modifier.width(12.dp))
                Text("Thickness", modifier = Modifier, color = theme.textColorSecondary, style = PolyTheme.typography.body.copy(fontSize = 12.sp))
                SHAPE_THICKNESSES.forEach { value ->
                    val label = if (value % 1f == 0f) value.toInt().toString() else value.toString()
                    Chip(label, selected = thickness == value, onClick = { thickness = value })
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Mirror", modifier = Modifier, color = theme.textColorSecondary, style = PolyTheme.typography.body.copy(fontSize = 12.sp))
            MirrorMode.entries.forEach { mode ->
                Chip(mode.label, selected = mirror == mode, onClick = { mirror = mode })
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Presets", modifier = Modifier, color = theme.textColorSecondary, style = PolyTheme.typography.body.copy(fontSize = 12.sp))
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val perRow = ((maxWidth + PRESET_GAP) / (PRESET_SIZE + PRESET_GAP)).toInt().coerceAtLeast(1)
                Column(verticalArrangement = Arrangement.spacedBy(PRESET_GAP)) {
                    CrosshairPreset.entries.filter { it.fits(cells) }.chunked(perRow).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(PRESET_GAP)) {
                            row.forEach { preset -> Preset(preset, cells) { replace(preset.pixels(cells).toBase64()) } }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Favorite(entry: String, onLoad: () -> Unit, onRemove: () -> Unit) {
    val theme = PolyTheme.current
    val parts = remember(entry) { splitFavorite(entry) }
    val pixels = remember(entry) { CrosshairPixels.fromBase64(parts.first) } ?: return
    val circles = remember(entry) { CrosshairCircles.decode(parts.second) }
    val interaction = rememberInteractionSource()
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        Modifier
            .size(FAVORITE_SIZE)
            .clip(theme.backgroundShape)
            .background(theme.componentBackground, theme.backgroundShape)
            .border(1.dp, if (hovered) PolyTheme.accent else theme.borderColor, theme.backgroundShape)
            .control("Load crosshair", onLoad, shape = theme.backgroundShape, indication = false, interactionSource = interaction)
    ) {
        Canvas(Modifier.fillMaxSize().padding(14.dp)) {
            drawPixels(pixels)
            circles?.let { drawShapes(it.list, size.width / it.size) }
        }
        IconButton(
            "trash",
            contentDescription = "Remove",
            onClick = onRemove,
            modifier = Modifier.align(Alignment.TopEnd).padding(2.dp),
            size = ControlSize.Compact,
            danger = true,
        )
    }
}

@Composable
private fun Preset(preset: CrosshairPreset, cells: Int, onLoad: () -> Unit) {
    val theme = PolyTheme.current
    val pixels = remember(preset, cells) { preset.pixels(cells) }
    val interaction = rememberInteractionSource()
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        Modifier
            .size(PRESET_SIZE)
            .clip(theme.backgroundShape)
            .background(theme.componentBackground, theme.backgroundShape)
            .border(1.dp, if (hovered) PolyTheme.accent else theme.borderColor, theme.backgroundShape)
            .control(preset.label, onLoad, shape = theme.backgroundShape, indication = false, interactionSource = interaction)
    ) {
        Canvas(Modifier.fillMaxSize().padding(4.dp)) { drawPixels(pixels) }
    }
}

@Composable
private fun ShapeSlider(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit, onDone: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Slider(
        value.toFloat(),
        {
            val next = it.roundToInt()
            if (next != value) onChange(next)
        },
        modifier,
        range = range.first.toFloat()..range.last.toFloat(),
        step = 1f,
        enabled = enabled,
        label = label,
        valueText = { it.roundToInt().toString() },
        onValueChangeFinished = onDone,
    )
}

private fun DrawScope.drawPixels(pixels: CrosshairPixels) {
    val cell = size.width / pixels.size
    for (y in 0 until pixels.size) {
        for (x in 0 until pixels.size) {
            val argb = pixels[x, y]
            if (argb ushr 24 != 0) drawRect(Color(argb), Offset(x * cell, y * cell), Size(cell, cell))
        }
    }
}

private val LEFT_CLICK = ShortcutInput.Mouse(MouseGesture.Click, "Left click")
private val RIGHT_CLICK = ShortcutInput.Mouse(MouseGesture.Click, "Right click")
private val DRAG = ShortcutInput.Mouse(MouseGesture.Drag, "Drag")
private val SHIFT = ShortcutInput.Key("Shift")
private val HOLD = ShortcutInput.Label("hold")

private val SHORTCUTS = listOf(
    ShortcutGroup(
        null,
        listOf(
            Shortcut("Draw a pixel", listOf(LEFT_CLICK)),
            Shortcut("Erase a pixel", listOf(RIGHT_CLICK)),
            Shortcut("Clear the canvas", "Delete"),
            Shortcut("Toggle guides", "S"),
            Shortcut("Lock to one direction", listOf(SHIFT, HOLD)),
            Shortcut("Undo", "Z"),
            Shortcut("Redo", "Y"),
            Shortcut("Cycle mirror mode", "W"),
            Shortcut("Cycle tools", "C"),
            Shortcut("Draw a circle from its center", listOf(ShortcutInput.Label("Circle"), DRAG)),
            Shortcut("Draw a line", listOf(ShortcutInput.Label("Line"), DRAG)),
            Shortcut("Snap to 45°", listOf(ShortcutInput.Label("Line"), SHIFT, HOLD)),
            Shortcut("Remove a shape", listOf(ShortcutInput.Label("Circle/Line"), RIGHT_CLICK)),
        ),
    ),
)

private enum class Tool(val label: String) {
    PEN("Pen"),
    CIRCLE("Circle"),
    LINE("Line");

    fun next(): Tool = entries[(ordinal + 1) % entries.size]
}

private val SHAPE_THICKNESSES = listOf(0.5f, 1f, 1.5f, 2f, 3f)
private const val MIN_SHAPE_SIZE = 0.25f
private const val SNAP_ANGLE = (PI / 4).toFloat()
private const val FAVORITE_CIRCLES = "|"
private const val SHARE_STATUS_MILLIS = 1500L
private const val COPIED = "Copied!"
private const val INVALID = "Invalid code"
private const val SAVED = "Saved!"
private const val ALREADY_SAVED = "Already saved"
private const val EMPTY = "Nothing to save"

private fun favoriteOf(pixels: CrosshairPixels, circles: CrosshairCircles): String {
    val base64 = pixels.toBase64()
    return if (circles.isEmpty()) base64 else base64 + FAVORITE_CIRCLES + circles.encode()
}

private fun splitFavorite(entry: String): Pair<String, String> =
    entry.substringBefore(FAVORITE_CIRCLES) to entry.substringAfter(FAVORITE_CIRCLES, "")

private fun DrawScope.drawShapes(shapes: List<VectorShape>, cell: Float) {
    shapes.forEach {
        when (it) {
            is Circle -> drawCircle(Color(it.color), it.radius * cell, Offset(it.x * cell, it.y * cell), style = Stroke(it.thickness * cell))
            is Line -> drawLine(Color(it.color), Offset(it.x1 * cell, it.y1 * cell), Offset(it.x2 * cell, it.y2 * cell), it.thickness * cell)
        }
    }
}

// OneConfig's ColorOption wraps its content and takes no modifier, so this rebuilds it at full width around the same picker popup.
@Composable
private fun PenColor() {
    val theme = PolyTheme.current
    val color = Color(ModConfig.penColor.collectAsState().value ?: -0x1)
    val model = rememberColorPickerModel(color, hasAlpha = true)
    var expanded by remember { mutableStateOf(false) }
    val content by animateColorAsState(if (color.luminance() > 0.6f) Color.Black else Color.White)
    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .control("Pen color", { expanded = !expanded }, shape = theme.shapes.field, indication = false)
                .themedSurface(SurfaceKind.Field, shape = theme.shapes.field)
                .background(color, theme.shapes.field)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon("paintbrush", null, modifier = Modifier.size(14.dp), tint = content)
            Text("#${colorToHex(color)}", modifier = Modifier, color = content, style = PolyTheme.typography.body.copy(fontSize = 13.sp))
        }
        if (expanded) {
            ColorPickerPopup(
                model,
                { ModConfig.penColor.set(it.toArgb()) },
                { expanded = false },
                placement = Placement.BelowEnd,
            )
        }
    }
}

@Composable
private fun EditorButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    TextButton(
        text,
        onClick,
        modifier,
        style = ControlStyle.Primary,
        size = ControlSize.Compact,
        enabled = enabled,
        fillWidth = true,
    )
}
