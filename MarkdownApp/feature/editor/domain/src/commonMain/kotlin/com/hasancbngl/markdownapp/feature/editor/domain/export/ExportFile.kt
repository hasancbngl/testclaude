package com.hasancbngl.markdownapp.feature.editor.domain.export

/**
 * The file name a note exports to: `<title>.md`.
 *
 * - A blank title uses [untitled] (designs → "Untitled.md").
 * - Characters that common file systems reject (`/ \ : * ? " < > |` and control characters)
 *   become `-`; everything else (spaces, emoji, other scripts) is kept, so importing the file
 *   gives back the same title.
 * - An existing `.md` ending is kept as part of the title, matching the import rule that
 *   strips exactly one `.md`.
 */
fun exportFileName(title: String, untitled: String): String {
    val base = title.ifBlank { untitled }
    val safe = buildString(base.length) {
        for (char in base) append(if (char in ILLEGAL || char.isISOControl()) '-' else char)
    }
    return safe + MARKDOWN_EXTENSION
}

/** The bytes of an exported note: its raw Markdown as UTF-8, without a byte-order mark. */
fun exportBytes(content: String): ByteArray = content.encodeToByteArray()

private const val MARKDOWN_EXTENSION = ".md"
private const val ILLEGAL = "/\\:*?\"<>|"
