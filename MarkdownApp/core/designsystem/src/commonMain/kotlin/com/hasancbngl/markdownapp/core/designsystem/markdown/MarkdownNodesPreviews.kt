package com.hasancbngl.markdownapp.core.designsystem.markdown

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hasancbngl.markdownapp.core.designsystem.component.MarkyText
import com.hasancbngl.markdownapp.core.designsystem.preview.PreviewBothThemes
import com.hasancbngl.markdownapp.core.designsystem.theme.MarkyTheme

private fun a(text: String) = AnnotatedString(text)

@Preview(name = "Headings", widthDp = 360)
@Composable
private fun HeadingsPreview() {
    PreviewBothThemes {
        Column(Modifier.width(320.dp)) {
            MarkdownHeading(a("Heading one"), level = 1)
            Spacer(Modifier.height(markdownBlockGap(MarkdownBlock.Heading1, MarkdownBlock.Heading2)))
            MarkdownHeading(a("Heading two"), level = 2)
            Spacer(Modifier.height(markdownBlockGap(MarkdownBlock.Heading2, MarkdownBlock.Heading3)))
            MarkdownHeading(a("Heading three"), level = 3)
        }
    }
}

@Preview(name = "Inline styles", widthDp = 360)
@Composable
private fun InlinePreview() {
    PreviewBothThemes {
        val styles = MarkyTheme.markdown
        MarkdownParagraph(
            modifier = Modifier.width(320.dp),
            text = buildAnnotatedString {
                append("Plain text with ")
                withStyle(styles.bold) { append("bold") }
                append(", ")
                withStyle(styles.italic) { append("italic") }
                append(", ")
                appendInlineCode("inline code", styles)
                append(" and a ")
                appendLink("https://commonmark.org", styles) { append("web link") }
                append(".")
            },
        )
    }
}

@Preview(name = "Lists", widthDp = 360)
@Composable
private fun ListsPreview() {
    PreviewBothThemes {
        Column(Modifier.width(300.dp)) {
            MarkdownList {
                MarkdownBulletItem(a("Oat milk"))
                MarkdownBulletItem(a("Fruit")) {
                    MarkdownBulletItem(a("Apples"), nested = true)
                    MarkdownBulletItem(a("Lemons"), nested = true)
                }
                MarkdownBulletItem(a("Coffee beans"))
            }
            Spacer(Modifier.height(markdownBlockGap(MarkdownBlock.List, MarkdownBlock.List)))
            MarkdownList {
                MarkdownNumberedItem(1, a("Preheat the oven"))
                MarkdownNumberedItem(2, a("Whisk the eggs"))
                MarkdownNumberedItem(3, a("Bake for 20 minutes"))
            }
        }
    }
}

@Preview(name = "Checklist", widthDp = 360)
@Composable
private fun ChecklistPreview() {
    PreviewBothThemes {
        MarkdownChecklist(Modifier.width(320.dp)) {
            MarkdownChecklistItem(a("Renew passport"), checked = true, onCheckedChange = {})
            MarkdownChecklistItem(a("Call the landlord"), checked = false, onCheckedChange = {})
            MarkdownChecklistItem(a("Book dentist"), checked = false, onCheckedChange = {}, showDivider = false)
        }
    }
}

@Preview(name = "Quote", widthDp = 360)
@Composable
private fun QuotePreview() {
    PreviewBothThemes {
        MarkdownQuote(a("Formatting lives in the text, not in menus."), Modifier.width(320.dp))
    }
}

@Preview(name = "Code block", widthDp = 360)
@Composable
private fun CodeBlockPreview() {
    PreviewBothThemes {
        MarkdownCodeBlock(
            code = "val notes = repo.observeAll()\n    .map { it.sortedBy(Note::pinned) }",
            language = "kotlin",
            onCopyClick = {},
            modifier = Modifier.width(320.dp),
        )
    }
}

@Preview(name = "Code block: no language", widthDp = 360)
@Composable
private fun CodeBlockNoLanguagePreview() {
    PreviewBothThemes {
        MarkdownCodeBlock(code = "code block", language = null, onCopyClick = {}, modifier = Modifier.width(320.dp))
    }
}

@Preview(name = "Edit mode: raw text", widthDp = 360)
@Composable
private fun RawPreview() {
    PreviewBothThemes {
        val raw = MarkyTheme.rawMarkdown
        MarkyText(
            modifier = Modifier.width(320.dp),
            style = MarkyTheme.typography.monoM,
            text = buildAnnotatedString {
                withStyle(raw.syntax) { append("## ") }
                withStyle(raw.heading) { append("Try it") }
                append("\n")
                withStyle(raw.syntax) { append("- [x]") }
                append(" Open this ")
                withStyle(raw.syntax) { append("**") }
                withStyle(raw.bold) { append("note") }
                withStyle(raw.syntax) { append("**") }
                append("\n")
                withStyle(raw.syntax) { append("> ") }
                append("Use ")
                withStyle(raw.syntax) { append("`") }
                withStyle(raw.code) { append("#") }
                withStyle(raw.syntax) { append("`") }
                append(" for ")
                withStyle(raw.syntax) { append("[") }
                append("headings")
                withStyle(raw.syntax) { append("](") }
                withStyle(raw.url) { append("https://x.y") }
                withStyle(raw.syntax) { append(")") }
            },
        )
    }
}
