package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.Res
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_search_clear
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_search_placeholder
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIcons
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyElevation
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyShapes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.core.designsystem.theme.focusRing
import com.hasancbngl.markdownapp.core.designsystem.theme.isFocused
import com.hasancbngl.markdownapp.core.designsystem.theme.isPressed
import com.hasancbngl.markdownapp.core.designsystem.theme.markyElevation
import com.hasancbngl.markdownapp.core.designsystem.theme.withOverlay
import org.jetbrains.compose.resources.stringResource

private val FieldHeight = 46.dp
private val FieldBorder = 1.5.dp
// CSS padding 0 6 0 14 sits inside the 1.5 border (border-box).
private val FieldStartPadding = 14.dp + FieldBorder
private val FieldEndPadding = 6.dp + FieldBorder

/**
 * The search entry point on the notes list (marky.css → `button.sfield`): looks like a search
 * field and opens the Search screen.
 */
@Composable
fun MarkySearchEntry(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    /** Applied to the magnifier, e.g. to morph it into the Search screen's magnifier. */
    iconModifier: Modifier = Modifier,
) {
    val colors = MarkyTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.isPressed()
    val focused = interactionSource.isFocused()
    val shape = MarkyShapes.md

    Surface(
        onClick = onClick,
        modifier = modifier
            .focusRing(focused, shape, colors.accent)
            .markyElevation(MarkyElevation.E1, shape, colors)
            .fillMaxWidth()
            .height(FieldHeight),
        shape = shape,
        color = colors.surface.withOverlay(colors.statePressed, pressed),
        contentColor = colors.ink2,
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.padding(start = FieldStartPadding, end = FieldEndPadding),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MarkyIcon(MarkyIcons.Search, contentDescription = null, tint = colors.ink2, size = 20.dp, modifier = iconModifier)
            MarkyText(
                text = stringResource(Res.string.ds_search_placeholder),
                style = MarkyTheme.typography.bodyL,
                color = colors.ink2,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * The live search input on the Search screen (marky.css → `.sfield`). The caller owns
 * [state] and requests focus when the screen opens (pass a focusRequester in [modifier]).
 * The clear button appears once text is entered and empties [state].
 */
@Composable
fun MarkySearchField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    onSearch: (() -> Unit)? = null,
    /** Applied to the magnifier, e.g. to morph it from the notes list's magnifier. */
    iconModifier: Modifier = Modifier,
) {
    val colors = MarkyTheme.colors
    val typography = MarkyTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val focused = interactionSource.isFocused()
    val shape = MarkyShapes.md

    BasicTextField(
        state = state,
        modifier = modifier
            .markyElevation(MarkyElevation.E1, shape, colors)
            .fillMaxWidth()
            .height(FieldHeight)
            .background(colors.surface, shape)
            .border(FieldBorder, if (focused) colors.accent else Color.Transparent, shape),
        textStyle = typography.bodyL.copy(color = colors.ink),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = { onSearch?.invoke() },
        lineLimits = TextFieldLineLimits.SingleLine,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(colors.accent),
        decorator = { innerTextField ->
            Row(
                modifier = Modifier.padding(start = FieldStartPadding, end = FieldEndPadding),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MarkyIcon(MarkyIcons.Search, contentDescription = null, tint = colors.ink2, size = 20.dp, modifier = iconModifier)
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (state.text.isEmpty()) {
                        MarkyText(
                            text = stringResource(Res.string.ds_search_placeholder),
                            style = typography.bodyL,
                            color = colors.ink3,
                            maxLines = 1,
                        )
                    }
                    innerTextField()
                }
                if (state.text.isNotEmpty()) {
                    MarkyIconButton(
                        icon = MarkyIcons.XCircle,
                        contentDescription = stringResource(Res.string.ds_search_clear),
                        onClick = { state.clearText() },
                        size = MarkyIconButtonSize.Small,
                    )
                }
            }
        },
    )
}

@Preview(name = "Entry")
@Composable
private fun SearchEntryPreview() {
    PreviewBothThemes { MarkySearchEntry(onClick = {}) }
}

@Preview(name = "Input: empty")
@Composable
private fun SearchFieldEmptyPreview() {
    PreviewBothThemes { MarkySearchField(state = rememberTextFieldState()) }
}

@Preview(name = "Input: filled")
@Composable
private fun SearchFieldFilledPreview() {
    PreviewBothThemes { MarkySearchField(state = rememberTextFieldState("trip")) }
}

@Preview(name = "Input: long text", widthDp = 280)
@Composable
private fun SearchFieldLongPreview() {
    PreviewBothThemes {
        Column { MarkySearchField(state = rememberTextFieldState("pastéis de nata at Manteigaria in Lisbon")) }
    }
}
