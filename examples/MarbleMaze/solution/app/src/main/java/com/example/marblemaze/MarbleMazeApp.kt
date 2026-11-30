package com.example.marblemaze

import android.renderscript.ScriptGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.marblemaze.ui.theme.MarbleMazeTheme

@Composable
fun MarbleMazeApp(modifier: Modifier = Modifier) {
    var maze by remember { mutableStateOf(defaultMaze)}

    var marble by remember {
        mutableStateOf(
            Marble(
                x = maze.start.x,
                y = maze.start.y,
            )
        )
    }

    // simulated gravity direction
    var tilt by remember { mutableStateOf(Tilt()) }

    var inputMode by remember { mutableStateOf(InputMode.BUTTONS)}

    if (inputMode == InputMode.GRAVITY) {
        GravitySensorInput(
            onTiltChange = { newTilt -> tilt = newTilt }
        )
    }

    // game loop
    LaunchedEffect(Unit) {
        var lastFrame = 0L

        while (true) {
            val now = withFrameNanos { it }

            if (lastFrame != 0L) {
                val dt = ((now - lastFrame) / 1_000_000_000f)
                    .coerceIn(0f, 0.05f)

                marble = updateMarble(
                    tilt = tilt,
                    marble = marble,
                    maze = maze,
                    dt = dt
                )
            }

            lastFrame = now


        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MazeBoard(
            marble = marble,
            maze = maze,
            modifier = modifier
                .weight(1f)
                .fillMaxWidth()
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    inputMode = InputMode.BUTTONS
                    tilt = Tilt()
                }
            ) {
                Text("Buttons")
            }
            Button(
                onClick = {
                    inputMode = InputMode.GRAVITY
                    tilt = Tilt()
                }
            ) {
                Text("Gravity")
            }
        }

        Text(
            "Tilt: x = %.2f, y = %.2f".format(
                tilt.x, tilt.y
            )
        )

        if (inputMode == InputMode.BUTTONS) {
            MarbleControls(
                onTiltChange = { tX, tY ->
                    tilt = Tilt(tX, tY)
                },
                onReset = {
                    marble = Marble(x = 1.5f, y = 1.5f)
                    tilt = Tilt()
                }
            )
        } else {
            Button(
                onClick = {
                    marble = Marble(x = 1.5f, y = 1.5f)
                }
            ) {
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