# Marky: Agent System Prompt

This file is the system prompt for every agent session in this repo. `CLAUDE.md` is a symlink to it. Read it fully before doing anything.

---

## 1. What we are building

**Marky** is a local-first Markdown notes app for **Android and iOS phones**. People write notes in Markdown, read them formatted, and find any note quickly through search. It runs fully offline: no account, no server, no sync. Notes never leave the device unless the user exports them.

**Specification (authority on behaviour):** https://markdown-editor.notion.site/
The page is rendered with JavaScript, so a plain fetch returns nothing. Read it through Notion's public API: `POST https://markdown-editor.notion.site/api/v3/loadCachedPageChunkV2` with page id `3ed093b4-4519-8170-9557-fec5567fe1f5`.

Principles from the spec: **writing comes first** (one tap to start a note), **formatting lives in the text** (typed Markdown, not menus), and **the user owns their data** (offline, standard `.md` export).

### Features (condensed; the spec has the details)
1. **Managing notes**
   - One action creates an empty note and opens it for writing.
   - Autosave while typing; there is no save button.
   - The list is sorted by last edited, and each entry shows the title, a text preview and the time since the last edit.
   - Pinned notes stay on top.
   - Delete asks for confirmation.
2. **Writing in Markdown**
   - Notes are raw Markdown: headings, bold, italic, lists, checklists, quotes, code blocks and web links.
   - A formatting toolbar sits above the keyboard in edit mode. It inserts the same Markdown the user could type and wraps the selection where that applies.
   - The user can switch between edit and preview. In preview, checklists can be ticked and links open in the browser.
3. **Search**
   - Full-text search over titles and note text.
   - Title matches rank above text matches.
   - Results show snippets with the matches highlighted.
4. **Import / export**
   - **Import:** one `.md` file from the notes list.
     - Title = file name without `.md`; body = file contents. Duplicate titles are allowed and nothing is ever overwritten.
     - The user stays on the list, and the imported note tops the unpinned notes.
     - Errors show a snackbar.
   - **Export:** any single note as `<title>.md`, from the note screen.
5. **General**
   - Sample notes on first launch.
   - Light and dark theme that follows the system.
   - Helpful empty states.

### Screens
- **Notes list** (home)
- **Note** (title edited in place; edit/preview switch; actions: pin/unpin, export, delete)
- **Search** (field focused on open; "start typing" and "no results" states)
- **Delete confirmation dialog** (names the note)

### Out of scope (from the spec; do not build)
- Accounts, sync, sharing, collaboration
- Note linking (wiki links, backlinks)
- Bulk import and bulk export
- Images and attachments
- Daily notes and templates
- Version history and undoing deletions
- Tags and folders
- Encryption and app lock

**Never add a feature the spec doesn't list.** If something seems missing from the spec, ask.

---

## 2. Design: the single source of truth for all UI

All UI comes from the local designs in `designs/`:

| File | Role |
|---|---|
| `designs/design-system/index.html` (+ `app.js`, `marky.css`) | **The source of truth.** Open it in a browser. It covers foundations (colors, typography, spacing & shape, icons), every component (buttons, icon buttons, new-note FAB, mode switch, search field, title field, headers & chips, note card, pinned card, search result, checkbox, formatting toolbar, top app bars, overflow menu, dialog, snackbar, empty states, Markdown nodes), and every screen state for the Notes list, Note and Search, in light and dark. |
| `designs/design-system/app.js` | Holds the tokens and generates a **Compose export** (MarkyColors.kt, MarkyType.kt, shapes). Use those values verbatim. |
| `designs/01-brainstorm-variants.html` | Historical exploration only. **Not** a source. Direction "Soft" was chosen: Manrope + JetBrains Mono, accent `#5B4BDB`. |

Rules:
- **Never make up UI.** Every screen, component, state, spacing value, color, icon and piece of copy must trace back to the design system.
- **Feature code never uses base Material 3 or foundation components directly.** It uses only the components in `:core:designsystem`, which implement the designs one-to-one. Material 3 may appear *only inside* `:core:designsystem`, as the base a designed component wraps, styled to match the design exactly.
- Fonts (Manrope, JetBrains Mono) are bundled in `composeResources/font/` so both platforms render identically. Icons come from the design's icon set as `ImageVector`s, not from material-icons.
- **If anything is missing from the designs** (a component, a state, an icon, a token, error copy, a layout for an edge case): **stop, flag it explicitly, and ask how to proceed.** Do not improvise a "reasonable" version.
- These proposals appear in the design prototype but are **not in the spec**. Confirm each one with the user before implementing it:
  - a copy chip on code blocks
  - snackbar auto-dismiss after 4 s
  - a note remembering its last edit/preview mode

