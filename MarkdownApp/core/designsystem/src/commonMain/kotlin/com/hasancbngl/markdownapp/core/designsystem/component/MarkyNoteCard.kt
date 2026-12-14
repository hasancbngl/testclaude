package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.Res
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_no_text_yet
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_untitled
import com.hasancbngl.markdownapp.core.designsystem.markdown.highlightMatches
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

/**
 * The note list entry (marky.css → `.ncard`): title, a two-line plain-text preview with the
 * Markdown syntax already stripped, and the time since the last edit. A blank title shows
 * "Untitled" and a blank preview shows "No text yet", both in ink-3.
 */
@Composable
fun MarkyNoteCard(
    title: String,
    preview: String,
    time: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MarkyNoteCard(
        title = AnnotatedString(title),
        preview = AnnotatedString(preview),
        time = time,
        onClick = onClick,
        modifier = modifier,
    )
}

/**
 * The search result (marky.css → `.ncard` in results): a note card whose [title] and
 * [preview] snippet carry highlighted matches (see [highlightMatches]).
 */
@Composable
fun MarkySearchResult(
    title: AnnotatedString,
    snippet: AnnotatedString,
    time: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MarkyNoteCard(title = title, preview = snippet, time = time, onClick = onClick, modifier = modifier)
}

@Composable
private fun MarkyNoteCard(
    title: AnnotatedString,
    preview: AnnotatedString,
    time: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MarkyTheme.colors
    val typography = MarkyTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.isPressed()
    val focused = interactionSource.isFocused()
    val shape = MarkyShapes.lg
    val untitled = title.isBlank()
    val empty = preview.isBlank()

    Surface(
        onClick = onClick,
        modifier = modifier
            .focusRing(focused, shape, colors.accent)
            .markyElevation(MarkyElevation.E1, shape, colors)
            .fillMaxWidth(),
        shape = shape,
        color = colors.surface.withOverlay(colors.statePressed, pressed),
        contentColor = colors.ink,
        interactionSource = interactionSource,
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, top = 13.dp, end = 16.dp, bottom = 14.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MarkyText(
                    text = if (untitled) AnnotatedString(stringResource(Res.string.ds_untitled)) else title,
                    modifier = Modifier.weight(1f),
                    style = typography.titleS,
                    color = if (untitled) colors.ink3 else colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                MarkyChip(text = time)
            }
            MarkyText(
                text = if (empty) AnnotatedString(stringResource(Res.string.ds_no_text_yet)) else preview,
                modifier = Modifier.padding(top = 3.dp),
                style = typography.bodyS,
                color = if (empty) colors.ink3 else colors.ink2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(name = "Note card")
@Composable
private fun NoteCardPreview() {
    PreviewBothThemes {
        MarkyNoteCard(
            title = "Trip to Lisbon",
            preview = "Packing · Passport · Charger · Sunscreen · Day 1 · Alfama walk · Tram 28 to Graça",
            time = "3h",
            onClick = {},
        )
    }
}

@Preview(name = "Note card: long title truncates", widthDp = 360)
@Composable
private fun NoteCardLongTitlePreview() {
    PreviewBothThemes {
        MarkyNoteCard(
            title = "Reading notes: Deep Work by Cal Newport, chapters 1–4",
            preview = "Packing · Passport · Charger",
            time = "3h",
            onClick = {},
        )
    }
}

@Preview(name = "Note card: untitled, no text")
@Composable
private fun NoteCardEmptyPreview() {
    PreviewBothThemes { MarkyNoteCard(title = "", preview = "", time = "Now", onClick = {}) }
}

@Preview(name = "Search result: title match")
@Composable
private fun SearchResultTitlePreview() {
    PreviewBothThemes {
        MarkySearchResult(
            title = highlightMatches("Trip to Lisbon", listOf(0..3), MarkyTheme.markdown),
            snippet = AnnotatedString("Packing · Passport · Charger · Sunscreen · Day 1 · Alfama walk"),
            time = "3h",
            onClick = {},
        )
    }
}

@Preview(name = "Search result: text match")
@Composable
private fun SearchResultTextPreview() {
    PreviewBothThemes {
        val text = "…plant-watering reminder that checks the weather forecast before a trip nags you."
        MarkySearchResult(
            title = AnnotatedString("Project ideas"),
            snippet = highlightMatches(text, listOf(text.indexOf("trip").let { it..it + 3 }), MarkyTheme.markdown),
            time = "Thu",
            onClick = {},
        )
    }
}
