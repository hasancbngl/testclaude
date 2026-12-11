package com.hasancbngl.markdownapp.core.presentation.util

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEqualTo
import kotlinx.coroutines.test.runTest
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.StringResource
import kotlin.test.Test

@OptIn(InternalResourceApi::class)
class UiTextTest {

    private val greeting = StringResource(id = "string:greeting", key = "greeting", items = emptySet())
    private val farewell = StringResource(id = "string:farewell", key = "farewell", items = emptySet())

    @Test
    fun `dynamic string is returned verbatim without formatting or trimming`() = runTest {
        listOf(
            "",
            "  padded  ",
            "%s and %1\$s",
            "👨‍👩‍👧‍👦 family 👍🏽",
            "مرحبا",
            "# Heading\n- [ ] task",
        ).forEach { value ->
            assertThat(UiText.DynamicString(value).asStringAsync(), name = "value=\"$value\"")
                .isEqualTo(value)
        }
    }

    @Test
    fun `resources with the same id and equal args in new arrays are equal`() {
        val a = UiText.Resource(greeting, arrayOf("notes.pdf", 3))
        val b = UiText.Resource(greeting, arrayOf("notes.pdf", 3))

        assertThat(a).isEqualTo(b)
        assertThat(a.hashCode()).isEqualTo(b.hashCode())
    }

    @Test
    fun `resources with different args are not equal`() {
        assertThat(UiText.Resource(greeting, arrayOf("a.md")))
            .isNotEqualTo(UiText.Resource(greeting, arrayOf("b.md")))
    }

    @Test
    fun `resources with the same args in a different order are not equal`() {
        assertThat(UiText.Resource(greeting, arrayOf("a", "b")))
            .isNotEqualTo(UiText.Resource(greeting, arrayOf("b", "a")))
    }

    @Test
    fun `resources with different ids are not equal`() {
        assertThat(UiText.Resource(greeting)).isNotEqualTo(UiText.Resource(farewell))
    }

    @Test
    fun `a resource never equals a dynamic string`() {
        assertThat<UiText>(UiText.Resource(greeting)).isNotEqualTo(UiText.DynamicString("greeting"))
    }
}
