package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.Res
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_pinned
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_saved
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIconShape
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIcons
import com.hasancbngl.markdownapp.core.designsystem.icon.markyIcon
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyShapes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import org.jetbrains.compose.resources.stringResource

/** Section header (marky.css → `.sechead`): label-m in ink-2 with an optional count. */
@Composable
fun MarkySectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    contentPadding: PaddingValues = MarkySectionHeaderDefaults.ListPadding,
) {
    val colors = MarkyTheme.colors
    val style = MarkyTheme.typography.labelM
    Row(
        modifier = modifier.fillMaxWidth().padding(contentPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MarkyText(text = text, style = style, color = colors.ink2)
        if (count != null) {
            MarkyText(text = count.toString(), style = style, color = colors.ink2)
        }
    }
}

object MarkySectionHeaderDefaults {
    /** On the notes list: padding 4 20 8. */
    val ListPadding = PaddingValues(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 8.dp)

    /** Inside the search results column (marky.css → `.results .sechead`): padding 10 4 2. */
    val ResultsPadding = PaddingValues(start = 4.dp, top = 10.dp, end = 4.dp, bottom = 2.dp)
}

enum class MarkyChipVariant {
    /** Time since the last edit: surface-2 / ink-2. */
    Time,
    /** For example "Pinned": accent-soft / on-accent-soft. */
    Accent,
    /** A count badge: accent / on-accent. */
    Count,
}

private const val CHIP_ICON_STROKE = 2.4f

/** Chips (marky.css → `.chip`): 22 high, fully rounded, label-s, optional 12 icon. */
@Composable
fun MarkyChip(
    text: String,
    modifier: Modifier = Modifier,
    variant: MarkyChipVariant = MarkyChipVariant.Time,
    icon: ImageVector? = null,
) {
    val colors = MarkyTheme.colors
    val (container, content) = when (variant) {
        MarkyChipVariant.Time -> colors.surface2 to colors.ink2
        MarkyChipVariant.Accent -> colors.accentSoft to colors.onAccentSoft
        MarkyChipVariant.Count -> colors.accent to colors.onAccent
    }
    val count = variant == MarkyChipVariant.Count
    Row(
        modifier = modifier
            .height(22.dp)
            .then(if (count) Modifier.widthIn(min = 22.dp) else Modifier)
            .background(container, MarkyShapes.full)
            .padding(horizontal = if (count) 6.dp else 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            MarkyIcon(icon, contentDescription = null, tint = content, size = 12.dp)
        }
        MarkyText(text = text, style = MarkyTheme.typography.labelS, color = content, maxLines = 1)
    }
}

/** The "Pinned" chip shown in the note meta line. */
@Composable
fun MarkyPinnedChip(modifier: Modifier = Modifier) {
    MarkyChip(
        text = stringResource(Res.string.ds_pinned),
        modifier = modifier,
        variant = MarkyChipVariant.Accent,
        icon = markyIcon(MarkyIconShape.Pin, CHIP_ICON_STROKE),
    )
}

/** The autosave indicator in edit mode: an accent tick and "Saved" in body-s ink-2. */
@Composable
fun MarkySavedIndicator(modifier: Modifier = Modifier) {
    val colors = MarkyTheme.colors
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MarkyIcon(markyIcon(MarkyIconShape.Check, CHIP_ICON_STROKE), contentDescription = null, tint = colors.accent, size = 14.dp)
        MarkyText(text = stringResource(Res.string.ds_saved), style = MarkyTheme.typography.bodyS, color = colors.ink2)
    }
}

@Preview(name = "Section header: plain")
@Composable
private fun SectionHeaderPlainPreview() {
    PreviewBothThemes { MarkySectionHeader(text = "Pinned") }
}

@Preview(name = "Section header: with count")
@Composable
private fun SectionHeaderCountPreview() {
    PreviewBothThemes { MarkySectionHeader(text = "Title matches", count = 2) }
}

@Preview(name = "Chips")
@Composable
private fun ChipsPreview() {
    PreviewBothThemes {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            MarkyChip(text = "3h")
            MarkyPinnedChip()
            MarkyChip(text = "4", variant = MarkyChipVariant.Count)
            MarkyChip(text = "Accent", variant = MarkyChipVariant.Accent, icon = MarkyIcons.Pin)
        }
    }
}

@Preview(name = "Saved indicator")
@Composable
private fun SavedIndicatorPreview() {
    PreviewBothThemes { Column { MarkySavedIndicator() } }
}
