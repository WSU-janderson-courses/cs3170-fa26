package com.example.charactercreator

import androidx.lifecycle.ViewModel
import com.example.charactercreator.model.CharacterClass
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CharacterCreatorViewModel : ViewModel() {

    // The ViewModel owns the character data.
    private val _uiState = MutableStateFlow(CharacterCreatorState())

    // Composables can read the state, but cannot assign to it directly.
    val uiState = _uiState.asStateFlow()

    // Example: update one property of the immutable data class.
    fun updateName(newName: String) {
        _uiState.update { current ->
            current.copy(name = newName)
        }
    }

    fun updateDescription(newDescription: String) {
       _uiState.update { currentState ->
           currentState.copy(description = newDescription)
       }
    }

    fun updateClass(newClass: CharacterClass) {
        _uiState.update { currentState ->
            currentState.copy(characterClass = newClass)
        }
    }

    fun updateStat(stat: Stat, delta: Int) {
        // TODO: Update uiState using CharacterCreatorState.updateStats().
        // Do not duplicate the point-allocation rules here.
        _uiState.update { currentState ->
            currentState.updateStats(stat, delta)
        }
    }
}
