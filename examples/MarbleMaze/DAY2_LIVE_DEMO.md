# CS 3170 — Marble Maze: Day 2, Collisions and Gameplay

**Live-coding guide · approximately 55 minutes · Kotlin / Jetpack Compose**  
**Goal:** Take the completed Day 1 gravity-controlled maze and make the walls solid, the holes dangerous, and the goal winnable.

This guide follows the **`MarbleMaze_Day1_Completed.zip` checkpoint** and the instructor's uploaded `marblemaze.zip` implementation of wall collisions. The latest hole/goal/reset edits were described in our conversation but **not re-uploaded**; the finished Day 2 checkpoint supplied with this guide reconstructs those edits. Use the current source in Android Studio as the authority if you have subsequently renamed functions.

**Keep in the starter:** `Maze`/walls/holes/start/goal data, `MazeBoard` rendering, the working `GravitySensorInput`, button controls, physics acceleration/friction, and the animation loop. **Today we implement only collision detection and game outcomes.** No new dependencies or permissions are needed.

## Teaching plan

| Time | Live coding | Visible checkpoint |
|---|---|---|
| 0–5 min | Re-run Day 1, demonstrate passing through walls | Explain the problem |
| 5–24 min | Circle–rectangle collision detection; move X and Y separately | Marble stops at walls and slides along them |
| 24–39 min | Game status, reset, and holes | Falling into a hole freezes the marble and displays a message |
| 39–49 min | Detect the goal and show a win | Reaching the green goal wins |
| 49–55 min | Test both input modes, review tradeoffs, preview visual polish | Completed playable game |

If class runs long, finish the **wall collision** code and **hole state** live. The goal uses the same circle-distance calculation and is a good short follow-up or provided checkpoint.

---

## 0. Where we're starting (0–5 minutes)

Open the Day 2 starter. Show the class that the sensor-driven marble moves around the board, but:

- it **passes through interior walls**;
- the black holes and green goal are **drawn only**, with no gameplay consequences;
- Reset returns the marble to `maze.start`.

Review the existing `Maze.kt` model:

```kotlin
// Already supplied: no need to type this in class.
data class Wall(val x: Float, val y: Float, val width: Float, val height: Float)
data class Hole(val position: Position, val radius: Float)
data class Goal(val position: Position, val radius: Float)
```

Each object's geometry uses **logical board coordinates**, not pixels. `MazeBoard` and `MarblePhysics` share this model, so rendering and collision detection agree about where obstacles are located.

**Ask:** *Should collision detection go in `MazeBoard`?* No. `MazeBoard` draws; `MarblePhysics` decides whether movement is allowed.

## 1. Circle–rectangle collision detection (5–13 minutes)

In `MarblePhysics.kt`, **below** `updateMarble()`, add:

```kotlin
private fun collidesWithWall(
    x: Float,
    y: Float,
    radius: Float,
    wall: Wall
): Boolean {
    // Closest point on the rectangular wall to the marble's center.
    val closestX = x.coerceIn(wall.x, wall.x + wall.width)
    val closestY = y.coerceIn(wall.y, wall.y + wall.height)

    val dx = x - closestX
    val dy = y - closestY

    // Compare squared distances; no square root is necessary.
    return dx * dx + dy * dy < radius * radius
}
```

### Draw this on the board

```text
       MARBLE                           RECTANGULAR WALL
         _____
       /       \                   +----------------------+
      |    M----*-------------------|                      |
       \_____/                    |         WALL         |
                                   +----------------------+
           M = marble center
           * = nearest point on wall boundary
           distance M to * compared with marble radius
```

Or draw a single rectangle, one circle near its left side, a dot at the marble's center, a dot on the wall at the nearest point, and a connecting line. The exact test is:

\[
(x-c_x)^2 + (y-c_y)^2 < r^2
\]

`coerceIn(min, max)` returns the nearest value inside an interval. It gives us the **closest point on the wall** independently for X and Y. If the center is less than one radius from that point, the circle intersects the rectangle.

**Ask:** *Why compare squares instead of calculating a square root?* The comparison gives the same answer without calculating `sqrt()`.

Now add the helper that checks all walls:

```kotlin
private fun collidesWithAnyWall(
    x: Float,
    y: Float,
    radius: Float,
    walls: List<Wall>
): Boolean = walls.any { wall ->
    collidesWithWall(x, y, radius, wall)
}
```

