# Marky

A local-first Markdown notes app for Android and iOS, built with Kotlin Multiplatform and Compose Multiplatform.
See [AGENTS.md](./AGENTS.md) for the product scope, architecture rules and Definition of Done.

## Modules

| Module | Role |
|---|---|
| `:androidApp` | Thin Android shell (`MainActivity`) hosting `App()` |
| `iosApp/` | Xcode project hosting `MainViewController` from the `ComposeApp` framework |
| `:composeApp` | KMP library: `App()`, navigation and DI wiring; exports the iOS framework |
| `build-logic/` | Convention plugins (`com.hasancbngl.convention.*`) |
| `:core:domain` | Shared models, repository interfaces, `Result` / `DataError` |
| `:core:data` | Shared data utilities, DataStore |
| `:core:database` | Room database, entities, DAOs |
| `:core:presentation` | `UiText`, `ObserveAsEvents`, shared UI logic |
| `:core:designsystem` | Theme, tokens, fonts, icons and every design component |
| `:feature:{notes,editor,search}:{domain,data,presentation}` | Feature modules |

## Build and test

- Android app: `./gradlew :androidApp:assembleDebug`
- iOS framework: `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64`
- iOS app: open [/iosApp](./iosApp) in Xcode and run it.
- Unit tests (both platforms): `./gradlew testAndroidHostTest iosSimulatorArm64Test`
