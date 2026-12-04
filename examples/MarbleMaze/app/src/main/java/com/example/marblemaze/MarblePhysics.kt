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
    var x = marble.x
    var y = marble.y

    // horizontal
    val proposedX = x + vx * dt
    val nextX = proposedX.coerceIn(
        marble.radius, maze.width - marble.radius
    )

    if (nextX != proposedX ||
        collidesWithAnyWall(nextX, y, marble.radius, maze.walls)
        ){
        vx = 0f
    } else {
        x = nextX
    }

    // vertival
    val proposedY = y + vy * dt
    val nextY = proposedY.coerceIn(
        marble.radius, maze.height - marble.radius
    )

    if (nextY != proposedY ||
        collidesWithAnyWall(x, nextY, marble.radius, maze.walls)
    ){
        vy = 0f
    } else {
        y = nextY
    }

    return marble.copy(
        x = x,
        y = y,
        vx = vx,
        vy = vy,
    )
}

fun hasReachedGoal(marble: Marble, maze: Maze): Boolean {
    val dx = marble.x - maze.goal.position.x
    val dy = marble.y - maze.goal.position.y

    return dx * dx + dy * dy <=
            maze.goal.radius * maze.goal.radius
}

fun hasFallenIntoHole(marble: Marble, maze: Maze) : Boolean =
    maze.holes.any { hole ->
        val dx = marble.x - hole.position.x
        val dy = marble.y - hole.position.y
        dx * dx + dy * dy <= hole.radius * hole.radius
    }

private fun collidesWithAnyWall(
    x: Float,
    y: Float,
    radius: Float,
    walls: List<Wall>
): Boolean = walls.any() { wall ->
    collidesWithWall(x, y, radius, wall)
}

private fun collidesWithWall(
    x: Float,
    y: Float,
    radius: Float,
    wall: Wall,
): Boolean {

    val closestX = x.coerceIn(wall.x, wall.x + wall.width)
    val closestY = y.coerceIn(wall.y, wall.y + wall.height)

    val dx = x - closestX
    val dy = y - closestY

    val distanceSquared = dx * dx + dy * dy

    return distanceSquared < radius * radius
}