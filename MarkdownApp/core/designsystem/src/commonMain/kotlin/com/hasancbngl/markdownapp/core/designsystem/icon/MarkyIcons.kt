package com.hasancbngl.markdownapp.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * The Marky icon set (designs/design-system/app.js → ICONS): line icons on a 24 grid with
 * round caps and joins. Paths are copied verbatim from the design.
 *
 * Default stroke is 1.8; Bold and Italic use 2.4 so they read as type. Components that need
 * a different stroke (chips 2.4, mode switch 2.2, checkbox tick 3.2) use [markyIcon].
 */
object MarkyIcons {
    val Search: ImageVector by lazy { MarkyIconShape.Search.toImageVector() }
    val Import: ImageVector by lazy { MarkyIconShape.Import.toImageVector() }
    val Export: ImageVector by lazy { MarkyIconShape.Export.toImageVector() }
    val Plus: ImageVector by lazy { MarkyIconShape.Plus.toImageVector() }
    val Edit: ImageVector by lazy { MarkyIconShape.Edit.toImageVector() }
    val Eye: ImageVector by lazy { MarkyIconShape.Eye.toImageVector() }
    val Back: ImageVector by lazy { MarkyIconShape.Back.toImageVector() }
    val More: ImageVector by lazy { MarkyIconShape.More.toImageVector() }
    val Pin: ImageVector by lazy { MarkyIconShape.Pin.toImageVector() }
    val PinOff: ImageVector by lazy { MarkyIconShape.PinOff.toImageVector() }
    val Trash: ImageVector by lazy { MarkyIconShape.Trash.toImageVector() }
    val Close: ImageVector by lazy { MarkyIconShape.Close.toImageVector() }
    val XCircle: ImageVector by lazy { MarkyIconShape.XCircle.toImageVector() }
    val Alert: ImageVector by lazy { MarkyIconShape.Alert.toImageVector() }
    val Check: ImageVector by lazy { MarkyIconShape.Check.toImageVector() }
    val Heading: ImageVector by lazy { MarkyIconShape.Heading.toImageVector() }
    val Bold: ImageVector by lazy { MarkyIconShape.Bold.toImageVector(BOLD_STROKE) }
    val Italic: ImageVector by lazy { MarkyIconShape.Italic.toImageVector(BOLD_STROKE) }
    val ListBullet: ImageVector by lazy { MarkyIconShape.ListBullet.toImageVector() }
    val ListOrdered: ImageVector by lazy { MarkyIconShape.ListOrdered.toImageVector() }
    val Checklist: ImageVector by lazy { MarkyIconShape.Checklist.toImageVector() }
    val Quote: ImageVector by lazy { MarkyIconShape.Quote.toImageVector() }
    val Code: ImageVector by lazy { MarkyIconShape.Code.toImageVector() }
    val Link: ImageVector by lazy { MarkyIconShape.Link.toImageVector() }
    val File: ImageVector by lazy { MarkyIconShape.File.toImageVector() }

    internal const val DEFAULT_STROKE = 1.8f
    internal const val BOLD_STROKE = 2.4f
}

private val strokeVariants = mutableMapOf<Pair<MarkyIconShape, Float>, ImageVector>()

/** The icon [shape] drawn with a custom [strokeWidth] (in 24-grid units). */
internal fun markyIcon(shape: MarkyIconShape, strokeWidth: Float): ImageVector =
    strokeVariants.getOrPut(shape to strokeWidth) { shape.toImageVector(strokeWidth) }

/** One drawable part of an icon: SVG path data, stroked and/or filled with currentColor. */
internal class IconPart(val pathData: String, val stroked: Boolean = true, val filled: Boolean = false)

private fun circle(cx: Float, cy: Float, r: Float, stroked: Boolean = true, filled: Boolean = false) = IconPart(
    "M${cx - r},${cy}a$r,$r 0 1,0 ${2 * r},0a$r,$r 0 1,0 ${-2 * r},0z",
    stroked = stroked,
    filled = filled,
)

private fun rect(x: Float, y: Float, w: Float, h: Float, rx: Float) = IconPart(
    "M${x + rx},${y}h${w - 2 * rx}a$rx,$rx 0 0 1 $rx,${rx}v${h - 2 * rx}a$rx,$rx 0 0 1 ${-rx},${rx}" +
        "h${-(w - 2 * rx)}a$rx,$rx 0 0 1 ${-rx},${-rx}v${-(h - 2 * rx)}a$rx,$rx 0 0 1 $rx,${-rx}z",
)

