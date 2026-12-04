package com.example.marblemaze

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.marblemaze.ui.theme.MarbleMazeTheme



@Composable
fun MarbleMazeApp(modifier: Modifier = Modifier) {
    val maze = remember { defaultMaze }

    fun newMarble() = Marble(x = maze.start.x, y = maze.start.y)

    var marble by remember { mutableStateOf(newMarble()) }
    var tilt by remember { mutableStateOf(Tilt()) }
    var inputMode by remember { mutableStateOf(InputMode.BUTTONS) }

    var gameStatus by remember { mutableStateOf(GameStatus.PLAYING)}

    fun resetGame() {
        marble = newMarble()
        tilt = Tilt()
        gameStatus = GameStatus.PLAYING
    }
    // DAY 1: After creating GravitySensorInput.kt, connect its callback here.
    if (inputMode == InputMode.GRAVITY) {
        GravitySensorInput(onTiltChange = { newTilt -> tilt = newTilt })
    }

    LaunchedEffect(Unit) {
        var lastFrame = 0L
        while (true) {
            val now = withFrameNanos { it }
            if (lastFrame != 0L && gameStatus == GameStatus.PLAYING) {
                val dt = ((now - lastFrame) / 1_000_000_000f)
                    .coerceIn(0f, 0.05f)
                marble = updateMarble(
                    marble = marble,
                    maze = maze,
                    tilt = tilt,
                    dt = dt
                )

                if (hasFallenIntoHole(marble, maze)) {
                    gameStatus = GameStatus.LOST
                    tilt = Tilt()
                } else if (hasReachedGoal(marble, maze)) {
                    gameStatus = GameStatus.WON
                    tilt = Tilt()
                }
            }
            lastFrame = now
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MazeBoard(
            maze = maze,
            marble = marble,
            modifier = Modifier.weight(1f).fillMaxWidth()
        )

        when (gameStatus) {
            GameStatus.PLAYING -> Unit
            GameStatus.LOST -> Text("You fell into a hole!")
            GameStatus.WON -> Text("Congratulations! You escaped the maze!")
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = {
                inputMode = InputMode.BUTTONS
                tilt = Tilt()
            }) { Text("Buttons") }

            Button(onClick = {
                inputMode = InputMode.GRAVITY
                tilt = Tilt()
            }) { Text("Gravity") }
        }

        Text("Tilt: x = %.2f, y = %.2f".format(tilt.x, tilt.y))

        if (inputMode == InputMode.BUTTONS) {
            MarbleControls(
                onTiltChange = { x, y -> tilt = Tilt(x, y) },
                onReset = { resetGame() }
            )
        } else {
            Button(onClick = { resetGame() }) {
                Text("Reset")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MarbleMazeAppPreview() {
    MarbleMazeTheme {
        MarbleMazeApp()
    }
}
