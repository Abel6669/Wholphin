package com.github.damontecres.wholphin.ui.input

import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun Modifier.touchClickable(
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
): Modifier {
    val touchPrimary = LocalInputCapabilities.current.isTouchPrimary
    if (!touchPrimary) return this
    val enableLongClickOnTouch = onLongClick != null
    return this.then(
        if (onLongClick != null && enableLongClickOnTouch) {
            Modifier.combinedClickable(
                enabled = enabled,
                onClick = onClick,
                onLongClick = onLongClick,
            )
        } else {
            Modifier.clickable(
                enabled = enabled,
                onClick = onClick,
            )
        },
    )
}
