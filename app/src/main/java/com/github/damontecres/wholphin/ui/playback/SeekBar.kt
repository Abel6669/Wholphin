package com.github.damontecres.wholphin.ui.playback

/*
 * Modified from https://github.com/android/tv-samples
 *
 * Copyright 2023 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import android.view.KeyEvent
import android.view.MotionEvent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import com.github.damontecres.wholphin.ui.handleDPadKeyEvents
import com.github.damontecres.wholphin.ui.input.LocalInputCapabilities
import com.github.damontecres.wholphin.ui.input.isTouchPrimary
import kotlinx.coroutines.FlowPreview
import kotlin.time.Duration

@Composable
fun SteppedSeekBarImpl(
    progress: Float,
    durationMs: Long,
    bufferedProgress: Float,
    onSeek: (Long) -> Unit,
    controllerViewState: ControllerViewState,
    modifier: Modifier = Modifier,
    intervals: Int = 10,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    enabled: Boolean = true,
) {
    val touchPrimary = LocalInputCapabilities.current.isTouchPrimary
    val isFocused by interactionSource.collectIsFocusedAsState()
    var hasSeeked by remember { mutableStateOf(false) }
    var touchSeeking by remember { mutableStateOf(false) }
    var seekProgress by remember { mutableFloatStateOf(progress) }
    val progressToUse =
        if ((isFocused && hasSeeked) || (touchPrimary && touchSeeking)) {
            seekProgress
        } else {
            progress
        }
    LaunchedEffect(isFocused) {
        if (!touchPrimary && !isFocused) hasSeeked = false
    }

    val offset = 1f / intervals

    val seek = { percent: Float ->
        onSeek((percent * durationMs).toLong())
    }

    SeekBarDisplay(
        enabled = enabled,
        progress = progressToUse,
        bufferedProgress = bufferedProgress,
        onLeft = {
            controllerViewState.pulseControls()
            seekProgress = (progressToUse - offset).coerceAtLeast(0f)
            hasSeeked = true
            seek(seekProgress)
        },
        onRight = {
            controllerViewState.pulseControls()
            seekProgress = (progressToUse + offset).coerceAtMost(1f)
            hasSeeked = true
            seek(seekProgress)
        },
        onSeekToProgress = {
            controllerViewState.pulseControls()
            seekProgress = it.coerceIn(0f, 1f)
            hasSeeked = true
            seek(seekProgress)
        },
        onTouchSeekingChanged = { touchSeeking = it },
        interactionSource = interactionSource,
        modifier = modifier,
    )
}

@OptIn(FlowPreview::class)
@Composable
fun IntervalSeekBarImpl(
    progress: Float,
    durationMs: Long,
    bufferedProgress: Float,
    onSeek: (Long) -> Unit,
    controllerViewState: ControllerViewState,
    seekBack: Duration,
    seekForward: Duration,
    modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    enabled: Boolean = true,
) {
    val touchPrimary = LocalInputCapabilities.current.isTouchPrimary
    val isFocused by interactionSource.collectIsFocusedAsState()
    var hasSeeked by remember { mutableStateOf(false) }
    var touchSeeking by remember { mutableStateOf(false) }
    var seekPositionMs by remember { mutableLongStateOf((progress * durationMs).toLong()) }
//    val progressToUse by remember { derivedStateOf { if (isFocused && hasSeeked) seekPositionMs else (progress * durationMs).toLong() } }
    val progressToUse =
        if ((isFocused && hasSeeked) || (touchPrimary && touchSeeking)) {
            seekPositionMs
        } else {
            (progress * durationMs).toLong()
        }

    LaunchedEffect(isFocused) {
        if (!touchPrimary && !isFocused) hasSeeked = false
    }

    SeekBarDisplay(
        enabled = enabled,
        progress = (progressToUse.toDouble() / durationMs).toFloat(),
        bufferedProgress = bufferedProgress,
        onLeft = {
            controllerViewState.pulseControls()
            seekPositionMs = (progressToUse - seekBack.inWholeMilliseconds).coerceAtLeast(0L)
            hasSeeked = true
            onSeek(seekPositionMs)
        },
        onRight = {
            controllerViewState.pulseControls()
            seekPositionMs =
                (progressToUse + seekForward.inWholeMilliseconds).coerceAtMost(durationMs)
            hasSeeked = true
            onSeek(seekPositionMs)
        },
        onSeekToProgress = {
            controllerViewState.pulseControls()
            seekPositionMs = (durationMs * it.coerceIn(0f, 1f)).toLong()
            hasSeeked = true
            onSeek(seekPositionMs)
        },
        onTouchSeekingChanged = { touchSeeking = it },
        interactionSource = interactionSource,
        modifier = modifier,
    )
}

@Composable
fun SeekBarDisplay(
    progress: Float,
    bufferedProgress: Float,
    onLeft: () -> Unit,
    onRight: () -> Unit,
    onSeekToProgress: ((Float) -> Unit)? = null,
    onTouchSeekingChanged: ((Boolean) -> Unit)? = null,
    interactionSource: MutableInteractionSource,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val color = MaterialTheme.colorScheme.border
    val onSurface = MaterialTheme.colorScheme.onSurface
    val touchPrimary = LocalInputCapabilities.current.isTouchPrimary

    val isFocused by interactionSource.collectIsFocusedAsState()
    val animatedIndicatorHeight by animateDpAsState(
        targetValue = 6.dp.times((if (isFocused) 2f else 1f)),
    )
    val inputTrackHeight = if (touchPrimary) 40.dp else animatedIndicatorHeight
    val horizontalInputPadding = if (touchPrimary) 0.dp else 4.dp
    var trackWidthPx by remember { mutableFloatStateOf(0f) }
    val seekToTouchPosition: (Float) -> Unit = { x ->
        val width = trackWidthPx
        if (width > 0f && onSeekToProgress != null) {
            val seekProgress = (x / width).coerceIn(0f, 1f)
            onSeekToProgress.invoke(seekProgress)
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Canvas(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(inputTrackHeight)
                    .padding(horizontal = horizontalInputPadding)
                    .onSizeChanged { trackWidthPx = it.width.toFloat() }
                    .pointerInteropFilter { event ->
                        if (!touchPrimary || !enabled || onSeekToProgress == null) {
                            return@pointerInteropFilter false
                        }
                        when (event.actionMasked) {
                            MotionEvent.ACTION_DOWN -> {
                                onTouchSeekingChanged?.invoke(true)
                                seekToTouchPosition(event.x)
                                true
                            }

                            MotionEvent.ACTION_MOVE,
                            MotionEvent.ACTION_UP,
                            -> {
                                seekToTouchPosition(event.x)
                                if (event.actionMasked == MotionEvent.ACTION_UP) {
                                    onTouchSeekingChanged?.invoke(false)
                                }
                                true
                            }

                            MotionEvent.ACTION_CANCEL -> {
                                onTouchSeekingChanged?.invoke(false)
                                true
                            }

                            else -> false
                        }
                    }
                    .onPreviewKeyEvent { event ->
                        if (touchPrimary) return@onPreviewKeyEvent false
                        val trigger =
                            event.type == KeyEventType.KeyUp || event.nativeKeyEvent.repeatCount > 0
                        when (event.nativeKeyEvent.keyCode) {
                            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_SYSTEM_NAVIGATION_LEFT -> {
                                if (trigger) onLeft.invoke()
                                return@onPreviewKeyEvent true
                            }

                            KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_SYSTEM_NAVIGATION_RIGHT -> {
                                if (trigger) onRight.invoke()
                                return@onPreviewKeyEvent true
                            }
                        }
                        false
                    }.handleDPadKeyEvents(
                        onLeft = onLeft,
                        onRight = onRight,
                    ).focusable(
                        enabled = enabled && !touchPrimary,
                        interactionSource = interactionSource,
                    ),
            onDraw = {
                val yOffset = size.height.div(2)
                val lineThickness = animatedIndicatorHeight.toPx()
                val markerRadius = lineThickness / 2f + 4f
                drawLine(
                    color = onSurface.copy(alpha = 0.25f),
                    start = Offset(x = 0f, y = yOffset),
                    end = Offset(x = size.width, y = yOffset),
                    strokeWidth = lineThickness,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = onSurface.copy(alpha = .65f),
                    start = Offset(x = 0f, y = yOffset),
                    end =
                        Offset(
                            x = size.width.times(bufferedProgress),
                            y = yOffset,
                        ),
                    strokeWidth = lineThickness,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = color,
                    start = Offset(x = 0f, y = yOffset),
                    end =
                        Offset(
//                        x = size.width.times(if (isSelected) seekProgress else progress),
                            x = size.width.times(progress),
                            y = yOffset,
                        ),
                    strokeWidth = lineThickness,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = Color.White,
                    radius = markerRadius,
                    center = Offset(x = size.width.times(progress), y = yOffset),
                )
            },
        )
    }
}
