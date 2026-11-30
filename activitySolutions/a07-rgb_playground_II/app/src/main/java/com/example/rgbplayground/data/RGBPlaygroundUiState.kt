package com.example.rgbplayground.data


import androidx.compose.ui.graphics.Color
import com.example.rgbplayground.model.ColorChoice

data class RGBPlaygroundUiState(
    val colorChoice: ColorChoice = ColorChoice(
        name ="Red", color = Color.Red
    ),
    val dropdownExpanded: Boolean = false,
    val controlsVisible: Boolean = true,
)