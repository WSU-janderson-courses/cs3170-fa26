# CS 3170 — Marble Maze: Day 3, Animation and Visual Effects

**Starting point:** Playable maze with gravity/button controls, wall collisions, holes, goal detection, `GameStatus` (`PLAYING`, `LOST`, `WON`), and a shared `resetGame()` function.  

**Today:** animate a marble falling into a hole; shade the marble to look metallic; give the walls simple highlights and shadows.

---

## Objectives

By the end of the demo, students should be able to:

- Use `Animatable`, `LaunchedEffect`, and `tween` to animate a value over time.
- Distinguish **physics/game state** from **rendered appearance**.
- Interpolate a position and size as a function of animation progress.
- Use a `Brush.radialGradient`, overlapping circles, and layered rectangles to suggest 3D depth in a 2D Canvas.


---

## 0. Starting checkpoint (0–5 minutes)

Run the Day 2 app and steer the marble into a hole.

**Current behavior:** the marble immediately stops and the app displays **“You fell into a hole!”**.

**Today's desired behavior:**

```text
PLAYING  ──[enter hole]──>  FALLING  ──[animation ends]──>  LOST
                                    ~600 ms
```

**Ask:** *Why not change the marble's actual size or coordinates in our physics model?*

The `Marble` still has its normal radius and coordinates. We will adjust only the position and radius **used when drawing it**. That keeps collision logic separate from visual effects.

## 1. Add a FALLING state and find the hole (5–15 minutes)

### A. GameStatus.kt

Add the intermediate state:

```kotlin
enum class GameStatus {
    PLAYING,
    FALLING,
    LOST,
    WON
}
```

The existing game loop already updates movement only when `gameStatus == GameStatus.PLAYING`, so the ball will stop moving as soon as the state becomes `FALLING`.

### B. MarblePhysics.kt

Our existing `hasFallenIntoHole()` returns only a `Boolean`. For animation, we need the **actual hole** so we know its center.

Replace that function with:

```kotlin
fun findHole(marble: Marble, maze: Maze): Hole? {
    return maze.holes.firstOrNull { hole ->
        val dx = marble.x - hole.position.x
        val dy = marble.y - hole.position.y

        dx * dx + dy * dy <= hole.radius * hole.radius
    }
}
```

This reuses the squared-distance test from Day 2 but returns a `Hole?` instead of `Boolean`.

**Ask:** *What does `firstOrNull` return if the marble has not entered any hole?* (`null`.)

### C. MarbleMazeApp.kt — remember the hole

Add this beside the existing `marble`, `tilt`, `inputMode`, and `gameStatus` state:

```kotlin
var fallingHole by remember { mutableStateOf<Hole?>(null) }
```

In the game loop, replace the old hole test:

```kotlin
if (hasFallenIntoHole(marble, maze)) {
    gameStatus = GameStatus.LOST
    tilt = Tilt()
} else if (hasReachedGoal(marble, maze)) {
    gameStatus = GameStatus.WON
    tilt = Tilt()
}
```

with:

```kotlin
val hole = findHole(marble, maze)

if (hole != null) {
    fallingHole = hole
    gameStatus = GameStatus.FALLING
    tilt = Tilt()
} else if (hasReachedGoal(marble, maze)) {
    gameStatus = GameStatus.WON
    tilt = Tilt()
}
```

The `WON` behavior stays unchanged.

**Checkpoint:** This code will not compile until we handle the new `FALLING` value in the `when (gameStatus)` display later in Step 2. That's a good opportunity to explain why exhaustive `when` statements are helpful.

---

## 2. Animate the fall (15–25 minutes)

### A. MarbleMazeApp.kt — imports

Add:

```kotlin
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
```

`Animatable` stores a value that can change smoothly over time. We will animate a single progress value from **0** (normal marble) to **1** (marble completely gone).

### B. Create animation state

Next to `fallingHole`, add:

```kotlin
val fallProgress = remember { Animatable(0f) }
```

### C. Start animation when the status changes

Put this **after the existing movement `LaunchedEffect(Unit)`**, and before the `Column` UI:

```kotlin
LaunchedEffect(gameStatus) {
    when (gameStatus) {
        GameStatus.FALLING -> {
            fallProgress.snapTo(0f)
            fallProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 600)
            )
            gameStatus = GameStatus.LOST
        }

        GameStatus.PLAYING -> {
            fallProgress.snapTo(0f)
        }

        else -> Unit
    }
}
```

**Explain:**

- `snapTo(0f)` changes the value immediately.
- `animateTo(1f, tween(...))` updates the value over 600 ms and suspends until the animation is finished.
- The state becomes `LOST` **after** the fall animation.
- If the player resets during a fall, the effect keyed by `gameStatus` is canceled and re-launched for `PLAYING`.

### D. Display and reset

Update the status display so it handles all four states:

