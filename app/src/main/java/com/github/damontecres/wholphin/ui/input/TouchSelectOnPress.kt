package com.github.damontecres.wholphin.ui.input

import android.view.MotionEvent
import android.view.ViewConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalViewConfiguration

@Composable
fun Modifier.touchSelectOnPress(onSelect: () -> Unit): Modifier {
    val touchPrimary = LocalInputCapabilities.current.isTouchPrimary
    if (!touchPrimary) return this
    val touchSlop = LocalViewConfiguration.current.touchSlop
    var downX by remember { mutableFloatStateOf(0f) }
    var downY by remember { mutableFloatStateOf(0f) }
    var downTime by remember { mutableLongStateOf(0L) }
    var scrolling by remember { mutableStateOf(false) }
    val longPressMs = ViewConfiguration.getLongPressTimeout().toLong()
    return this.then(
        Modifier.pointerInteropFilter { event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.x
                    downY = event.y
                    downTime = event.eventTime
                    scrolling = false
                    onSelect.invoke()
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = event.x - downX
                    val dy = event.y - downY
                    val movedPastSlop = (dx * dx + dy * dy) > (touchSlop * touchSlop)
                    val longHeld = (event.eventTime - downTime) >= longPressMs
                    if (movedPastSlop && longHeld) {
                        scrolling = true
                    }
                    if (!scrolling) {
                        onSelect.invoke()
                    }
                }

                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_CANCEL,
                -> {
                    scrolling = false
                }
            }
            false
        },
    )
}
