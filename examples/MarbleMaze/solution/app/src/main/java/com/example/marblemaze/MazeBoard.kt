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

//const val BOARD_WIDTH = 10f
//const val BOARD_HEIGHT = 16f

@Composable
fun MazeBoard(
    maze: Maze,
    marble: Marble,
    modifier: Modifier = Modifier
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
            radius = 0.5f * scale,
            center = boardPoint(maze.goal.position.x, maze.goal.position.y)
        )

        // Marble
        drawCircle(
            color = Color.Gray,
            radius = marble.radius * scale,
            center = boardPoint(marble.x, marble.y)
        )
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