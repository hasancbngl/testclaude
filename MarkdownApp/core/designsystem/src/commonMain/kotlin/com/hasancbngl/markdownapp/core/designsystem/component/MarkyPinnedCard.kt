package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.Res
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_no_text_yet
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_untitled
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIcons
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyColors
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyShapes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import com.hasancbngl.markdownapp.core.designsystem.theme.focusRing
import com.hasancbngl.markdownapp.core.designsystem.theme.isFocused
import com.hasancbngl.markdownapp.core.designsystem.theme.isPressed
import com.hasancbngl.markdownapp.core.designsystem.theme.withOverlay
import org.jetbrains.compose.resources.stringResource

/** Pinned-card tints. They cycle amber → mint → sky along the shelf. */
enum class PinTint {
    Amber,
    Mint,
    Sky,
    ;

    internal fun color(colors: MarkyColors): Color = when (this) {
        Amber -> colors.tintAmber
        Mint -> colors.tintMint
        Sky -> colors.tintSky
    }

    companion object {
        /** The tint of the pinned card at [index] on the shelf (0-based). */
        fun forIndex(index: Int): PinTint = entries[index.mod(entries.size)]
    }
}

private const val PIN_ALPHA = 0.55f

/**
 * A pinned note on the horizontal shelf (marky.css → `.pcard`): 150 wide, at least 128 high.
 * Put the shelf's cards in a row with `Modifier.height(IntrinsicSize.Max)` and give each card
 * `Modifier.fillMaxHeight()` so they share the tallest card's height, as designed.
 */
@Composable
fun MarkyPinnedCard(
    title: String,
    preview: String,
    time: String,
    tint: PinTint,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MarkyTheme.colors
    val typography = MarkyTheme.typography
    val interactionSource = remember { MutableInteractionSource() }
    val pressed = interactionSource.isPressed()
    val focused = interactionSource.isFocused()
    val shape = MarkyShapes.xl

    Surface(
        onClick = onClick,
        modifier = modifier
            .focusRing(focused, shape, colors.accent)
            .width(150.dp)
            .heightIn(min = 128.dp),
        shape = shape,
        color = tint.color(colors).withOverlay(colors.statePressed, pressed),
        contentColor = colors.ink,
        interactionSource = interactionSource,
    ) {
        Box {
            Column(modifier = Modifier.padding(14.dp)) {
                MarkyText(
                    text = title.ifBlank { stringResource(Res.string.ds_untitled) },
                    modifier = Modifier.padding(end = 18.dp),
                    style = typography.titleS,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                MarkyText(
                    text = preview.ifBlank { stringResource(Res.string.ds_no_text_yet) },
                    modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
                    style = typography.bodyS,
                    color = colors.ink2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.weight(1f))
                MarkyText(text = time, style = typography.labelS, color = colors.ink2, maxLines = 1)
            }
            MarkyIcon(
                icon = MarkyIcons.Pin,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 13.dp, end = 12.dp)
                    .alpha(PIN_ALPHA),
                size = 16.dp,
            )
        }
    }
}

@Preview(name = "Tints on a shelf", widthDp = 520)
@Composable
private fun PinnedCardShelfPreview() {
    PreviewBothThemes {
        Row(
            modifier = Modifier.height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MarkyPinnedCard(
                title = "Welcome to Marky",
                preview = "Write in Markdown, read it formatted. Switch to Preview to see this note.",
                time = "2m ago",
                tint = PinTint.forIndex(0),
                onClick = {},
                modifier = Modifier.fillMaxHeight(),
            )
            MarkyPinnedCard(
                title = "To-do",
                preview = "Call the landlord · Renew passport · Buy coffee filters · Book dentist",
                time = "1h ago",
                tint = PinTint.forIndex(1),
                onClick = {},
                modifier = Modifier.fillMaxHeight(),
            )
            MarkyPinnedCard(
                title = "Trip to Lisbon",
                preview = "Packing · Passport",
                time = "Just now",
                tint = PinTint.forIndex(2),
                onClick = {},
                modifier = Modifier.fillMaxHeight(),
            )
        }
    }
}

@Preview(name = "Untitled, no text")
@Composable
private fun PinnedCardEmptyPreview() {
    PreviewBothThemes {
        MarkyPinnedCard(title = "", preview = "", time = "Just now", tint = PinTint.Amber, onClick = {})
    }
}
