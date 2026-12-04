package com.example.marblemaze


import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.marblemaze.ui.theme.MarbleMazeTheme
import kotlin.math.min
import androidx.compose.ui.graphics.Brush

@Composable
fun MazeBoard(
    maze: Maze,
    marble: Marble,
    modifier: Modifier = Modifier,
    fallingHole: Hole? = null,
    fallProgress: Float = 0f
) {

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Scale the logical board to fit the Canvas.
        val scale = min(
            size.width / maze.width,
            size.height / maze.height
        )

        val boardSize = Size(
            maze.width * scale,
            maze.height * scale
        )

        // Center the board in the available space.
        val origin = Offset(
            (size.width - boardSize.width) / 2f,
            (size.height - boardSize.height) / 2f
        )

        // Convert board coordinates into screen pixels.
        fun boardPoint(x: Float, y: Float) = Offset(
            origin.x + x * scale,
            origin.y + y * scale
        )

        // Background
        drawRect(
            color = Color(0xFFDDD3BC),
            topLeft = origin,
            size = boardSize
        )

        // Border
        drawRect(
            color = Color.DarkGray,
            topLeft = origin,
            size = boardSize,
            style = Stroke(width = 4.dp.toPx())
        )

        maze.holes.forEach { hole ->
            drawCircle(
                color = Color(0xFF212121),
                radius = hole.radius * scale,
                center = boardPoint(
                    hole.position.x,
                    hole.position.y
                )
            )
        }
        // Walls
        maze.walls.forEach { wall ->
            drawRect(
                color = Color(0xFF795548),
                topLeft = boardPoint(wall.x, wall.y),
                size = Size(
                    wall.width * scale,
                    wall.height * scale,
                )
            )
        }
        // Goal
        drawCircle(
            color = Color(0xFF388E3C),
            radius = maze.goal.radius * scale,
            center = boardPoint(maze.goal.position.x, maze.goal.position.y)
        )

        // Marble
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
                radius = drawRadius * scale,
                center = boardPoint(drawX, drawY)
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
    }
}

@Preview(showBackground = true)
@Composable
fun MazeBoardPreview() {
    MarbleMazeTheme() {
        val marbleX = 1.5f
        val marbleY = 1.5f

        MazeBoard(
            maze = defaultMaze,
            marble = Marble(
                x = marbleX,
                y = marbleY,
            ),
        )
    }
}