package com.example.rgbplayground.model

import androidx.compose.ui.graphics.Color

data class ColorChoice(
    val name: String,
    val color: Color
) {
    fun withString(newName: String): ColorChoice {
        return copy(
            name = newName,
            color = colorFromString(newName)
        )
    }

    fun withColorChannel (
        channel: String,
        newValue: Float
    ) : ColorChoice {
        val newColor = when (channel.lowercase()) {
            "red" -> color.copy(red = newValue)
            "green" -> color.copy(green = newValue)
            "blue" -> color.copy(blue = newValue)
            else -> color
        }

        return copy(
            name = "Custom",
            color = newColor
        )
    }
}

fun colorFromString(colorName: String): Color {
    return when(colorName.lowercase()) {
        "red" -> Color.Red
        "green" -> Color.Green
        "blue" -> Color.Blue
        else -> Color.Unspecified
    }
}