```kotlin
when (gameStatus) {
    GameStatus.PLAYING -> Unit
    GameStatus.FALLING -> Unit // No message until animation finishes
    GameStatus.LOST -> Text("You fell into a hole!")
    GameStatus.WON -> Text("Congratulations! You escaped the maze!")
}
```

In your existing `resetGame()`, **add**:

```kotlin
fallingHole = null
```

Keep the existing reset code that restores `marble`, `tilt`, and `gameStatus = GameStatus.PLAYING`. The `LaunchedEffect` will reset the animation progress.

> `Animatable` does not require another game loop. Compose runs the value animation; the `Canvas` reads the current value and redraws.

---

## 3. Draw the marble falling into the hole (25–35 minutes)

### A. MazeBoard.kt — accept animation inputs

Change the composable signature to:

```kotlin
@Composable
fun MazeBoard(
    maze: Maze,
    marble: Marble,
    modifier: Modifier = Modifier,
    fallingHole: Hole? = null,
    fallProgress: Float = 0f
) {
    // Existing Canvas code stays here
}
```

### B. MarbleMazeApp.kt — pass the inputs

Find your existing `MazeBoard(...)` call and change it to:

```kotlin
MazeBoard(
    maze = maze,
    marble = marble,
    modifier = Modifier.weight(1f).fillMaxWidth(),
    fallingHole = fallingHole,
    fallProgress = fallProgress.value
)
```

### C. MazeBoard.kt — replace the marble drawing block

At the bottom of the `Canvas`, replace the current flat-gray marble `drawCircle` with:

```kotlin
// Animation progress ranges from 0 (normal) to 1 (gone).
val progress = fallProgress.coerceIn(0f, 1f)

val targetX = fallingHole?.position?.x ?: marble.x
val targetY = fallingHole?.position?.y ?: marble.y

// Move the visual center toward the hole.
val drawX = marble.x + (targetX - marble.x) * progress
val drawY = marble.y + (targetY - marble.y) * progress

// Shrink the visual radius without changing marble.radius.
val drawRadius = marble.radius * (1f - progress)

if (drawRadius > 0f) {
    drawCircle(
        color = Color.Gray,
        radius = drawRadius * scale,
        center = boardPoint(drawX, drawY)
    )
}
```

**Whiteboard sketch — interpolation:**

```text
progress = 0.0       progress = 0.5       progress = 1.0
full-sized marble    smaller marble       marble disappears
at original center   halfway to hole      at hole center
```

You can write the interpolation formula beside it:

```text
position = start + (end - start) * progress
radius   = originalRadius * (1 - progress)
```

**Checkpoint:** Run the app and enter a hole. The ball should move into the hole and shrink over about 600 ms; only then should the loss message appear. Reset should restore a normal-sized marble. Goal detection should still work.

---

## 4. Make the marble metallic (35–45 minutes)

The marble currently looks like a flat gray disk. We'll simulate a light source from the **upper-left** with a radial gradient, a shadow, and a small highlight.

### A. MazeBoard.kt — import a brush

```kotlin
import androidx.compose.ui.graphics.Brush
```

`Offset` should already be imported for `boardPoint()`.

### B. Replace only the `if (drawRadius > 0f)` block

Leave the calculation of `progress`, `drawX`, `drawY`, and `drawRadius` exactly as it is. Replace the gray circle with:

```kotlin
if (drawRadius > 0f) {
    val center = boardPoint(drawX, drawY)
    val radius = drawRadius * scale

    // Dark circle, offset down and right: a simple shadow.
    drawCircle(
        color = Color.Black.copy(
            alpha = 0.25f * (1f - progress)
        ),
        radius = radius,
        center = Offset(
            center.x + radius * 0.2f,
            center.y + radius * 0.25f
        )
    )

    // Place the brightest point toward the upper-left.
    val marbleBrush = Brush.radialGradient(
        colors = listOf(
            Color.White,
            Color(0xFFE0E0E0),
            Color(0xFF9E9E9E),
            Color(0xFF424242)
        ),
        center = Offset(
            center.x - radius * 0.35f,
            center.y - radius * 0.35f
        ),
        radius = radius * 1.5f
    )

    drawCircle(
        brush = marbleBrush,
        radius = radius,
        center = center
    )

    // Small reflected highlight.
    drawCircle(
        color = Color.White.copy(alpha = 0.6f),
        radius = radius * 0.18f,
        center = Offset(
            center.x - radius * 0.35f,
            center.y - radius * 0.35f
        )
    )
}
```

**Ask:** *How many circles are we drawing now, even though the game still has just one `Marble` object?* (Three: shadow, gradient-filled body, and highlight.)

**Checkpoint:** The marble looks rounded and metallic. Since every radius derives from `drawRadius`, the falling animation still shrinks the shadow, body, and highlight together.

---

## 5. Give the walls simple visual depth (45–52 minutes)

