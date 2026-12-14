package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.Res
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_title_placeholder
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import org.jetbrains.compose.resources.stringResource

/**
 * The note title, edited in place (marky.css → `.title-field`): title-l, no border or fill,
 * wraps to multiple lines. The caller observes focus (via [modifier]) to disable the
 * formatting toolbar while the title is focused.
 */
@Composable
fun MarkyTitleField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
) {
    val colors = MarkyTheme.colors
    val style = MarkyTheme.typography.titleL

    BasicTextField(
        state = state,
        modifier = modifier.fillMaxWidth(),
        textStyle = style.copy(color = colors.ink),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        lineLimits = TextFieldLineLimits.MultiLine(),
        cursorBrush = SolidColor(colors.accent),
        decorator = { innerTextField ->
            Box {
                if (state.text.isEmpty()) {
                    MarkyText(text = stringResource(Res.string.ds_title_placeholder), style = style, color = colors.ink3)
                }
                innerTextField()
            }
        },
    )
}

@Preview(name = "Placeholder")
@Composable
private fun TitleFieldPlaceholderPreview() {
    PreviewBothThemes { MarkyTitleField(state = rememberTextFieldState()) }
}

@Preview(name = "Filled")
@Composable
private fun TitleFieldFilledPreview() {
    PreviewBothThemes { MarkyTitleField(state = rememberTextFieldState("Trip to Lisbon")) }
}

@Preview(name = "Long title wraps", widthDp = 320)
@Composable
private fun TitleFieldLongPreview() {
    PreviewBothThemes {
        MarkyTitleField(state = rememberTextFieldState("Reading notes: Deep Work by Cal Newport, chapters 1–4"))
    }
}
