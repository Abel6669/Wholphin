package com.github.damontecres.wholphin.ui.input

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

data class TouchItemInteractions(
    val onClick: () -> Unit,
    val onLongClick: (() -> Unit)?,
    val modifier: Modifier,
)

@Composable
fun rememberTouchItemInteractions(
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
): TouchItemInteractions {
    val touchPrimary = LocalInputCapabilities.current.isTouchPrimary
    return if (touchPrimary) {
        TouchItemInteractions(
            onClick = {},
            onLongClick = null,
            modifier =
                Modifier.touchClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                    enabled = enabled,
                ),
        )
    } else {
        TouchItemInteractions(
            onClick = onClick,
            onLongClick = onLongClick,
            modifier = Modifier,
        )
    }
}
