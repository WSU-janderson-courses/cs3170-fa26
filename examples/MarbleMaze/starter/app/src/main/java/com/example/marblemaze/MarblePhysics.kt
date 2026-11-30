package com.example.marblemaze

import kotlin.math.abs
import kotlin.math.exp

private const val ACCELERATION = 10f
private const val FRICTION = 2f
private const val MAX_SPEED = 5f

/** Advances the marble by [dt] seconds using logical maze coordinates. */
fun updateMarble(
    marble: Marble,
    maze: Maze,
    tilt: Tilt,
    dt: Float
): Marble {
    // Apply acceleration from button controls (or a sensor later).
    var vx = marble.vx + tilt.x * ACCELERATION * dt
    var vy = marble.vy + tilt.y * ACCELERATION * dt

    // Exponential damping gives consistent behavior across frame rates.
    val damping = exp(-FRICTION * dt)
    vx *= damping
    vy *= damping

    vx = vx.coerceIn(-MAX_SPEED, MAX_SPEED)
    vy = vy.coerceIn(-MAX_SPEED, MAX_SPEED)

    if (tilt.x == 0f && abs(vx) < 0.005f) vx = 0f
    if (tilt.y == 0f && abs(vy) < 0.005f) vy = 0f

    // The marble stays inside the board, but does NOT collide with maze walls yet.
    // Day 2: add circle-rectangle wall collisions and sliding behavior.
    val proposedX = marble.x + vx * dt
    val proposedY = marble.y + vy * dt

    val x = proposedX.coerceIn(marble.radius, maze.width - marble.radius)
    val y = proposedY.coerceIn(marble.radius, maze.height - marble.radius)

    if (x != proposedX) vx = 0f
    if (y != proposedY) vy = 0f

    return marble.copy(x = x, y = y, vx = vx, vy = vy)
}
