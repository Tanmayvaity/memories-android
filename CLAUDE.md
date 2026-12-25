# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Memories is a single-module Android app (Kotlin + Jetpack Compose) for capturing photo/video/journal entries. Compose is the only UI layer — there are no XML view layouts to migrate. Min SDK 31, target/compile SDK 36, Java/JVM 17, AGP 9.

Notable Kotlin compiler flags in `app/build.gradle.kts`: `-Xexplicit-backing-fields` and `-XXLanguage:+ExplicitBackingFields` are enabled — code uses the explicit backing field syntax (`field: T`) for state properties, so don't "fix" these to look like plain Kotlin properties. Note that under AGP 9 the `kotlin { }` and `ksp { }` configuration blocks live **inside `androidComponents { }`**, not at the top level.

## Build & run

The app has **three product flavors on the `backend` dimension: `base`, `firebase` and `springboot`** (see [Flavors](#product-flavors-base--firebase--springboot)). Most variant tasks are therefore flavor-qualified — `installDebug` and `testDebugUnitTest` do **not** exist. Use the Gradle wrapper from the project root:

- `./gradlew assembleBaseDebug` / `assembleFirebaseDebug` / `assembleSpringbootDebug` — build one variant (`assembleDebug` builds all three)
- `./gradlew installBaseDebug` / `installFirebaseDebug` / `installSpringbootDebug` — install on a connected device/emulator
- `./gradlew test` — all JVM unit tests (`app/src/test`); single variant: `:app:testBaseDebugUnitTest`
- Single test: `./gradlew :app:testBaseDebugUnitTest --tests "com.example.memories.SomeTest.someMethod"`
- `./gradlew connectedBaseDebugAndroidTest` — instrumented tests (`app/src/androidTest`)
- `./gradlew :app:lintBaseDebug` — Android lint (bare `lint` runs the default variant)

`local.properties` must exist with an `API_KEY` entry: `app/build.gradle.kts` reads it **unguarded at configuration time**, so a missing file fails every variant before any task runs. This is the known blocker for setting up CI.

`release` build type has `isMinifyEnabled = false`, so R8 keep-rule changes only matter if minification is later enabled.

There is no CI config, no formatter wired into Gradle, and no pre-commit hooks — don't invent commands that aren't here.

## Architecture

MVVM + Clean Architecture (data → domain → presentation) inside a **single `:app` module**. The package layout is the boundary, not Gradle modules:

```
com.example.memories
├── MainActivity, MemoriesApplication, AppNav      # entry points
├── di/AppModule.kt                                # all main-sourceset Hilt providers
├── navigation/                                    # AppNavHost, Screen.kt (type-safe routes), TopLevelNavigation
├── core/
│   ├── data/data_source/{room,alarm,notification,worker,media,graphics}
│   ├── data/repository                            # *RepositoryImpl
│   ├── domain/{model,repository,usecase}          # interfaces + use cases used across features
│   └── presentation/                              # ThemeViewModel, shared Composables
└── feature/feature_<name>/                        # camera, feed, media_edit, memory, notifications, onboarding, other, backup, remote_sync
    ├── data/{data_source,repository,remote}
    ├── domain/{model,repository,usecase}
    └── presentation/{<screen>/, components/, navigation/}
```

### Product flavors (`base` / `firebase` / `springboot`)

- `app/src/main` compiles into every flavor.
- `app/src/remote` is **not a flavor**: it is a shared source dir added to `firebase` and `springboot` in the `sourceSets` block of `app/build.gradle.kts`. It holds the domain, presentation and navigation of `feature_remote_sync`, plus `di/RemoteSyncModule.kt`. It must never import Firebase. Its tests live in `app/src/testRemote` and run for both flavors.
- `app/src/firebase` and `app/src/springboot` hold only `feature_remote_sync/data` (the `RemoteSyncRepository` implementation) and the Hilt module that binds it (`FirebaseModule` / `SpringBootModule`). The `springboot` one covers sign up, sign in, sign out, the username and the display name, and only debug builds have a server: `BACKEND_URL` from `local.properties` (default: the emulator's route to port 8080 on this computer). `app/src/springbootDebug` allows plain HTTP to it.
- `app/src/base` has no remote sync.

`main` references `feature_remote_sync/navigation/RemoteSyncNavGraph.kt` — `createRemoteSyncGraph()` (real graph vs. empty body) and `const val IS_REMOTE_SYNC_ENABLED` (`true` for both remote flavors, `false` in `base`) — so it must exist in `app/src/base` *and* `app/src/remote` with an identical signature. `AppNavHost` always calls the graph; `OtherScreen` and `MemoryItemCard` gate on the constant.

`app/src/firebase` has its own `google-services.json`; `missingGoogleServicesStrategy = IGNORE` lets the other flavors build without one. Firebase dependencies use the `"firebaseImplementation"(...)` configuration, so they are absent from the other flavors.

When adding a flavor-specific capability, define the interface in `core/domain` under `main` and implement it in every flavor — never reference a flavor-only symbol from `main`.

### Things that look wrong but are intentional / load-bearing

- `feature/feature_media_edit/presentatiion/` — typo in the package name, used in imports throughout. Don't rename without updating every import.
- `core/data/data_source/room/Entity/` is capitalized (unlike sibling `dao/`, `mapper/`, etc.).
- Every main-sourceset Hilt binding goes through `di/AppModule.kt` — a single ~570-line `@Module object`. There is no per-feature module split (the only other modules are the `remote`, `firebase` and `springboot` ones). When adding a use case, wire it into the appropriate `*UseCaseWrapper`/`*UseCases` aggregate in `AppModule` rather than injecting individual use cases into ViewModels.
- Use cases are aggregated into wrapper classes (`FeedUseCaseWrapper`, `MediaUseCases`, `CameraUseCases`, `MemoryUseCase`, `SearchUseCase`, `HiddenUseCase`, `NotificationUseCase`, `TagUseCaseWrapper`, `HistoryUseCaseWrapper`, `TagWithMemoryUseCaseWrapper`, `RemoteSyncUseCaseWrapper`). ViewModels inject the wrapper, not the individual use cases.

### Navigation

Type-safe Compose Navigation using `kotlinx.serialization`. Routes are `@Serializable` objects/data classes in `navigation/Screen.kt` (`TopLevelScreen`, `AppScreen`). `AppNavHost.kt` composes per-feature graphs via `createXGraph()` extensions on `NavGraphBuilder` defined under each feature's `presentation/navigation/`. Deep link scheme is `memories://app` (see `Screen.kt` `BASE_URL` and `AndroidManifest.xml`).

Bottom-bar visibility is controlled by `onBottomBarVisibilityChange: (Boolean) -> Unit` plumbed from `AppNav` through every graph — screens that should hide the bar call this in a `LaunchedEffect`.

### Room database

- `MemoryDatabase` (version 11, `core/data/data_source/room/database/`) holds `MemoryEntity`, `MediaEntity`, `TagEntity`, `MemoryTagCrossRef`, `SearchEntity`.
- Migrations 1→2 through 10→11 live in `core/data/data_source/room/migrations/` and are registered in `AppModule.providesMemoryDatabase`. **When bumping `version` on `@Database`, add a new `MEMORY_MIGRATION_N_M` and add it to the `addMigrations(...)` call** — schema dumps in `app/schemas/` are KSP-generated (`room.schemaLocation` arg set in `app/build.gradle.kts`). New enum columns also need a `@TypeConverter` registered in the `@TypeConverters` list on `MemoryDatabase`.
- `memory_for_time_stamp` is a plain date (`LocalDate`, stored as `yyyy-MM-dd` text); `time_stamp` columns are epoch millis.
- DB name is `"memory-db"`. A query callback logs every SQL statement to logcat tag `MemoryDatabase`.

### Background work

Two parallel mechanisms, owned by `MemoryNotificationSchedulerImpl` (`core/data/data_source/notification`):
- **WorkManager** — `OnThisDayNotificationWorker` for the "on this day" memory reminders. App is a `Configuration.Provider` with `HiltWorkerFactory`.
- **AlarmManager** — `AlarmManagerService` + `AlarmReceiver` for precise daily journaling reminders.

Notification channels (`ON_THIS_DAY_CHANNEL`, `DAILY_REMINDER_CHANNEL`) are created in `MemoriesApplication.onCreate()`, which also enables full `StrictMode` detection on debug builds.

### Camera & media editing

- CameraX is wrapped by `feature_camera/data/data_source/CameraManager` → `CameraRepositoryImpl` → `CameraUseCases`. UI state flows from the use cases, not directly from CameraX.
- The media editor uses AGSL shaders. `core/data/data_source/graphics/ShaderPipeLine.kt` + `ShaderStep.kt` compose shader steps; filter shader sources live in `core/data/data_source/media/FilterShaders.kt`. State is per-page (`AdjustState` + `ShaderStep`) — see commit `00ac118` for the model.
- Image loading: Coil 3 with `VideoFrameDecoder` registered in `MemoriesApplication.newImageLoader` so video thumbnails render via the same `AsyncImage` calls as photos.
- `MediaManager.saveToInternalStorage` actually writes to `context.getExternalFilesDir(null)`, not `filesDir`, despite the name.

### Theming

`MainActivity` provides `LocalTheme` (a `compositionLocalOf<Boolean>`) and wraps the nav graph in `MemoriesTheme`. Theme preference is read from `OtherSettingsDatastore` via `ThemeViewModel` / `ThemeUseCase` (Preferences DataStore, not Room). `dynamicColor = false` is hard-coded in `MainActivity`.

### Testing

- **JVM tests** (`app/src/test`) cover repositories, mappers, use cases, paging sources and `ThemeViewModel`. They use MockK (`mockk(relaxed = true)` + `coVerify`), `runTest`, `androidx.paging.testing`, and MockWebServer for the Retrofit sources. `testOptions.unitTests.isReturnDefaultValues = true` is what lets these touch Android stubs; Robolectric is used only by the Room migration test (`MemoryMigration1011Test`) and `SessionDatastoreTest` (`app/src/testSpringboot`).
- ViewModel tests install `MainDispatcherRule` (`app/src/test/java/com/example/memories/util/`) to swap `Dispatchers.Main` for an `UnconfinedTestDispatcher`.
- **Instrumented tests** (`app/src/androidTest`) are DAO/DataStore/MediaManager tests using `@RunWith(AndroidJUnit4::class)` with `Room.inMemoryDatabaseBuilder` — the runner is plain `AndroidJUnitRunner`, there is no Hilt test setup. Shared entity fixtures live in `TestEntities.kt`.
