package com.hasancbngl.markdownapp.feature.notes.domain.samples

import com.hasancbngl.markdownapp.core.domain.locale.AppLanguage
import com.hasancbngl.markdownapp.core.domain.note.NoteDraft
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/** A sample note and how long before the first launch it was "last edited". */
internal data class SampleNote(
    val title: String,
    val content: String,
    val isPinned: Boolean,
    val editedAgo: Duration,
)

/** The sample notes for first launch, as designed (designs → app.js `SAMPLE`). */
internal val SAMPLE_NOTES = listOf(
    SampleNote(
        title = "Welcome to Marky",
        isPinned = true,
        editedAgo = 2.minutes,
        content = """
            Write in **Markdown**, read it *formatted*. Switch to **Preview** to see this note the way it's meant to be read.

            ## Try it
            - [x] Open this note
            - [ ] Tick a box right here in preview
            - [ ] Create your first note

            ## Formatting
            Use `#` for headings, `**` for **bold** and `*` for *italic*.

            1. Lists start with `-` or `1.`
            2. Nest them with two spaces
               - like this

            ### Good to know
            > Formatting lives in the text, not in menus.

            ```kotlin
            fun greet() = "Hello, Marky"
            ```

            Learn more at [commonmark.org](https://commonmark.org).
        """.trimIndent(),
    ),
    SampleNote(
        title = "To-do",
        isPinned = true,
        editedAgo = 1.hours,
        content = """
            - [ ] Call the landlord
            - [ ] Renew passport
            - [x] Buy coffee filters
            - [ ] Book dentist
        """.trimIndent(),
    ),
    SampleNote(
        title = "Trip to Lisbon",
        isPinned = false,
        editedAgo = 3.hours,
        content = """
            ## Packing
            - [x] Passport
            - [x] Charger
            - [ ] Sunscreen

            ## Day 1
            1. Alfama walk
            2. Tram 28 to Graça
            3. Pastéis de nata at Manteigaria

            > Saudade: a longing for something you love that is gone.
        """.trimIndent(),
    ),
    SampleNote(
        title = "Markdown cheat sheet",
        isPinned = false,
        editedAgo = 5.hours,
        content = """
            # Heading 1
            ## Heading 2
            ### Heading 3

            **bold**, *italic*, `inline code`, [a link](https://example.com)

            - bullet
            1. numbered
            - [ ] checklist

            > quote

            ```
            code block
            ```
        """.trimIndent(),
    ),
    SampleNote(
        title = "Reading notes: Deep Work",
        isPinned = false,
        editedAgo = 26.hours,
        content = """
            **Attention residue**: when you switch tasks, part of your attention stays stuck on the previous one.

            - Schedule deep work in blocks of 90 minutes
            - Batch shallow work (email, chat) into fixed slots
            - Shutdown ritual at the end of the day

            > Clarity about what matters provides clarity about what does not.
        """.trimIndent(),
    ),
    SampleNote(
        title = "Project ideas",
        isPinned = false,
        editedAgo = 3.days + 2.hours,
        content = """
            A plant-watering reminder that checks the weather forecast before nagging you.

            ## Other ideas
            - Recipe scaler that converts units
            - Packing list generator for trips
        """.trimIndent(),
    ),
    SampleNote(
        title = "Shakshuka",
        isPinned = false,
        editedAgo = 9.days,
        content = """
            ## Ingredients
            - 1 onion, 2 peppers, 3 garlic cloves
            - 1 tsp cumin, 1 tsp paprika
            - 1 can of tomatoes
            - 6 eggs, feta

            ## Steps
            1. Soften onions and peppers
            2. Add spices and tomatoes, simmer 10 minutes
            3. Crack in the eggs, cover until just set
        """.trimIndent(),
    ),
    SampleNote(
        title = "Gift ideas",
        isPinned = false,
        editedAgo = 13.days,
        content = """
            - Mum: the ceramics class
            - Alex: that vinyl reissue
            - Sam: a good chef's knife
        """.trimIndent(),
    ),
)

/** The sample notes for [language]. */
internal fun sampleNotes(language: AppLanguage): List<SampleNote> = when (language) {
    AppLanguage.English -> SAMPLE_NOTES
    AppLanguage.Turkish -> SAMPLE_NOTES_TR
}

/** The sample notes in [language] as drafts, created and last edited [SampleNote.editedAgo] before [now]. */
internal fun sampleNoteDrafts(now: Instant, language: AppLanguage): List<NoteDraft> = sampleNotes(language).map { sample ->
    val edited = now - sample.editedAgo
    NoteDraft(
        title = sample.title,
        content = sample.content,
        isPinned = sample.isPinned,
        createdAt = edited,
        updatedAt = edited,
    )
}
