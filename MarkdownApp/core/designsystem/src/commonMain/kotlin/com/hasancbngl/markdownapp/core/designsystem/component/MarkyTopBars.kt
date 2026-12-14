package com.hasancbngl.markdownapp.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.Res
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_back
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.ds_more_actions
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIcons
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme
import org.jetbrains.compose.resources.stringResource

// The bars are Rows rather than M3 TopAppBars: the M3 bars have fixed 64 dp heights and
// title insets that don't match the designed 52–54 dp bars.

private const val COMPACT_FADE_MS = 150

/**
 * The notes list's large bar (marky.css → `.appbar` + `.list__title`): an action row with
 * the actions at the end (top right), then the display-size title with a 20 gutter.
 */
@Composable
fun MarkyLargeTitleBar(
    title: String,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .padding(start = 12.dp, top = 4.dp, end = 8.dp),
            // Same 2 dp action gap as the compact bar (marky.css → `.appbar__actions`).
            horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
        MarkyText(
            text = title,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 14.dp),
            style = MarkyTheme.typography.display,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * The compact notes-list bar (marky.css → `.appbar--small`) that fades in once the list has
 * scrolled past 60 px: title-s, bg fill and an outline bottom border, actions at the end.
 */
@Composable
fun MarkyCompactTopBar(
    title: String,
    visible: Boolean,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = MarkyTheme.colors
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(COMPACT_FADE_MS)),
        exit = fadeOut(tween(COMPACT_FADE_MS)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .background(colors.bg)
                .drawBehind {
                    val y = size.height - 0.5.dp.toPx()
                    drawLine(colors.outline, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                }
                .padding(start = 20.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MarkyText(
                text = title,
                modifier = Modifier.weight(1f),
                style = MarkyTheme.typography.titleS,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), content = actions)
        }
    }
}

/**
 * The note screen's bar (marky.css → `.topbar`): back, the Edit/Preview switch and the
 * overflow button, which shows as selected while [menuExpanded]. Pass the
 * [MarkyOverflowMenu] in [menu] so it anchors below the overflow button.
 */
@Composable
fun MarkyNoteTopBar(
    mode: MarkyNoteMode,
    onModeChange: (MarkyNoteMode) -> Unit,
    onBackClick: () -> Unit,
    menuExpanded: Boolean,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
    menu: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .padding(start = 8.dp, top = 2.dp, end = 8.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MarkyIconButton(icon = MarkyIcons.Back, contentDescription = stringResource(Res.string.ds_back), onClick = onBackClick)
        MarkyModeSwitch(mode = mode, onModeChange = onModeChange)
        Box {
            MarkyIconButton(
                icon = MarkyIcons.More,
                contentDescription = stringResource(Res.string.ds_more_actions),
                onClick = onMoreClick,
                selected = menuExpanded,
            )
            menu()
        }
    }
}

/**
 * The Search screen's bar (marky.css → `.topbar--search`): back and the live search field.
 * Pass a focusRequester in [fieldModifier] to focus the field when the screen opens.
 */
@Composable
fun MarkySearchTopBar(
    state: TextFieldState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    fieldModifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .padding(start = 6.dp, top = 2.dp, end = 14.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MarkyIconButton(icon = MarkyIcons.Back, contentDescription = stringResource(Res.string.ds_back), onClick = onBackClick)
        MarkySearchField(state = state, modifier = fieldModifier.weight(1f))
    }
}

@Preview(name = "Notes list: large", widthDp = 360)
@Composable
private fun LargeTitleBarPreview() {
    PreviewBothThemes {
        MarkyLargeTitleBar(title = "Notes") {
            MarkyIconButton(MarkyIcons.Import, "Import .md file", {})
        }
    }
}

@Preview(name = "Notes list: compact (scrolled)", widthDp = 360)
@Composable
private fun CompactTopBarPreview() {
    PreviewBothThemes {
        MarkyCompactTopBar(title = "Notes", visible = true) {
            MarkyIconButton(MarkyIcons.Search, "Search", {})
            MarkyIconButton(MarkyIcons.Import, "Import .md file", {})
        }
    }
}

@Preview(name = "Note: edit", widthDp = 360)
@Composable
private fun NoteTopBarEditPreview() {
    PreviewBothThemes {
        MarkyNoteTopBar(mode = MarkyNoteMode.Edit, onModeChange = {}, onBackClick = {}, menuExpanded = false, onMoreClick = {})
    }
}

@Preview(name = "Note: menu open", widthDp = 360)
@Composable
private fun NoteTopBarMenuOpenPreview() {
    PreviewBothThemes {
        MarkyNoteTopBar(mode = MarkyNoteMode.Preview, onModeChange = {}, onBackClick = {}, menuExpanded = true, onMoreClick = {})
    }
}

@Preview(name = "Search", widthDp = 360)
@Composable
private fun SearchTopBarPreview() {
    PreviewBothThemes { MarkySearchTopBar(state = rememberTextFieldState("trip"), onBackClick = {}) }
}
