package com.hasancbngl.markdownapp.feature.notes.domain.samples

import com.hasancbngl.markdownapp.core.domain.locale.DeviceLanguage
import com.hasancbngl.markdownapp.core.domain.note.NoteLocalDataSource
import com.hasancbngl.markdownapp.core.domain.preferences.FirstLaunchPreferences
import com.hasancbngl.markdownapp.core.domain.util.Result
import kotlin.time.Clock
import kotlinx.coroutines.flow.first

/**
 * Adds the sample notes on first launch, once per install, in the device language. They are
 * the user's notes from then on, so they keep that language if the device language changes.
 *
 * Notes are only inserted while storage is still empty, so a launch that inserted them but
 * could not record it (crash, failed write) never adds them a second time: the next launch
 * just records it. If the flag can't be read, nothing happens and the next launch tries again.
 */
class SeedSampleNotes(
    private val notes: NoteLocalDataSource,
    private val preferences: FirstLaunchPreferences,
    private val clock: Clock,
    private val deviceLanguage: DeviceLanguage,
) {
    suspend operator fun invoke() {
        val seeded = preferences.areSampleNotesSeeded()
        if (seeded !is Result.Success || seeded.data) return

        if (notes.observeNotes().first().isEmpty()) {
            val inserted = notes.insertNotes(sampleNoteDrafts(clock.now(), deviceLanguage.current()))
            if (inserted is Result.Error) return
        }
        preferences.setSampleNotesSeeded()
    }
}
