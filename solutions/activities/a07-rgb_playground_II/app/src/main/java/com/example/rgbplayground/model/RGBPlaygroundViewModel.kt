package com.example.rgbplayground.model

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.example.rgbplayground.data.RGBPlaygroundUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RGBPlaygroundViewModel: ViewModel() {
    // UI state
    private val _uiState = MutableStateFlow(RGBPlaygroundUiState())

    val uiState = _uiState.asStateFlow()
   val colorOptions = listOf(
        "Red",
        "Green",
        "Blue"
    )

    fun updateColor(newColor: String) {
        _uiState.update { currentState ->
            currentState.copy(colorChoice =  currentState.colorChoice.withString(newColor))
        }
    }

    fun updateColor(channel: String, value: Float) {
        _uiState.update { currentState ->
            currentState.copy(colorChoice = currentState.colorChoice.withColorChannel(channel, value))
        }
    }

    fun setDropdownExpanded(isExpanded: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(dropdownExpanded = isExpanded)
        }
    }

    fun setControlsVisible(visible: Boolean){
        _uiState.update { currentState ->
            currentState.copy(controlsVisible = visible)
        }
    }
}