`any` stops as soon as one wall collides. We still have not changed movement, so the marble will pass through walls until the next step.

## 2. Block motion one axis at a time (13–24 minutes)

Inside the existing `updateMarble()` in `MarblePhysics.kt`, **keep** the acceleration, damping/friction, speed limit, and small-motion code.

Replace everything starting at the existing comment `// The marble stays inside the board...` (the `proposedX`/`proposedY` section) through its final `return` with:

```kotlin
    var x = marble.x
    var y = marble.y

    // Horizontal movement first.
    val proposedX = x + vx * dt
    val nextX = proposedX.coerceIn(
        marble.radius, maze.width - marble.radius
    )

    if (nextX != proposedX ||
        collidesWithAnyWall(nextX, y, marble.radius, maze.walls)
    ) {
        vx = 0f                 // X motion is blocked.
    } else {
        x = nextX
    }

    // Vertical movement second.
    val proposedY = y + vy * dt
    val nextY = proposedY.coerceIn(
        marble.radius, maze.height - marble.radius
    )

    if (nextY != proposedY ||
        collidesWithAnyWall(x, nextY, marble.radius, maze.walls)
    ) {
        vy = 0f                 // Y motion is blocked.
    } else {
        y = nextY
    }

    return marble.copy(x = x, y = y, vx = vx, vy = vy)
```

**Why not just reject the entire movement?** If we reject both coordinates whenever the marble hits a vertical wall, a diagonal tilt would stop **both** horizontal and vertical movement. By checking axes independently, the marble can slide along the wall.

```text
                         WALL
    diagonal approach   ||||||
               ↘        ||||||
                ○→ X blocked
                ↓        ||||||
            Y continues  ||||||
```

**Checkpoint 1 — Wall sliding:** Run in Buttons mode. Move right into the first wall; the marble stops at the wall. Then press Down; it can move alongside the wall. Repeat with Gravity mode or the emulator's Device Pose controls. The outer board boundaries still apply.

> **Implementation note:** This is a simple discrete, axis-separated response, not a full rigid-body physics engine. With the current limited speed and frame-time clamp it works well for this maze, but it does not guarantee prevention of all tunneling at arbitrarily high speeds.

## 3. Add game states and a shared Reset (24–29 minutes)

Create `GameStatus.kt` in `com.example.marblemaze`:

```kotlin
package com.example.marblemaze

enum class GameStatus {
    PLAYING,
    LOST,
    WON
}
```

In `MarbleMazeApp.kt`, after the existing `marble`, `tilt`, and `inputMode` state declarations, add:

```kotlin
var gameStatus by remember { mutableStateOf(GameStatus.PLAYING) }
```

Keep the existing helper `newMarble()` that uses `maze.start`. Under the state declarations, make one reset function for both input methods:

```kotlin
fun resetGame() {
    marble = newMarble()
    tilt = Tilt()
    gameStatus = GameStatus.PLAYING
}
```

In the Buttons branch, change `onReset` to:

```kotlin
onReset = { resetGame() }
```

In the Gravity branch, change the Reset button to:

```kotlin
Button(onClick = { resetGame() }) {
    Text("Reset")
}
```

**Ask:** *Why track `GameStatus` separately from `Marble`?* Marble describes position/velocity. Game status describes whether movement should still occur.

## 4. Detect falling into a hole (29–39 minutes)

The black holes are **circles**. Unlike wall collision, we don't need a closest point on a rectangle; we compare **two centers**.

Add to `MarblePhysics.kt`, outside `updateMarble()`:

```kotlin
fun hasFallenIntoHole(marble: Marble, maze: Maze): Boolean =
    maze.holes.any { hole ->
        val dx = marble.x - hole.position.x
        val dy = marble.y - hole.position.y
        dx * dx + dy * dy <= hole.radius * hole.radius
    }
```

We count the marble as having entered the hole when **its center reaches the opening**. We deliberately do *not* add the marble's radius to the hole radius; that would trigger when the marble first touches the hole's edge.

Now edit the existing `LaunchedEffect` frame loop in `MarbleMazeApp.kt`. Change:

```kotlin
if (lastFrame != 0L) {
```

to:

```kotlin
if (lastFrame != 0L && gameStatus == GameStatus.PLAYING) {
```

**Immediately after the existing `marble = updateMarble(...)` call**, add:

```kotlin
if (hasFallenIntoHole(marble, maze)) {
    gameStatus = GameStatus.LOST
    tilt = Tilt()
}
```