We aren't adding true 3D rendering. Instead, we layer flat rectangles to suggest a raised wooden wall.

In `MazeBoard.kt`, locate the existing `maze.walls.forEach { wall -> ... }` block. Replace it with:

```kotlin
maze.walls.forEach { wall ->
    val pos = boardPoint(wall.x, wall.y)
    val width = wall.width * scale
    val height = wall.height * scale
    val depth = 0.12f * scale

    // 1. Shadow: shift the rectangle down and right.
    drawRect(
        color = Color.Black.copy(alpha = 0.3f),
        topLeft = Offset(pos.x + depth, pos.y + depth),
        size = Size(width, height)
    )

    // 2. Main wooden wall.
    drawRect(
        color = Color(0xFF795548),
        topLeft = pos,
        size = Size(width, height)
    )

    // 3. Bright strip on the left side.
    drawRect(
        color = Color(0xFFBCAAA4),
        topLeft = pos,
        size = Size(width * 0.2f, height)
    )

    // 4. Dark strip on the right side.
    drawRect(
        color = Color(0xFF4E342E),
        topLeft = Offset(pos.x + width * 0.85f, pos.y),
        size = Size(width * 0.15f, height)
    )
}
```

**Explain:** Canvas draws in order. Later drawing operations cover earlier ones, so the shadow goes first, then the wall, then the two edge strips.

**Checkpoint:** The walls look raised, and collisions behave exactly as before. We have changed **only drawing code**, not `Maze`, `Wall`, or `MarblePhysics`.

> **Scope note:** This simple version works for horizontal rectangles too, but uses left/right edge strips regardless of orientation. We are intentionally **not** adding horizontal-specific top/bottom highlights or end caps in today's demo.

---

## 6. Final testing and wrap-up (52–55 minutes)

- [ ] The marble moves with button and gravity controls.
- [ ] Wall collisions and sliding still work.
- [ ] Entering a hole changes state `PLAYING → FALLING → LOST`.
- [ ] The marble shrinks and moves toward the center of that hole.
- [ ] Reset restores the marble's full size and initial position.
- [ ] Reaching the goal still produces `WON` (no falling animation).
- [ ] The metallic shading and wall shadows look correct in both the emulator and a physical phone.

### What did we learn?

| Concern | Responsible code | Changed today? |
| --- | --- | --- |
| Accelerometer/gravity input | `GravitySensorInput.kt` | No |
| Motion and wall collisions | `MarblePhysics.kt` | Only `findHole()` return type |
| Game/animation state | `MarbleMazeApp.kt`, `GameStatus.kt` | Yes |
| Drawing | `MazeBoard.kt` | Yes |
| Maze geometry | `Maze.kt` | No |

**Key idea:** In a 2D game, we can create a strong illusion of depth with **animation, gradients, highlights, shadows, and drawing order**. Our gameplay coordinates and physics do not need to change.

## Instructor rescue notes

- **`when` no longer compiles:** Add `GameStatus.FALLING` to the game-status display.
- **`hasFallenIntoHole` unresolved:** Replace its use in the game loop with `findHole()` and check `hole != null`.
- **`Animatable` unresolved:** Confirm Compose Animation Core is available in the app module. If you use the Compose BOM, add `implementation("androidx.compose.animation:animation-core")` to `dependencies` if necessary, without a version on this line.
- **Marble disappears immediately:** Make sure hole detection sets `FALLING`, not `LOST`; assign `LOST` only after `animateTo` completes.
- **Marble doesn't shrink:** Confirm `MazeBoard` receives `fallProgress.value` and uses `drawRadius`, not `marble.radius`, to draw the ball.
- **Marble reappears over the hole:** Make sure `FALLING` completes with status `LOST` and the renderer keeps using the final `fallProgress` value until Reset.
- **Reset fails to restore the marble:** Keep your existing `resetGame()` and add `fallingHole = null`; ensure it sets `gameStatus = GameStatus.PLAYING`.
- **Unexpected movement while falling:** Keep the existing physics-loop condition `gameStatus == GameStatus.PLAYING`.
- **Gradients look odd:** The `radialGradient` center and radius are in **Canvas pixel coordinates**, so use `center` and `radius` from `boardPoint()` and `scale`.
- **Wall appearance looks flat:** Check drawing order; the shadow must be drawn before the main rectangle.

## Optional follow-up (not needed today)

- Tune the animation duration (e.g. 350–900 ms) and shadow opacity.
- Use orientation-aware shading and end caps for horizontal walls.
- Add a small celebration effect when the marble reaches the goal.
- Allow multiple levels using the `Maze` data class.

## Official API references

- [Compose animation quick guide](https://developer.android.com/develop/ui/compose/animation/quick-guide)
- [Animatable API](https://developer.android.com/reference/kotlin/androidx/compose/animation/core/Animatable)
- [Compose brushes and gradients](https://developer.android.com/develop/ui/compose/graphics/draw/brush)
