package com.aistudio.chartmaster.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Reusable pinch-to-zoom and bounded pan container for inspecting detailed chart annotations.
 * Yields single-finger vertical scroll cleanly to parent lists when at 1x scale,
 * and engages smooth 2-axis panning when zoomed in or using two-finger pinch gestures.
 */
@Composable
fun ZoomPanContainer(
    resetKey: Any,
    modifier: Modifier = Modifier,
    minScale: Float = 1f,
    maxScale: Float = 4.5f,
    doubleTapScale: Float = 2.4f,
    showControls: Boolean = true,
    labelHint: String? = null,
    onOpenFullscreen: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    var targetScale by remember(resetKey) { mutableFloatStateOf(1f) }
    var offset by remember(resetKey) { mutableStateOf(Offset.Zero) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    val smoothScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(stiffness = 500f),
        label = "zoom_scale"
    )

    fun clampOffset(raw: Offset, scale: Float): Offset {
        if (scale <= 1.02f || boxSize.width == 0 || boxSize.height == 0) return Offset.Zero
        val maxX = boxSize.width * (scale - 1f) / 2f
        val maxY = boxSize.height * (scale - 1f) / 2f
        return Offset(
            x = raw.x.coerceIn(-maxX, maxX),
            y = raw.y.coerceIn(-maxY, maxY)
        )
    }

    fun updateScale(next: Float) {
        val clamped = next.coerceIn(minScale, maxScale)
        targetScale = clamped
        offset = clampOffset(offset, clamped)
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { boxSize = it }
            .pointerInput(resetKey, maxScale) {
                detectTapGestures(
                    onDoubleTap = {
                        if (targetScale > 1.15f) {
                            updateScale(1f)
                        } else {
                            updateScale(doubleTapScale.coerceAtMost(maxScale))
                        }
                    }
                )
            }
            .pointerInput(resetKey, maxScale) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pointerCount = event.changes.count { it.pressed }
                        val zoomChange = event.calculateZoom()
                        val panChange = event.calculatePan()

                        val shouldTransform = pointerCount >= 2 || targetScale > 1.02f
                        if (shouldTransform && (abs(zoomChange - 1f) > 0.005f || panChange != Offset.Zero)) {
                            val newScale = (targetScale * zoomChange).coerceIn(minScale, maxScale)
                            targetScale = newScale
                            offset = clampOffset(offset + panChange, newScale)
                            event.changes.forEach { change ->
                                if (change.positionChanged()) change.consume()
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = smoothScale,
                    scaleY = smoothScale,
                    translationX = offset.x,
                    translationY = offset.y
                ),
            contentAlignment = Alignment.Center,
            content = content
        )

        if (labelHint != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp),
                shape = RoundedCornerShape(6.dp),
                color = Color(0xCC0B0E14)
            ) {
                Text(
                    text = if (targetScale > 1.04f) "${"%.1f".format(targetScale)}x • Drag to pan" else labelHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        if (onOpenFullscreen != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .testTag("open_fullscreen_button"),
                shape = CircleShape,
                color = Color(0xCC0B0E14)
            ) {
                IconButton(onClick = onOpenFullscreen) {
                    Icon(
                        imageVector = Icons.Filled.Fullscreen,
                        contentDescription = "Open fullscreen chart viewer",
                        tint = Color.White
                    )
                }
            }
        }

        if (showControls) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xCC0B0E14)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clickable(enabled = targetScale > minScale + 0.02f) {
                                updateScale(targetScale - 0.6f)
                            }
                            .testTag("zoom_out_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = "Zoom out",
                            tint = if (targetScale > minScale + 0.02f) Color.White else Color.White.copy(alpha = 0.35f),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text(
                        text = "${"%.1f".format(targetScale)}x",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(enabled = targetScale > 1.02f) { updateScale(1f) }
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .testTag("zoom_reset_readout")
                    )

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clickable(enabled = targetScale < maxScale - 0.02f) {
                                updateScale(targetScale + 0.6f)
                            }
                            .testTag("zoom_in_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Zoom in",
                            tint = if (targetScale < maxScale - 0.02f) Color.White else Color.White.copy(alpha = 0.35f),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    if (targetScale > 1.04f) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clickable { updateScale(1f) }
                                .testTag("zoom_reset_icon"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RestartAlt,
                                contentDescription = "Reset zoom and pan",
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
