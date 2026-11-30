package com.example.planetexpress.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.planetexpress.data.planets
import com.example.planetexpress.ui.theme.PlanetExpressTheme

@Composable
fun PlanetZoomScreen(
    planetId: Int,
    onBackClicked: () -> Unit,
    onSwipeBack: () -> Unit
) {
    val planet = planets.firstOrNull { it.id == planetId } ?: return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(onSwipeBack) {
                val edgeWidth = 48.dp.toPx()
                val swipeThreshold = 80.dp.toPx()

                var isEdgeSwipe = false
                var totalDrag = 0f

                detectHorizontalDragGestures(
                    onDragStart = { position ->
                        isEdgeSwipe = position.x < edgeWidth
                        totalDrag = 0f
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        if (isEdgeSwipe) {
                            totalDrag += dragAmount
                        }
                    },
                    onDragEnd = {
                        if (isEdgeSwipe && totalDrag >= swipeThreshold) {
                            onSwipeBack()
                        }
                    },
                    onDragCancel = {
                        isEdgeSwipe = false
                        totalDrag = 0f
                    }

                )

//                detectHorizontalDragGestures { change, dragAmount ->
//                    val startX = change.position.x
//                    if (startX < 30.dp.toPx() && dragAmount > 20) {
//                        onSwipeBack()
//                    }
//                }
            }
    ) {

        ZoomableImage(
            imageId = planet.imageRes,
            contentDescription = planet.name
        )

        Button(
            onClick = onBackClicked,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        ) {
            Text("Back")
        }
    }
}

@Composable
fun ZoomableImage(
    @DrawableRes imageId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier
) {

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(imageId) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(1f, 5f)
                    offset = if (scale >= 1f) offset + pan else Offset.Zero
                }
            }
    )
    {
        Image(
            painter = painterResource(imageId),
            contentDescription = contentDescription,
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
        )
    }
}

@Preview
@Composable
fun ZoomScreenPreview() {
    PlanetExpressTheme {
        PlanetZoomScreen(
            planetId = 2,
            onSwipeBack = {},
            onBackClicked = {})
    }
}
