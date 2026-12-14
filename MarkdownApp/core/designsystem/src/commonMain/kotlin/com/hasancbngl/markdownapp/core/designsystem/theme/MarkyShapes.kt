package com.hasancbngl.markdownapp.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Corner radii (designs/design-system/app.js → RADII). */
object MarkyRadius {
    /** Inline code, search highlight. */
    val xs = 6.dp
    /** Toolbar buttons, menu items, segment, small buttons. */
    val sm = 10.dp
    /** Buttons, icon buttons, search field, snackbar. */
    val md = 14.dp
    /** Note cards, FAB, checklist group, code block, menu. */
    val lg = 18.dp
    /** Pinned cards, formatting toolbar. */
    val xl = 22.dp
    /** Dialog. */
    val xxl = 28.dp
    /** Chips, checkbox, count badge: 50 percent. */
    const val FULL_PERCENT = 50
}

/** Shapes built from [MarkyRadius]. */
object MarkyShapes {
    val xs = RoundedCornerShape(MarkyRadius.xs)
    val sm = RoundedCornerShape(MarkyRadius.sm)
    val md = RoundedCornerShape(MarkyRadius.md)
    val lg = RoundedCornerShape(MarkyRadius.lg)
    val xl = RoundedCornerShape(MarkyRadius.xl)
    val xxl = RoundedCornerShape(MarkyRadius.xxl)
    val full = RoundedCornerShape(MarkyRadius.FULL_PERCENT)
}

/** The 4-point spacing scale (designs/design-system/app.js → SPACE). */
object MarkySpacing {
    val s2 = 2.dp
    val s4 = 4.dp
    val s8 = 8.dp
    val s12 = 12.dp
    val s16 = 16.dp
    val s20 = 20.dp
    val s24 = 24.dp
    val s32 = 32.dp
    val s40 = 40.dp

    /** Screen gutter for lists. */
    val listGutter = s16
    /** Screen gutter for reading text. */
    val readingGutter = s20
}
