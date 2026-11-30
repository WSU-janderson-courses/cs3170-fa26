# Marble Maze — Day 1 source starter

This is a **drop-in Kotlin source starter**, not a complete Gradle/Android Studio project. It was derived from the uploaded `marblemaze.zip`, which contained only Kotlin source files and the Compose theme files.

## Install

1. Open your existing **MarbleMaze** Android Studio project (package `com.example.marblemaze`).
2. Back up or commit your current source first.
3. Copy the `.kt` files from this ZIP's `marblemaze/` directory into your project's existing `app/src/main/java/com/example/marblemaze/` package; copy its `ui/theme/` files into the existing `ui/theme/` package. Allow matching Kotlin files to be replaced. **Delete any previous `GravitySensorInput.kt`** from the project: Day 1 creates it in class.
4. Keep your project's existing Gradle scripts, AndroidManifest.xml, app icons, and other resources unchanged.
5. Run the app. The maze, holes, walls, marble, animation, and button controls should work. It is intentional that the marble passes through the interior walls and that selecting **Gravity** does not move the marble yet.

## Day 1

Follow `DAY1_LIVE_DEMO.md` to create `GravitySensorInput.kt` and connect its callback in `MarbleMazeApp.kt`.

The finished Day 1 version is also available separately for instructor reference.

## Dependencies / device requirements

This starter does not supply or modify Gradle dependencies because no Gradle files were included in the upload. The existing project already uses Jetpack Compose and Material 3. Day 1 uses `androidx.lifecycle.compose.LifecycleResumeEffect`, which requires the `androidx.lifecycle:lifecycle-runtime-compose` dependency compatible with the project's other Lifecycle libraries. If Android Studio cannot resolve that symbol, add the matching Lifecycle Runtime Compose dependency in `app/build.gradle.kts` and sync.

No `INTERNET` permission or runtime permission is needed for the regular gravity and accelerometer sensors. The demo assumes portrait orientation (set on `MainActivity` in `AndroidManifest.xml` if desired). Android 10 / API 29 is sufficient for the APIs used.

## Code boundaries

- `Maze.kt`: the full level's wall, hole, start, and goal data.
- `MazeBoard.kt`: full static rendering, including marble position.
- `MarblePhysics.kt`: button-controlled movement and outer board boundaries. **No interior wall collisions** until Day 2.
- `MarbleControls.kt`: prewritten directional buttons and reset.
- `MarbleMazeApp.kt`: game state, frame loop, input mode UI, and a TODO to connect sensor input.
- `GravitySensorInput.kt`: deliberately absent; Day 1 creates it.

### Checkpoint behavior

**Start:** button mode works; gravity mode is intentionally inert.  
**End of Day 1:** gravity mode responds to phone/emulator tilting, button mode still works.  
**Day 2:** add circle–rectangle wall collisions.  
**Day 3:** enable holes, goal, and win/loss behavior.
