package com.example.charactercreator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.charactercreator.model.CharacterClass
import com.example.charactercreator.ui.ClassSelector
import com.example.charactercreator.ui.theme.CharacterCreatorTheme

@Composable
fun CharacterCreatorScreen(
    creator: CharacterCreatorState,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onClassChange: (CharacterClass) -> Unit,
    onStatChange: (Stat, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // TODO: Move the layout from CharacterCreatorApp here.
    // TODO: Compose CharacterInfoSection and StatAllocationSection.
    Column(
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .padding(8.dp)
            .background(color = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Text(
            text = stringResource(id = R.string.app_name),
            fontSize = 24.sp,
        )

        CharacterInfoSection(
            creator = creator,
            onNameChange = onNameChange,
            onDescriptionChange = onDescriptionChange,
            onClassChange = onClassChange
        )

        StatAllocationSection(
            creator = creator,
            onStatChange = onStatChange,
        )
    }
}

@Composable
fun CharacterInfoSection(
    creator: CharacterCreatorState,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onClassChange: (CharacterClass) -> Unit,
    modifier: Modifier = Modifier
) {
    // TODO: Reuse CharacterTextEntry and ClassSelector.
    Column(
        modifier = modifier
    ) {
        CharacterTextEntry(
            creator = creator,
            onNameChange = onNameChange,
            onDescriptionChange = onDescriptionChange,
        )

        ClassSelector(
            selectedClass = creator.characterClass,
            onClassChange = onClassChange
        )
    }
}

@Composable
fun StatAllocationSection(
    creator: CharacterCreatorState,
    onStatChange: (Stat, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // TODO: Reuse StatButtons and AttributeList.
    // TODO: Show the remaining point total.
    Column(
        modifier = modifier
    ) {
        StatButtons(
            stats = creator.stats,
            onStatChange = onStatChange
        )

        AttributeList(
            character = creator
        )

        Text("Remaining Points: ${creator.remainingPoints}/${CharacterCreatorState.MAX_POINTS}")
    }
}

@Preview(showBackground = true)
@Composable
fun CharacterCreatorScreenPreview() {
    CharacterCreatorTheme(darkTheme = false) {
        CharacterCreatorScreen(
            creator = CharacterCreatorState(),
            onNameChange = {},
            onDescriptionChange = {},
            onClassChange = {},
            onStatChange = { _, _ -> }
        )
    }
}
