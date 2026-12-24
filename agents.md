# ParallelNotes Android app: agent guide

This repo is only the Android app. The Python pipeline (lecture audio → transcript → diff
against the user's notes) is a separate repo, `nwvbug/parallelnotes-pipeline`.

**Read that repo's `AGENTS.md` before making changes.** It is the full guide to both halves:
rules of engagement, app architecture (§5), canvas memory rules (§5.4), emulator testing
(§5.8) and the multiplatform migration (§5.9). It is normally checked out at
`~/Projects/ParallelNotes`; if it isn't there, ask the owner where it is.

`~/agents/` holds symlinks to the working copies, not separate clones, so an edit through
either path changes the same files:

- `~/agents/android` → `~/AndroidStudioProjects/PenTest` (this repo)
- `~/agents/pipeline` → `~/Projects/ParallelNotes` (the pipeline repo)

Keep detailed documentation in the pipeline repo's `AGENTS.md`, not here, so there is only one
guide to maintain.

## Layout

- `app/`: the Android app. Most UI and canvas code, plus `MainActivity`, is in
  `ui/NoteTakingScreen.kt`; app state and saving are in `ui/NoteViewModel.kt`.
- `shared/`: Kotlin Multiplatform module (Android target only for now). Holds the Markdown,
  table and LaTeX helpers, the fonts and UI icons, and the real unit tests.

The app has no network code and doesn't talk to the pipeline yet.

## Build and test

Run from the repo root, with `JAVA_HOME` set:

```bash
./gradlew assembleDebug                                      # build the debug APK
./gradlew installDebug                                       # install on a device/emulator
./gradlew :shared:testDebugUnitTest :app:testDebugUnitTest   # unit tests
```
