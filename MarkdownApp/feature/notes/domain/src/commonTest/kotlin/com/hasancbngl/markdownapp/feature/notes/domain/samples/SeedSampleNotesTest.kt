package com.hasancbngl.markdownapp.feature.notes.domain.samples

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.hasancbngl.markdownapp.core.domain.locale.AppLanguage
import com.hasancbngl.markdownapp.core.domain.preferences.FirstLaunchPreferences
import com.hasancbngl.markdownapp.core.domain.util.DataError
import com.hasancbngl.markdownapp.core.domain.util.EmptyResult
import com.hasancbngl.markdownapp.core.domain.util.Result
import com.hasancbngl.markdownapp.feature.notes.domain.importnote.FakeNoteLocalDataSource
import kotlin.test.Test
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest

class SeedSampleNotesTest {

    private val now = Instant.parse("2026-12-15T12:00:00Z")
    private val clock = object : Clock {
        override fun now() = now
    }

    private class FakePreferences : FirstLaunchPreferences {
        var seeded = false
        var readError: DataError.Local? = null
        var writeError: DataError.Local? = null

        override suspend fun areSampleNotesSeeded(): Result<Boolean, DataError.Local> =
            readError?.let { Result.Error(it) } ?: Result.Success(seeded)

        override suspend fun setSampleNotesSeeded(): EmptyResult<DataError.Local> {
            writeError?.let { return Result.Error(it) }
            seeded = true
            return Result.Success(Unit)
        }
    }

    private val notes = FakeNoteLocalDataSource()
    private val preferences = FakePreferences()
    private var language = AppLanguage.English
    private val seed = SeedSampleNotes(notes, preferences, clock) { language }

    @Test
    fun `first launch adds the designed sample notes with their pins and edit times`() = runTest {
        seed()

        assertThat(notes.storedNotes.map { it.title }).containsExactly(
            "Welcome to Marky", "To-do", "Trip to Lisbon", "Markdown cheat sheet",
            "Reading notes: Deep Work", "Project ideas", "Shakshuka", "Gift ideas",
        )
        assertThat(notes.storedNotes.filter { it.isPinned }.map { it.title }).containsExactly("Welcome to Marky", "To-do")
        assertThat(notes.storedNotes.map { now - it.updatedAt }).containsExactly(
            2.minutes, 1.hours, 3.hours, 5.hours, 26.hours, 3.days + 2.hours, 9.days, 13.days,
        )
        assertThat(notes.storedNotes.all { it.createdAt == it.updatedAt }).isTrue()
        assertThat(preferences.seeded).isTrue()
    }

    @Test
    fun `the welcome note keeps the designed Markdown exactly`() = runTest {
        seed()
        val welcome = notes.storedNotes.first().content
        assertThat(welcome.lines().first()).isEqualTo(
            "Write in **Markdown**, read it *formatted*. Switch to **Preview** to see this note the way it's meant to be read.",
        )
        assertThat(welcome).contains("```kotlin\nfun greet() = \"Hello, Marky\"\n```")
        assertThat(welcome.lines().any { it == "   - like this" }).isTrue()
    }

    @Test
    fun `later launches add nothing even after every note was deleted`() = runTest {
        seed()
        notes.storedNotes.forEach { notes.forceDelete(it.id) }
        seed()
        assertThat(notes.storedNotes).isEmpty()
    }

    @Test
    fun `a failed insert leaves the flag unset so the next launch tries again`() = runTest {
        notes.insertError = DataError.Local.DISK_FULL
        seed()
        assertThat(preferences.seeded).isFalse()

        notes.insertError = null
        seed()
        assertThat(notes.storedNotes).hasSize(8)
    }

    @Test
    fun `when the flag could not be written the next launch records it without duplicating`() = runTest {
        preferences.writeError = DataError.Local.UNKNOWN
        seed()
        preferences.writeError = null
        seed()
        assertThat(notes.storedNotes).hasSize(8)
        assertThat(preferences.seeded).isTrue()
    }

    @Test
    fun `an unreadable flag adds nothing`() = runTest {
        preferences.readError = DataError.Local.UNKNOWN
        seed()
        assertThat(notes.storedNotes).isEmpty()
        assertThat(preferences.seeded).isFalse()
    }

    @Test
    fun `a Turkish device gets the Turkish sample notes`() = runTest {
        language = AppLanguage.Turkish
        seed()

        assertThat(notes.storedNotes.map { it.title }).containsExactly(
            "Marky'ye hoş geldiniz", "Yapılacaklar", "Lizbon gezisi", "Markdown kopya kâğıdı",
            "Okuma notları: Deep Work", "Proje fikirleri", "Şakşuka", "Hediye fikirleri",
        )
        assertThat(notes.storedNotes.first().content).contains("```kotlin\nfun greet() = \"Merhaba, Marky\"\n```")
    }

    @Test
    fun `Turkish sample notes keep the English pins and edit times`() {
        val english = sampleNoteDrafts(now, AppLanguage.English)
        val turkish = sampleNoteDrafts(now, AppLanguage.Turkish)
        assertThat(turkish.map { it.isPinned to it.updatedAt }).isEqualTo(english.map { it.isPinned to it.updatedAt })
    }

    @Test
    fun `Turkish sample notes keep the same Markdown structure as the English ones`() {
        // Each line's leading Markdown marker (heading, list, checkbox, quote, fence) must match.
        val marker = Regex("""^\s*(#+ |- \[[ x]] |- |\d+\. |> |```)?""")
        val english = SAMPLE_NOTES.map { note -> note.content.lines().map { marker.find(it)!!.value } }
        val turkish = SAMPLE_NOTES_TR.map { note -> note.content.lines().map { marker.find(it)!!.value } }
        assertThat(turkish).isEqualTo(english)
    }
}
