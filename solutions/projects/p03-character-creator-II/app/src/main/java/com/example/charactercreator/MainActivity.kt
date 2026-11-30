package com.example.charactercreator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.charactercreator.model.CharacterClass
import com.example.charactercreator.ui.ClassSelector
import com.example.charactercreator.ui.theme.CharacterCreatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CharacterCreatorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CharacterCreatorApp(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun CharacterCreatorApp(
    modifier: Modifier = Modifier,
    characterCreatorViewModel: CharacterCreatorViewModel = viewModel(),
) {
    val creator by characterCreatorViewModel.uiState.collectAsState()

    CharacterCreatorScreen(
        creator = creator,
        onNameChange = characterCreatorViewModel::updateName,
        onDescriptionChange = characterCreatorViewModel::updateDescription,
        onClassChange = characterCreatorViewModel::updateClass,
        onStatChange = characterCreatorViewModel::updateStat,
        modifier = modifier,
    )


}

@Preview(showBackground = true)
@Composable
fun CharacterCreatorAppPreview() {
    CharacterCreatorTheme(
        darkTheme = false,
    ) {
        CharacterCreatorApp(
            modifier = Modifier
                .fillMaxSize()
        )
    }
}