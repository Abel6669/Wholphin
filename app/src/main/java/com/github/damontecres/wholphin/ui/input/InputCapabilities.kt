package com.github.damontecres.wholphin.ui.input

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

@Immutable
data class InputCapabilities(
    val hasTouchScreen: Boolean,
    val isTelevisionUi: Boolean,
)

val InputCapabilities.isTouchPrimary: Boolean
    get() = hasTouchScreen && !isTelevisionUi

val LocalInputCapabilities =
    staticCompositionLocalOf {
        InputCapabilities(
            hasTouchScreen = false,
            isTelevisionUi = true,
        )
    }
