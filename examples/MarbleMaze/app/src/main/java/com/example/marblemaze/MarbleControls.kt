package com.example.marblemaze

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.marblemaze.ui.theme.MarbleMazeTheme

@Composable
fun MarbleControls(
    onTiltChange: (Float, Float) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text("Simulated tilt controls")

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                onTiltChange(0f, -1f)
            }) {
            Text("↑", fontSize = 20.sp)
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    onTiltChange(-1f, 0f)

                }
            ) {
                Text("←", fontSize = 20.sp)
            }

            Button(
                onClick = {
                    onTiltChange(0f, 0f)
                }
            ) {
                Text("Stop", fontSize = 20.sp)
            }

            Button(
                onClick = {
                    onTiltChange(1f, 0f)
                }
            ) {
                Text("→", fontSize = 20.sp)
            }
        }
        Button(onClick = {
            onTiltChange(0f, 1f)
        }) {
            Text("↓", fontSize = 20.sp)
        }

        Button(onClick = onReset

        ) {
            Text("Reset", fontSize = 20.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MarbleControlsPreview() {
    MarbleMazeTheme() {
        MarbleControls(
            onTiltChange = { _, _ -> },
            onReset = {}
        )
    }
}