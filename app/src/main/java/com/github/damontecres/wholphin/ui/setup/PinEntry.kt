package com.github.damontecres.wholphin.ui.setup

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.github.damontecres.wholphin.R
import com.github.damontecres.wholphin.ui.FontAwesome
import com.github.damontecres.wholphin.ui.PreviewTvSpec
import com.github.damontecres.wholphin.ui.components.BasicDialog
import com.github.damontecres.wholphin.ui.components.Button
import com.github.damontecres.wholphin.ui.components.TextButton
import com.github.damontecres.wholphin.ui.input.LocalInputCapabilities
import com.github.damontecres.wholphin.ui.input.isTouchPrimary
import com.github.damontecres.wholphin.ui.playback.isEnterKey
import com.github.damontecres.wholphin.ui.theme.WholphinTheme

@Composable
fun PinEntry(
    onTextChange: (String) -> Unit,
    onClickServerAuth: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var input by remember { mutableStateOf("") }
    val touchPrimary = LocalInputCapabilities.current.isTouchPrimary
    val appendDirection: (Char) -> Unit = { direction ->
        input = appendDirection(input, direction, onTextChange)
    }
    val onBackspace = {
        input = removeLast(input, onTextChange)
    }
    val onClear = {
        input = clearInput(onTextChange)
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier =
            modifier
                .onKeyEvent {
                    if (it.type != KeyEventType.KeyUp) return@onKeyEvent false
                    val direction = directionForKey(it.key)
                    if (direction != null) {
                        appendDirection(direction)
                        true
                    } else {
                        false
                    }
                }.focusable(),
    ) {
        Text(
            text = stringResource(R.string.enter_pin),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        PinArrowRow(Modifier.align(Alignment.CenterHorizontally))
        PinEntryDots(input.length, Modifier.align(Alignment.CenterHorizontally))
        if (touchPrimary) {
            PinTouchControls(
                onDirection = appendDirection,
                onBackspace = onBackspace,
                onClear = onClear,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }

        TextButton(
            onClick = onClickServerAuth,
            modifier =
                Modifier.align(Alignment.CenterHorizontally),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.use_server_credentials),
                )
                Text(
                    text = stringResource(R.string.will_remove_pin),
                    fontSize = 10.sp,
                )
            }
        }
    }
}

@Composable
fun PinEntryCreate(
    @StringRes title: Int,
    onTextChange: (String) -> Unit,
    onConfirm: ((String) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    var input by remember { mutableStateOf("") }
    val touchPrimary = LocalInputCapabilities.current.isTouchPrimary
    val appendDirection: (Char) -> Unit = { direction ->
        input = appendDirection(input, direction, onTextChange)
    }
    val onBackspace = {
        input = removeLast(input, onTextChange)
    }
    val onClear = {
        input = clearInput(onTextChange)
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier =
            modifier
                .onKeyEvent {
                    if (isEnterKey(it)) {
                        onConfirm?.invoke(input)
                        return@onKeyEvent true
                    }
                    if (it.type != KeyEventType.KeyUp) {
                        return@onKeyEvent false
                    }
                    val direction = directionForKey(it.key) ?: return@onKeyEvent false
                    appendDirection(direction)
                    true
                }.focusable(),
    ) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        PinArrowRow(Modifier.align(Alignment.CenterHorizontally))
        PinEntryDots(input.length, Modifier.align(Alignment.CenterHorizontally))
        if (touchPrimary) {
            PinTouchControls(
                onDirection = appendDirection,
                onBackspace = onBackspace,
                onClear = onClear,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
        if (onConfirm != null) {
            Text(
                text = stringResource(R.string.press_enter_to_confirm),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            if (touchPrimary) {
                TextButton(
                    onClick = { onConfirm.invoke(input) },
                    enabled = input.isNotBlank(),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text(
                        text = stringResource(R.string.submit),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
fun PinArrowRow(modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        val arrows =
            listOf(R.string.fa_arrow_left_long, R.string.fa_arrow_up_long, R.string.fa_arrow_right_long, R.string.fa_arrow_down_long)
        arrows.forEach {
            Text(
                text = stringResource(it),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = FontAwesome,
            )
        }
    }
}

@Composable
fun PinEntryDots(
    count: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier =
            modifier
                .defaultMinSize(minWidth = 180.dp, minHeight = 40.dp)
                .background(
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
                    shape = CircleShape,
                ).padding(vertical = 16.dp),
    ) {
        repeat(count) {
            Box(
                modifier =
                    Modifier
                        .padding(horizontal = 8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 1f))
                        .size(8.dp),
            )
        }
    }
}

@Composable
fun PinEntryDialog(
    onDismissRequest: () -> Unit,
    onTextChange: (String) -> Unit,
    onClickServerAuth: () -> Unit,
) {
    BasicDialog(
        onDismissRequest = onDismissRequest,
    ) {
        PinEntry(
            onTextChange = onTextChange,
            onClickServerAuth = onClickServerAuth,
            modifier = Modifier.padding(16.dp),
        )
    }
}

private fun directionForKey(key: Key): Char? =
    when (key) {
        Key.DirectionUp -> 'U'
        Key.DirectionRight -> 'R'
        Key.DirectionDown -> 'D'
        Key.DirectionLeft -> 'L'
        else -> null
    }

private fun appendDirection(
    current: String,
    direction: Char,
    onTextChange: (String) -> Unit,
): String {
    val updated = current + direction
    onTextChange.invoke(updated)
    return updated
}

private fun removeLast(
    current: String,
    onTextChange: (String) -> Unit,
): String {
    val updated = current.dropLast(1)
    onTextChange.invoke(updated)
    return updated
}

private fun clearInput(onTextChange: (String) -> Unit): String {
    onTextChange.invoke("")
    return ""
}

@Composable
private fun PinTouchControls(
    onDirection: (Char) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        TextButton(
            onClick = { onDirection('U') },
            modifier = Modifier.fillMaxWidth(.5f),
        ) {
            Text(text = "Up")
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier,
        ) {
            TextButton(
                onClick = { onDirection('L') },
            ) {
                Text(text = "Left")
            }
            TextButton(
                onClick = { onDirection('D') },
            ) {
                Text(text = "Down")
            }
            TextButton(
                onClick = { onDirection('R') },
            ) {
                Text(text = "Right")
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier,
        ) {
            TextButton(
                onClick = onBackspace,
            ) {
                Text(text = "Backspace")
            }
            TextButton(
                onClick = onClear,
            ) {
                Text(text = "Clear")
            }
        }
    }
}

@PreviewTvSpec
@Composable
private fun PinEntryPreview() {
    WholphinTheme {
        PinEntry(
            onTextChange = {},
            onClickServerAuth = {},
            modifier = Modifier,
        )
    }
}
