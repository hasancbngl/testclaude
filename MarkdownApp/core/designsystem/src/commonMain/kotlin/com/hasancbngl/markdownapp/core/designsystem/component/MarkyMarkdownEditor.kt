package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.Res
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_editor_placeholder
import com.hasancbngl.markdownapp.core.designsystem.markdown.RawKind
import com.hasancbngl.markdownapp.core.designsystem.markdown.RawMarkdownStyles
import com.hasancbngl.markdownapp.core.designsystem.markdown.rawMarkdownHighlights
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import org.jetbrains.compose.resources.stringResource

/**
 * The note text in edit mode (marky.css → `.raw`, `.editor`): raw Markdown in mono-m ink with
 * the syntax dimmed and styled as designed, an accent caret, at least 240 high, and the
 * "Start writing in Markdown…" placeholder while empty. The caller owns [state], whose
 * selection drives the formatting toolbar.
 */
@Composable
fun MarkyMarkdownEditor(
    state: TextFieldState,
    modifier: Modifier = Modifier,
) {
    val colors = MarkyTheme.colors
    val style = MarkyTheme.typography.monoM
    val rawStyles = MarkyTheme.rawMarkdown
    val highlighting = remember(rawStyles) { RawMarkdownHighlighting(rawStyles) }

    BasicTextField(
        state = state,
        modifier = modifier.fillMaxWidth().heightIn(min = 240.dp),
        textStyle = style.copy(color = colors.ink),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        lineLimits = TextFieldLineLimits.MultiLine(),
        outputTransformation = highlighting,
        cursorBrush = SolidColor(colors.accent),
        decorator = { innerTextField ->
            Box {
                if (state.text.isEmpty()) {
                    MarkyText(text = stringResource(Res.string.ds_editor_placeholder), style = style, color = colors.ink3)
                }
                innerTextField()
            }
        },
    )
}

/** Styles the raw text without changing it (designs → `rawHL`). */
private class RawMarkdownHighlighting(private val styles: RawMarkdownStyles) : OutputTransformation {
    override fun TextFieldBuffer.transformOutput() {
        for (highlight in rawMarkdownHighlights(asCharSequence().toString())) {
            val span = when (highlight.kind) {
                RawKind.Syntax -> styles.syntax
                RawKind.Heading -> styles.heading
                RawKind.Bold -> styles.bold
                RawKind.Italic -> styles.italic
                RawKind.Code -> styles.code
                RawKind.Url -> styles.url
            }
            addStyle(span, highlight.start, highlight.end)
        }
    }

    override fun equals(other: Any?) = other is RawMarkdownHighlighting && other.styles == styles
    override fun hashCode() = styles.hashCode()
}

private const val PREVIEW_NOTE = """Write in **Markdown**, read it *formatted*.

## Try it
- [x] Open this note
- [ ] Tick a box right here in preview

Use `#` for headings and [links](https://commonmark.org).
> Formatting lives in the text.

```kotlin
fun greet() = "Hello, Marky"
```"""

@Composable
private fun EditorPreviewContent(initial: String, selection: TextRange = TextRange(initial.length)) {
    Column { MarkyMarkdownEditor(state = rememberTextFieldState(initial, selection)) }
}

@Preview(name = "Typing", widthDp = 360)
@Composable
private fun EditorTypingPreview() {
    PreviewBothThemes { EditorPreviewContent(PREVIEW_NOTE) }
}

@Preview(name = "Selection", widthDp = 360)
@Composable
private fun EditorSelectionPreview() {
    PreviewBothThemes { EditorPreviewContent(PREVIEW_NOTE, selection = TextRange(11, 19)) }
}

@Preview(name = "Empty (placeholder)", widthDp = 360)
@Composable
private fun EditorEmptyPreview() {
    PreviewBothThemes { EditorPreviewContent("") }
}
