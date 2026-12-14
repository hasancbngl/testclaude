package com.hasancbngl.markdownapp.core.designsystem

import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEmpty
import com.hasancbngl.markdownapp.core.designsystem.component.MarkdownFormat
import com.hasancbngl.markdownapp.core.designsystem.component.PinTint
import com.hasancbngl.markdownapp.core.designsystem.icon.MarkyIconShape
import com.hasancbngl.markdownapp.core.designsystem.markdown.MarkdownBlock
import com.hasancbngl.markdownapp.core.designsystem.markdown.markdownBlockGap
import kotlin.test.Test

class PinTintTest {

    @Test
    fun `tints cycle amber then mint then sky`() {
        assertThat((0..5).map(PinTint::forIndex)).containsExactly(
            PinTint.Amber, PinTint.Mint, PinTint.Sky,
            PinTint.Amber, PinTint.Mint, PinTint.Sky,
        )
    }

    @Test
    fun `a negative index still maps to a tint instead of crashing`() {
        // -1 % 3 == -1 would index out of bounds; the cycle wraps backwards instead.
        assertThat(PinTint.forIndex(-1)).isEqualTo(PinTint.Sky)
    }

    @Test
    fun `the largest index maps to a tint`() {
        // Int.MAX_VALUE = 3 * 715827882 + 1
        assertThat(PinTint.forIndex(Int.MAX_VALUE)).isEqualTo(PinTint.Mint)
    }
}

class MarkdownBlockGapTest {

    @Test
    fun `the first block has no top gap`() {
        assertThat(markdownBlockGap(null, MarkdownBlock.Heading1)).isEqualTo(0.dp)
    }

    @Test
    fun `margins collapse to the larger top margin of the next block`() {
        // p (bottom 8) then h2 (top 22) → 22, not 30
        assertThat(markdownBlockGap(MarkdownBlock.Paragraph, MarkdownBlock.Heading2)).isEqualTo(22.dp)
    }

    @Test
    fun `margins collapse to the larger bottom margin of the previous block`() {
        // quote (bottom 14) then p (top 8) → 14
        assertThat(markdownBlockGap(MarkdownBlock.Quote, MarkdownBlock.Paragraph)).isEqualTo(14.dp)
    }
}

class MarkyIconShapeTest {

    @Test
    fun `every icon part has parseable path data`() {
        MarkyIconShape.entries.forEach { shape ->
            shape.parts.forEachIndexed { index, part ->
                assertThat(addPathNodes(part.pathData), name = "${shape.name}[$index]").isNotEmpty()
            }
        }
    }
}

class MarkdownFormatTest {

    @Test
    fun `toolbar buttons follow the designed order`() {
        assertThat(MarkdownFormat.entries).containsExactly(
            MarkdownFormat.Heading,
            MarkdownFormat.Bold,
            MarkdownFormat.Italic,
            MarkdownFormat.BulletedList,
            MarkdownFormat.NumberedList,
            MarkdownFormat.Checklist,
            MarkdownFormat.Quote,
            MarkdownFormat.Code,
            MarkdownFormat.Link,
        )
    }
}
