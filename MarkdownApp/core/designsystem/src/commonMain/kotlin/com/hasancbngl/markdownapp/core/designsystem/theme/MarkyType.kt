package com.hasancbngl.markdownapp.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.Res
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.jetbrainsmono_bold
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.jetbrainsmono_italic
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.jetbrainsmono_regular
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.manrope_bold
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.manrope_extrabold
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.manrope_medium
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.manrope_regular
import com.hasancbngl.markdownapp.core.designsystem.generated.resources.manrope_semibold
import org.jetbrains.compose.resources.Font

/** Manrope: UI and reading text. It has no italic; Compose synthesises the oblique. */
@Composable
fun manropeFontFamily(): FontFamily = FontFamily(
    Font(Res.font.manrope_regular, FontWeight.Normal),
    Font(Res.font.manrope_medium, FontWeight.Medium),
    Font(Res.font.manrope_semibold, FontWeight.SemiBold),
    Font(Res.font.manrope_bold, FontWeight.Bold),
    Font(Res.font.manrope_extrabold, FontWeight.ExtraBold),
)

/** JetBrains Mono: raw Markdown in edit mode and code blocks. */
@Composable
fun jetBrainsMonoFontFamily(): FontFamily = FontFamily(
    Font(Res.font.jetbrainsmono_regular, FontWeight.Normal),
    Font(Res.font.jetbrainsmono_italic, FontWeight.Normal, FontStyle.Italic),
    Font(Res.font.jetbrainsmono_bold, FontWeight.Bold),
)

/** The type scale (designs/design-system/app.js → TYPE). */
@Immutable
data class MarkyTypography(
    /** Notes list large title. */
    val display: TextStyle,
    /** Note title. */
    val titleL: TextStyle,
    /** Markdown H1. */
    val headline: TextStyle,
    /** Markdown H2, dialog and empty-state titles. */
    val titleM: TextStyle,
    /** Card titles, compact app bar, Markdown H3. */
    val titleS: TextStyle,
    /** Reading text in preview, search input. */
    val bodyL: TextStyle,
    /** Dialog body, empty-state body, snackbar. */
    val bodyM: TextStyle,
    /** Card previews, search snippets, note meta. */
    val bodyS: TextStyle,
    /** Buttons, FAB, menu items. */
    val labelL: TextStyle,
    /** Segmented control, section headers, snackbar action, small buttons. */
    val labelM: TextStyle,
    /** Chips, timestamps, code language label. */
    val labelS: TextStyle,
    /** Edit mode: raw Markdown. */
    val monoM: TextStyle,
    /** Code blocks. */
    val monoS: TextStyle,
)

/** Fixed line heights, centred like CSS, so edit and preview layouts stay put. */
private val MarkyLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun style(
    family: FontFamily,
    weight: FontWeight,
    size: Int,
    lineHeight: Int,
    tracking: TextUnit = 0.sp,
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = tracking,
    lineHeightStyle = MarkyLineHeightStyle,
)

internal fun markyTypography(manrope: FontFamily, mono: FontFamily) = MarkyTypography(
    display = style(manrope, FontWeight.ExtraBold, 34, 40, (-1).sp),
    titleL = style(manrope, FontWeight.ExtraBold, 28, 34, (-0.8).sp),
    headline = style(manrope, FontWeight.ExtraBold, 24, 30, (-0.6).sp),
    titleM = style(manrope, FontWeight.ExtraBold, 20, 26, (-0.4).sp),
    titleS = style(manrope, FontWeight.Bold, 16, 22, (-0.1).sp),
    bodyL = style(manrope, FontWeight.Normal, 16, 26),
    bodyM = style(manrope, FontWeight.Medium, 14, 21),
    bodyS = style(manrope, FontWeight.Normal, 13, 19),
    labelL = style(manrope, FontWeight.Bold, 15, 20),
    labelM = style(manrope, FontWeight.Bold, 13, 18),
    labelS = style(manrope, FontWeight.SemiBold, 11, 14, 0.2.sp),
    monoM = style(mono, FontWeight.Normal, 14, 24),
    monoS = style(mono, FontWeight.Normal, 13, 20),
)

@Composable
internal fun rememberMarkyTypography(): MarkyTypography =
    markyTypography(manropeFontFamily(), jetBrainsMonoFontFamily())
