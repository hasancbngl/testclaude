package com.hasancbngl.markdownapp.feature.editor.presentation.navigation

import assertk.assertThat
import assertk.assertions.containsExactly
import com.hasancbngl.markdownapp.feature.editor.presentation.note.NoteViewModel
import kotlin.test.Test

class NoteRouteTest {

    @Test
    fun `route arguments arrive under the keys the ViewModel reads`() {
        val descriptor = NoteRoute.serializer().descriptor
        val names = (0 until descriptor.elementsCount).map(descriptor::getElementName)
        assertThat(names).containsExactly(NoteViewModel.KEY_ID, NoteViewModel.KEY_START_IN_EDIT)
    }
}