private fun path(d: String) = IconPart(d)

internal enum class MarkyIconShape(val parts: List<IconPart>) {
    Search(listOf(circle(11f, 11f, 7f), path("M20 20l-3.5-3.5"))),
    Import(listOf(
        path("M14 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V8z"),
        path("M14 3v5h5M12 11v6M9 14l3 3 3-3"),
    )),
    Export(listOf(path("M12 15V3M7 8l5-5 5 5M5 14v5a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2v-5"))),
    Plus(listOf(path("M12 5v14M5 12h14"))),
    Edit(listOf(path("M4 20h4L19 9l-4-4L4 16v4z"), path("M13.5 6.5l4 4"))),
    Eye(listOf(path("M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12z"), circle(12f, 12f, 3f))),
    Back(listOf(path("M15 5l-7 7 7 7"))),
    More(listOf(
        circle(12f, 5f, 1.4f, stroked = false, filled = true),
        circle(12f, 12f, 1.4f, stroked = false, filled = true),
        circle(12f, 19f, 1.4f, stroked = false, filled = true),
    )),
    Pin(listOf(path("M9 3.5h6l-1 6.5 3.5 3.5h-11L10 10 9 3.5zM12 13.5V21"))),
    PinOff(listOf(path("M9 3.5h6l-1 6.5 3.5 3.5h-11L10 10 9 3.5zM12 13.5V21M3 3l18 18"))),
    Trash(listOf(path("M4 7h16M10 11v6M14 11v6M6 7l1 12a2 2 0 0 0 2 2h6a2 2 0 0 0 2-2l1-12M9 7V4h6v3"))),
    Close(listOf(path("M6 6l12 12M18 6L6 18"))),
    XCircle(listOf(circle(12f, 12f, 9f), path("M15 9l-6 6M9 9l6 6"))),
    Alert(listOf(circle(12f, 12f, 9f), path("M12 7.5v5.5M12 16.5v.01"))),
    Check(listOf(path("M5 12.5l4.5 4.5L19 7.5"))),
    Heading(listOf(path("M6 4v16M18 4v16M6 12h12"))),
    Bold(listOf(path("M7 5h6.5a3.5 3.5 0 0 1 0 7H7zM7 12h7.5a3.5 3.5 0 0 1 0 7H7z"))),
    Italic(listOf(path("M19 4h-9M14 20H5M15 4L9 20"))),
    ListBullet(listOf(
        path("M9 6h11M9 12h11M9 18h11"),
        circle(4.5f, 6f, 1f, filled = true),
        circle(4.5f, 12f, 1f, filled = true),
        circle(4.5f, 18f, 1f, filled = true),
    )),
    ListOrdered(listOf(path("M10 6h11M10 12h11M10 18h11M4 4l1.5-1v6M3.5 14.6a1.4 1.4 0 1 1 2.3 1.1L3.5 19.5H6"))),
    Checklist(listOf(
        rect(3f, 4f, 7f, 7f, 1.5f),
        path("M4.8 7.6l1.4 1.4L8.6 6.3M14 7.5h7M14 17.5h7"),
        rect(3f, 14f, 7f, 7f, 1.5f),
    )),
    Quote(listOf(path("M6 7h4v4c0 3-1.6 5-4 6M14 7h4v4c0 3-1.6 5-4 6"))),
    Code(listOf(path("M8 7l-5 5 5 5M16 7l5 5-5 5"))),
    Link(listOf(path("M10 14a4 4 0 0 0 5.7 0l3-3a4 4 0 0 0-5.7-5.7l-1 1M14 10a4 4 0 0 0-5.7 0l-3 3a4 4 0 0 0 5.7 5.7l1-1"))),
    File(listOf(
        path("M14 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V8z"),
        path("M14 3v5h5M9 13h6M9 17h4"),
    )),
}

private val IconInk = SolidColor(Color.Black)

internal fun MarkyIconShape.toImageVector(strokeWidth: Float = MarkyIcons.DEFAULT_STROKE): ImageVector =
    ImageVector.Builder(
        name = "Marky.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        parts.forEach { part ->
            addPath(
                pathData = addPathNodes(part.pathData),
                fill = if (part.filled) IconInk else null,
                stroke = if (part.stroked) IconInk else null,
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()
