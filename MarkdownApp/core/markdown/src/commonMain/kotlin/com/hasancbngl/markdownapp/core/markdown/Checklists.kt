package com.hasancbngl.markdownapp.core.markdown

/**
 * Ticks or unticks the checklist marker whose `[` sits at [checkboxOffset] in [source]
 * ([ChecklistItem.checkboxOffset]). `[ ]` becomes `[x]`; `[x]` and `[X]` become `[ ]`.
 * Returns [source] unchanged when no marker is at that offset (for example after the
 * text changed since it was parsed).
 */
fun toggleChecklistItem(source: String, checkboxOffset: Int): String {
    if (checkboxOffset < 0 || checkboxOffset > source.length - 3) return source
    if (source[checkboxOffset] != '[' || source[checkboxOffset + 2] != ']') return source
    val replacement = when (source[checkboxOffset + 1]) {
        ' ' -> 'x'
        'x', 'X' -> ' '
        else -> return source
    }
    return buildString(source.length) {
        append(source, 0, checkboxOffset + 1)
        append(replacement)
        append(source, checkboxOffset + 2, source.length)
    }
}