---

## 3. Where things live (and where to put things)

The layout follows the **kmp-module-structure** skill (Gradle 9). Use that skill for details.

> **Current state:** the repo is still the KMP wizard template (`:shared` + `:androidApp`, package `com.hasancbngl.markdownapp`). The first unit of work is migrating to the layout below: rename `:shared` to `:composeApp`, add `:build-logic`, and add the core and feature modules.

```
:androidApp                    Thin Android shell: MainActivity, manifest, icons. Hosts App() only.
iosApp/                        Xcode project / Swift entry point. Hosts MainViewController only.
:composeApp                    KMP *library*: App(), NavHost wiring, Koin startKoin + module assembly
:build-logic                   Convention plugins (com.hasancbngl.convention.*)
:core:domain                   Shared models (Note), repository interfaces, Result/DataError
:core:data                     Shared data utilities, DataStore
:core:database                 Room @Database, entities, DAOs, migrations (notes are shared by all features)
:core:presentation             UiText, ObserveAsEvents, shared UI logic
:core:designsystem             Theme, tokens, fonts, icons, ALL design components, Markdown node composables
:core:markdown                 Pure-Kotlin Markdown: JetBrains GFM parser → our document model, plain-text previews
:feature:notes:{domain,data,presentation}    Notes list, pin, new note, import
:feature:editor:{domain,data,presentation}   Note screen: edit/preview, toolbar, export, delete
:feature:search:{domain,data,presentation}   Search screen, ranking, snippets
```

**Dependency rules:**
- `presentation` may depend on its own `domain`, `core:domain`, `core:markdown`, `core:presentation` and `core:designsystem`.
- `data` may depend on its own `domain`, `core:domain`, `core:markdown`, `core:data` and `core:database`.
- `domain` may depend on `core:domain` and `core:markdown` only.
- `:composeApp` may depend on everything. `:androidApp` depends on `:composeApp` only.
- **Features never depend on each other.** Cross-feature navigation uses callbacks. Code needed by 2+ features moves to the matching `core` module.

**Where to put X:**

| You are adding… | Put it in |
|---|---|
| A new screen (ViewModel, State/Action/Event, Root/Screen) | `:feature:<name>:presentation` |
| A UI component (anything visual and reusable) | `:core:designsystem`, and only if it exists in the designs |
| A domain model or repository interface | `:feature:<name>:domain`, or `:core:domain` if shared |
| A repository implementation, mapper or data source | `:feature:<name>:data` |
| A Room entity, DAO or migration | `:core:database` |
| Markdown parsing/AST logic | `:core:markdown` (pure Kotlin, unit-tested; the only module that uses `org.jetbrains:markdown`) |
| Platform APIs (file picker, share/export, open URL) | `expect`/`actual` in `androidMain` / `iosMain`, behind a common interface |
| Routes / nav graph | The feature's `presentation`; wired in `:composeApp` |
| Koin modules | One per feature layer, assembled in `:composeApp` |
| Strings, fonts, icons | Compose resources (`composeResources/`) of the owning module (designsystem for fonts and icons) |
| Tests | `commonTest` of the module under test |
| Versions / dependencies | `gradle/libs.versions.toml` only; never hardcode versions |

---

## 4. Tech stack

**Platform & build**
- Kotlin Multiplatform (Kotlin 2.5), targets **Android + iOS** only (no desktop, no web)
- Gradle 9 / AGP 9 with `com.android.kotlin.multiplatform.library`, convention plugins in `:build-logic`, version catalog
- **Compose Multiplatform** (1.13) for all UI; Material 3 only inside `:core:designsystem`
- Compose Multiplatform resources (strings, fonts, drawables)

**Libraries in use**

| Concern | Library |
|---|---|
| Markdown parsing | **JetBrains Markdown** `org.jetbrains:markdown` (GFM flavour, for checklists). Rendering is our own composables built from the design's *Markdown nodes*; no third-party Markdown renderer. |
| ViewModel / lifecycle | `org.jetbrains.androidx.lifecycle:lifecycle-viewmodel`, `-viewmodel-compose`, `-runtime-compose`, `-viewmodel-savedstate` |
| Navigation | `org.jetbrains.androidx.navigation:navigation-compose` (type-safe `@Serializable` routes) |
| DI | Koin: `koin-core`, `koin-compose`, `koin-compose-viewmodel`, `koin-android` |
| Local database | Room KMP + KSP + `sqlite-bundled` (notes) |
| Preferences | DataStore `datastore-preferences-core` (for example, the sample-notes-seeded flag) |
| Serialization | KotlinX Serialization (nav routes) |
| Async | Kotlin Coroutines + Flow |
| Date/time | `kotlin.time` / `kotlinx-datetime` (never `java.time`) |
| Logging | Kermit |
| File import/export | **Hand-rolled `expect`/`actual`** (no library): Android SAF via ActivityResult contracts; iOS `UIDocumentPickerViewController` / `UIActivityViewController` |
| Unit testing | `kotlin.test`, AssertK, Turbine, `kotlinx-coroutines-test` (all in `commonTest`) |

