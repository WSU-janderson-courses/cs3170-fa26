# CS 3170 — Marble Maze: Day 1, Device Sensors

**Live-coding guide · ~55 minutes · Jetpack Compose / Kotlin**  
**Goal:** Start with a button-controlled marble maze and make the marble roll when we tilt an Android device (or the emulator's virtual device).

This guide is based on the supplied `marblemaze.zip`. The corresponding `MarbleMaze_Day1_Starter.zip` keeps the student's existing board, maze data, buttons, animation loop, and basic physics. **The starter deliberately has no `GravitySensorInput.kt` implementation and no interior wall collisions.** Students will add sensor input today and wall collisions later.

> **Project note:** These ZIP files contain Kotlin source and Compose theme files, **not** a full Android Studio project. Keep your existing `app/build.gradle.kts`, Gradle wrapper, manifest, and resources. See `README.md` in the starter ZIP for installation.

## Objectives

By the end of class, students should be able to:

1. Explain the difference between an accelerometer and a gravity sensor.
2. Request a sensor with `SensorManager` and listen for measurements.
3. Convert measurements into a simple game input (`Tilt`).
4. Register and unregister sensor listeners with the Activity lifecycle.
5. Switch between on-screen buttons and sensor controls without changing game physics.

## Suggested class pacing

| Time | What we do | Checkpoint |
|---|---|---|
| 0–7 min | Run the starter; inspect existing game state and controls | Button mode works; marble passes through interior walls |
| 7–22 min | Create a composable that listens to a sensor | New file compiles |
| 22–30 min | Wire it into the app; inspect raw X/Y/Z in Logcat | Tilting changes logged values |
| 30–45 min | Convert raw values to `Tilt` and update Compose state | Marble rolls when the device tilts |
| 45–52 min | Test button/gravity switching and reset | Both control methods work |
| 52–55 min | Accuracy, lifecycle, privacy, and Day 2 preview | Discussion |

---

## 0. Run the supplied starter (0–7 minutes)

Open the existing **MarbleMaze** Android Studio project with the Day 1 starter source files. Run it on a phone or an emulator.

The following already exists:

| File | Purpose |
|---|---|
| `Maze.kt` | `Position`, `Wall`, `Hole`, `Goal`, and `Maze`, with `defaultMaze` data |
| `Marble.kt` | Marble position, velocity, and radius |
| `Tilt.kt` | Common input representation with `x` and `y` |
| `MazeBoard.kt` | Draws the board, maze walls, holes, goal, and marble |
| `MarbleControls.kt` | Directional buttons, Stop, and Reset |
| `MarblePhysics.kt` | Acceleration, friction, speed limit, and outer-board boundaries |
| `InputMode.kt` | `BUTTONS` and `GRAVITY` modes |
| `MarbleMazeApp.kt` | Holds state, updates the marble each frame, selects input mode |

**Demonstrate:**

- Press **Right**, **Down**, and **Stop**. The marble accelerates and gradually slows down.
- Press **Reset**. The marble returns to the maze's `start` position.
- Press **Gravity**. The marble does **not** move yet: that's what we will implement today.
- The holes and goal are visible but don't trigger a win or loss; the interior walls are visible but don't stop the marble. Those features are for later classes.

**Ask:** *Which part of the code should change when we replace buttons with phone movement?*

The answer should be **only the input source**. Our physics already accepts `Tilt`:

```kotlin
fun updateMarble(
    marble: Marble,
    maze: Maze,
    tilt: Tilt,
    dt: Float
): Marble
```

Our architecture today:

```text
Buttons ──────┐
              ├──> Tilt(x, y) ──> updateMarble() ──> MazeBoard()
Gravity ──────┘        state          physics           graphics
```

## 1. What do motion sensors report? (7–10 minutes)

Android exposes the sensor hardware through `SensorManager`.

- `Sensor.TYPE_ACCELEROMETER`: measures acceleration *including gravity*. Shaking the phone also changes the reading.
- `Sensor.TYPE_GRAVITY`: estimates the direction/magnitude of gravity, making it better for measuring tilt when available.
- We'll prefer **gravity** and fall back to the accelerometer if gravity isn't reported.
- The values are in approximately **m/s²**, not in our game's expected `-1f` to `1f` range.

**Ask:** *Does a sensor need an Android runtime permission?*  
For ordinary gravity and accelerometer readings, **no**. This demo does **not** need the `INTERNET` permission, either.

The app should stay in portrait mode. Its existing manifest may already declare this on `MainActivity`:

```xml
android:screenOrientation="portrait"
```

If not, you can add it to the `<activity>` declaration in `app/src/main/AndroidManifest.xml`. Locking the display does not lock the sensor axes.

## 2. Create GravitySensorInput.kt (10–22 minutes)

Right-click the package `com.example.marblemaze` → **New → Kotlin Class/File → File**, named `GravitySensorInput`.

Start with this version, which logs the sensor values rather than moving the marble. We'll replace the logging with a `Tilt` callback later.

```kotlin
package com.example.marblemaze

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect

@Composable
fun GravitySensorInput(onTiltChange: (Tilt) -> Unit) {
    val context = LocalContext.current

    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    val sensor = remember(sensorManager) {
        sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    if (sensor != null) {
        LifecycleResumeEffect(sensorManager, sensor) {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    Log.d(
                        "MarbleMazeSensor",
                        "x=${event.values[0]}, " +
                        "y=${event.values[1]}, " +
                        "z=${event.values[2]}"
                    )
                }

                override fun onAccuracyChanged(
                    sensor: Sensor?,
                    accuracy: Int
                ) {
                    // We won't use accuracy callbacks today.
                }
            }

            sensorManager.registerListener(
                listener,
                sensor,
                SensorManager.SENSOR_DELAY_GAME
            )

            onPauseOrDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }
}
```

### Explain the important parts

- `LocalContext.current`: provides the Android `Context` needed to retrieve a system service.
- `remember`: avoids looking up the manager and sensor on every recomposition.
- `getDefaultSensor(TYPE_GRAVITY)`: selects a gravity sensor if the device exposes one; `?:` provides the accelerometer fallback.
- `SensorEventListener`: receives readings in `onSensorChanged()`.
- `SENSOR_DELAY_GAME`: asks for frequent updates appropriate for interactive motion; the exact rate varies.
- `LifecycleResumeEffect`: registers the listener while this composable is active **and the Activity is resumed**; `onPauseOrDispose` unregisters it when paused or removed.

**Dependency check:** If `LifecycleResumeEffect` is unresolved, ensure your app includes **AndroidX Lifecycle Runtime Compose** (`androidx.lifecycle:lifecycle-runtime-compose`) at a version compatible with its other Lifecycle dependencies, and sync Gradle. The uploaded ZIP did not contain Gradle files, so this guide doesn't assume a particular version catalog alias.

## 3. Connect the sensor reader and inspect raw values (22–30 minutes)

Open `MarbleMazeApp.kt`. Find the starter's placeholder:

```kotlin
if (inputMode == InputMode.GRAVITY) {
    // TODO: GravitySensorInput(onTiltChange = { newTilt -> tilt = newTilt })
}
```

Replace it with:

```kotlin
if (inputMode == InputMode.GRAVITY) {
    GravitySensorInput(
        onTiltChange = { newTilt -> tilt = newTilt }
    )
}
```

The callback isn't used inside the new sensor composable *yet*, but the listener will now become active when you choose **Gravity**.

**Checkpoint 1 — Logcat:**

1. Run the app; select **Gravity**.
2. Open **Logcat** and filter for `MarbleMazeSensor`.
3. Tilt the physical phone or use emulator **Extended Controls (`...`) → Virtual Sensors → Device Pose**.
4. Observe how X, Y, and Z change. Put the phone flat and see which components approach zero and which approach ±9.8.
5. Switch back to **Buttons**; the sensor composable leaves composition and unregisters the listener.

**Ask:** *Why can't we pass these raw measurements directly into `updateMarble()`?*

The sensor measures acceleration in physical units. The game expects a normalized input direction. Also, the phone's and Canvas's Y axes differ.

## 4. Convert the sensor values into a Tilt object (30–45 minutes)

We're ready to replace logging with movement. Keep the rest of `GravitySensorInput.kt` unchanged.

**Add these imports** near the top:

```kotlin
import androidx.compose.runtime.rememberUpdatedState
import kotlin.math.abs
```

You can remove `import android.util.Log` once it's no longer used.

**Add this line after creating `sensor`:**

```kotlin
val latestCallback = rememberUpdatedState(onTiltChange)
```

This keeps the listener pointing at the latest `onTiltChange` callback after recomposition, without re-registering it.

**Replace the contents of `onSensorChanged()`** with:

```kotlin
override fun onSensorChanged(event: SensorEvent) {
    val x = event.values[0]
    val y = event.values[1]

    // Map phone coordinates to our portrait Canvas coordinates.
    val tiltX = -x / SensorManager.GRAVITY_EARTH
    val tiltY =  y / SensorManager.GRAVITY_EARTH

    // Ignore tiny variations near level; cap extreme inputs.
    fun deadZone(value: Float): Float =
        if (abs(value) < 0.03f) 0f
        else value.coerceIn(-1f, 1f)

    latestCallback.value(
        Tilt(
            x = deadZone(tiltX),
            y = deadZone(tiltY)
        )
    )
}
```

### Why the negative X?

The signs were selected for this app's **portrait orientation** and verified on the instructor's Moto E. In this app, a downward tilt to the right should give a positive game X; a downward tilt toward the bottom should give a positive game Y. If you build a landscape version later, you'll need to revisit the mapping.

### What does the dead zone do?

When the device is approximately level, sensor measurements can vary slightly. Anything with absolute normalized magnitude below `0.03f` becomes zero. Once level, the existing friction code eventually brings the marble to rest.

**Checkpoint 2 — Tilt-controlled marble:**

1. Run the app and choose **Gravity**.
2. The existing `Text("Tilt: ...")` should show changing normalized X and Y values.
3. Tip the phone to the right, left, toward you, and away from you. The marble should roll toward the lowered edge.
4. Put the phone flat. The tilt should approach zero and the marble should slow to a stop.
5. Use the emulator Device Pose controls to test the same behavior.

**Important:** The internal maze walls are intentionally not solid in this Day 1 version. We will implement collision detection on Day 2.

## 5. Verify both control modes (45–52 minutes)

We did **not** change the physics. Both input methods update exactly the same state:

```kotlin
var tilt by remember { mutableStateOf(Tilt()) }
```

Button controls send a `Tilt` value like `(1f, 0f)`; the gravity sensor sends a continuously changing value like `(0.18f, -0.24f)`.

Switching modes resets the current `tilt`:

```kotlin
inputMode = InputMode.BUTTONS  // or GRAVITY
tilt = Tilt()
```

**Checkpoint 3 — Test:**

- [ ] Button controls move the marble exactly as before.
- [ ] Selecting Gravity activates the sensor and hides directional controls.
- [ ] The displayed X/Y values change as you tilt the phone or virtual device.
- [ ] The marble moves in the expected directions.
- [ ] Reset returns to `maze.start`.
- [ ] Switching back to Buttons restores the normal controls.
- [ ] The app still respects the outer board boundary.

If gravity mode shows all zeros, check whether the device reports either `TYPE_GRAVITY` or `TYPE_ACCELEROMETER`, then verify the virtual/physical device is actually being tilted. On a device with neither sensor, the app will keep running but gravity mode will not produce input.

## 6. Wrap up: accuracy, lifecycle, privacy (52–55 minutes)

Discussion prompts:

1. **Accuracy:** Why does a real phone sometimes report small fluctuations while sitting still? What is the purpose of our `0.03f` dead zone?
2. **Choosing sensors:** Why might we prefer gravity to an unfiltered accelerometer for a tilt game?
3. **Lifecycle:** Why unregister a sensor listener when the app is paused or the user switches to button mode?
4. **Privacy:** Ordinary motion sensors don't require a runtime permission, but what might an app infer from detailed movement patterns? What data do we actually need to retain? (This game retains none.)

### Next class: wall collisions

The starter's `MarblePhysics.kt` already applies acceleration, damping, speed limits, and outer-board constraints. We'll add **circle–rectangle collision detection** to prevent the marble from passing through the interior walls, while preserving sliding along walls.

We will **not** touch `GravitySensorInput.kt` again to do that; the separation of input, physics, and graphics is the point.

---

## Instructor notes / rescue plan

- **If coding runs long:** Put the entire sensor reader on screen and focus live coding on the last transformation: raw `event.values` → normalized `Tilt` → the existing game state. That is the central lesson.
- **If students are missing a phone:** Test in the Android emulator with Virtual Sensors / Device Pose. On-screen buttons continue to work if the emulator sensor isn't available.
- **If lifecycle imports fail:** Check `androidx.lifecycle:lifecycle-runtime-compose` in Gradle. The source ZIP intentionally doesn't modify build files.
- **If using the instructor checkpoint:** `MarbleMaze_Day1_Completed.zip` contains the completed Day 1 sensor reader. It intentionally still omits interior wall collision detection, so it is suitable for starting Day 2.
- **Physical-device sanity check:** Your instructor Moto E (`ginna`, Android 10 / API 29) reported both a gravity sensor and an accelerometer, and the input signs/sensitivity were tested successfully there.
