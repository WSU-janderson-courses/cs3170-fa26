package com.example.marblemaze

import kotlin.math.abs
import kotlin.math.exp

private const val ACCELERATION = 10f
private const val FRICTION = 2f
private const val MAX_SPEED = 5f

fun updateMarble(
    marble: Marble,
    maze: Maze,
    tilt: Tilt,
    dt: Float
): Marble {
    // apply acceleration from the simulated tilt
    var vx = marble.vx + tilt.x * ACCELERATION * dt
    var vy = marble.vy + tilt.y * ACCELERATION * dt

    // gradually slow the marble (friction)
    val damping = exp(-FRICTION * dt)
    vx *= damping
    vy *= damping

    // limit the speed
    vx = vx.coerceIn(-MAX_SPEED, MAX_SPEED)
    vy = vy.coerceIn(-MAX_SPEED, MAX_SPEED)

    // stop very small movements when the board is level
    if (tilt.x == 0f && abs(vx) < 0.005f) vx = 0f
    if (tilt.y == 0f && abs(vy) < 0.005f) vy = 0f

    // update position
    // start with the current position
    var x = marble.x
    var y = marble.y

    // horizontal movement
    val nextX = (x + vx * dt).coerceIn(
        marble.radius,
        maze.width - marble.radius
    )

    if (nextX != x + vx * dt ||
            collidesWithAnyWall(nextX, y, marble.radius, maze.walls)
    ) {
        // horizontal movement is blocked
        vx = 0f
    } else {
        x = nextX
    }

    // vertical movement
    val nextY = (y + vy * dt).coerceIn(
        marble.radius,
        maze.height - marble.radius
    )

    if (nextY != y + vy * dt ||
        collidesWithAnyWall(x, nextY, marble.radius, maze.walls)
    ) {
        // horizontal movement is blocked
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

private fun collidesWithAnyWall(
    x: Float,
    y: Float,
    radius: Float,
    walls: List<Wall>
) : Boolean {
    return walls.any { wall ->
        collidesWithWall(x, y, radius, wall)
    }
}

private fun collidesWithWall(
    x: Float,
    y: Float,
    radius: Float,
    wall: Wall
) : Boolean {
    // find the closest point on the rectangle
    val closestX = x.coerceIn(wall.x, wall.x + wall.width)
    val closestY = y.coerceIn(wall.y, wall.y + wall.height)

    // calculate distance from center to closest point
    val dx = x - closestX
    val dy = y - closestY

    return dx * dx + dy * dy < radius * radius;
}