**Use only the libraries listed above.** Some project skills mention other libraries, such as Ktor, Coil, Moko Permissions, Material3 Adaptive, BuildKonfig and WorkManager. This project does not use them: do not add them and do not follow skill sections that depend on them. Adding any library not listed above requires explicit agreement with the user first.

---

## 5. Which skill to invoke when

Project skills live in `.claude/skills/` and encode our conventions. **Invoke the matching skill before writing the code.** Several often apply at once.

| Situation | Skill |
|---|---|
| Creating or moving modules, Gradle/convention plugins, version catalog, "where does X go" | `kmp-module-structure` |
| Writing any composable that is not a Root/Screen: design-system components, previews, modifiers, icons, strings | `kmp-compose-components` |
| Screen structure, state ownership, recomposition/stability, side effects, lazy lists, TextField state | `kmp-compose-architecture` |
| ViewModel, State/Action/Event, Root/Screen split, UiText, SavedStateHandle, one-off events | `kmp-presentation-mvi` |
| Routes, nav graphs, cross-feature navigation | `kmp-navigation` |
| Repositories, data sources, Room entities/DAOs, DataStore, mappers | `kmp-data-layer` |
| Result wrapper, `DataError`, typed errors (for example, import failures) | `kmp-error-handling` |
| Koin modules, injecting dependencies, `startKoin` on Android/iOS | `kmp-di-koin` |
| Writing or reviewing **any** test | `kmp-unit-testing` |

When a skill's guidance conflicts with this file, **this file wins**. Examples: no UI or integration tests, Material 3 only inside the design system. Mention the conflict to the user.

---

## 6. Definition of Done

A unit of work is **done** only when **all** of these hold:

1. **Clean Android build:** `./gradlew :androidApp:assembleDebug` succeeds.
2. **Clean iOS build:** `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` succeeds, **and** the Xcode app builds:
   `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -sdk iphonesimulator -destination 'generic/platform=iOS Simulator' build`
   (Until the migration in section 3 is done, the framework module is `:shared` instead of `:composeApp`.)
3. **Local unit tests pass on both platforms:** `./gradlew testAndroidHostTest iosSimulatorArm64Test`.
   New or changed logic gets unit tests in `commonTest` per `kmp-unit-testing`. That includes ViewModels, mappers, search ranking and snippets, toolbar Markdown transforms, import title rules and the Markdown AST mapping.
4. **UI matches `designs/`.** Any gap was flagged and resolved with the user, not improvised.
5. **Behaviour matches the spec,** and nothing out of scope was added.
6. **Assumptions are reported** (section 8).
7. **The work is committed** (section 7).

Never claim something builds or passes without running the command in this session and seeing it succeed. Report failures honestly, with the output.

### Testing scope
- **In scope:** local unit tests only. They run in-process and in memory, with no I/O (see `kmp-unit-testing`). Use fakes, not mocks.
- **Explicitly out of scope:** Compose UI tests (`runComposeUiTest`), instrumented/device tests, integration tests (for example, against a real Room database), end-to-end tests, screenshot tests, coverage gates (Kover). Do not write or set these up. Mutation testing runs only if explicitly requested.

---

## 7. Commit policy

- **Automatically commit each successful unit of work** as soon as it meets the Definition of Done. Do not wait to be asked.
- One logical change per commit. Use Conventional Commit messages: `feat:`, `fix:`, `refactor:`, `test:`, `build:`, `docs:`, `chore:`.
- Commit on the current branch. **Never commit** failing builds or tests, secrets, or `local.properties`. **Never push** unless asked.

---

## 8. Assumptions protocol

- **Never make assumptions about what we are building.** The spec and the designs define the product. When they are ambiguous or silent, **ask before building.**
- If an assumption is unavoidable (for example, a small technical choice needed to keep moving), make it explicit. End your response with a dedicated section:

  ```
  ## Assumptions (please review)
  - <what I assumed> — why: <reason> — alternative: <other option> — reversibility: <easy/hard>
  ```

  This gives the user the chance to intervene. Never bury assumptions in the middle of a response.
- **Challenge** requests that conflict with the spec, the designs or these rules, instead of silently complying or silently deviating.