Keep `lastFrame = now` **outside** the `if`, so elapsed time continues to be tracked even when the game is stopped.

Immediately below `MazeBoard(...)`, before the control buttons, add:

```kotlin
if (gameStatus == GameStatus.LOST) {
    Text("You fell into a hole!")
}
```

**Checkpoint 2 — Hole detection:** Move the marble into the hole at `(1.5, 7)`. The marble freezes and the message appears. Tilting again does not move it. Reset restores `PLAYING` and moves the marble to `maze.start`. Try another hole if time permits.

> The gravity listener may still update the **Tilt display** while the game is over; that's okay. The `PLAYING` condition prevents the game loop from moving the marble. The falling animation will come on Day 3.

## 5. Detect reaching the goal (39–49 minutes)

Add another function to `MarblePhysics.kt`:

```kotlin
fun hasReachedGoal(marble: Marble, maze: Maze): Boolean {
    val dx = marble.x - maze.goal.position.x
    val dy = marble.y - maze.goal.position.y

    return dx * dx + dy * dy <=
        maze.goal.radius * maze.goal.radius
}
```

Extend the hole check in the `LaunchedEffect` loop:

```kotlin
if (hasFallenIntoHole(marble, maze)) {
    gameStatus = GameStatus.LOST
    tilt = Tilt()
} else if (hasReachedGoal(marble, maze)) {
    gameStatus = GameStatus.WON
    tilt = Tilt()
}
```

Replace the temporary LOST-only text below `MazeBoard` with:

```kotlin
when (gameStatus) {
    GameStatus.PLAYING -> Unit
    GameStatus.LOST -> Text("You fell into a hole!")
    GameStatus.WON -> Text("Congratulations! You escaped the maze!")
}
```

**Checkpoint 3 — Win:** Navigate to the green goal at `(8.5, 14.5)` without entering a hole. The game stops and displays a victory message. Reset allows another attempt.

**Ask:** *Why check holes before the goal?* With the current level, they don't overlap, so the order doesn't affect gameplay. If levels ever allow overlapping triggers, the chosen priority will matter.

## 6. Final test and wrap-up (49–55 minutes)

- [ ] Button controls and gravity controls still work.
- [ ] A marble hitting a wall stops on the blocked axis, but can slide on the other.
- [ ] All three holes can trigger `LOST`.
- [ ] The green target triggers `WON`.
- [ ] Once won or lost, the marble stays stationary.
- [ ] Reset in **both** input modes restores the start position and `PLAYING` state.
- [ ] The board edges still stop the marble.

### Explain the separation of responsibilities

```text
         Maze.kt                GravitySensorInput.kt / MarbleControls.kt
     level geometry                          input
           |                                   |
           v                                   v
    MarblePhysics.kt  <------------------- Tilt(x, y)
      movement and                          acceleration
     collision tests
           |
           v
    MarbleMazeApp.kt ---------------------> MazeBoard.kt
      state + outcomes                        rendering
```

Our game mechanics are complete, even if the graphics are simple. The `Maze` tells us **where things are**, `MarblePhysics` updates position and detects geometry, and `MarbleMazeApp` decides **whether we are playing, won, or lost**.

### Day 3 — Visual polish, not new gameplay

Plan Day 3 as a **visual-feedback lesson**:

1. Animate the marble shrinking into a hole instead of instantly freezing.
2. Make the marble look spherical using a radial gradient and highlight.
3. Add simple lighting/shadows or beveled edges to the walls/board.
4. Optionally animate success or draw an overlay for Won/Lost.

The Day 2 code is the stopping point for fully playable mechanics. For Day 3, we can add temporary animation state or an additional `FALLING` phase without changing how the maze is defined.

---

## Instructor rescue notes

- **Short on time?** Provide the two wall-collision helper functions and live-code only the independent X/Y movement; then live-code the hole and goal checks. This keeps the essential geometry visible.
- **Gravity emulator trouble?** Work entirely in Buttons mode. The collision and gameplay logic are independent of the control source.
- **Student code differs from the checkpoint?** Match the function signatures to `updateMarble(marble: Marble, maze: Maze, tilt: Tilt, dt: Float)` from Day 1. The uploaded instructor version used the same signature.
- **Visual polish later:** Don't animate the marble falling or add particle effects today. Keep Day 2 about collision detection and game states.
