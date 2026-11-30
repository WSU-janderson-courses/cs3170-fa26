package com.example.rgbplayground

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rgbplayground.model.ColorChoice
import com.example.rgbplayground.model.RGBPlaygroundViewModel
import com.example.rgbplayground.ui.theme.RGBPlaygroundTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RGBPlaygroundTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RGBPlaygroundApp(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun RGBPlaygroundApp(
    rgbPlaygroundViewModel: RGBPlaygroundViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val rgbPlaygroundUiState by rgbPlaygroundViewModel.uiState.collectAsState()


    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(rgbPlaygroundUiState.colorChoice.color)
    ) {
        if (rgbPlaygroundUiState.controlsVisible) {
            RGBPlaygroundControls(
                colorChoice = rgbPlaygroundUiState.colorChoice,
                onColorSelected = rgbPlaygroundViewModel::updateColor,
                updateColorChannel = rgbPlaygroundViewModel::updateColor,
                colorOptions = rgbPlaygroundViewModel.colorOptions,
                dropdownExpanded = rgbPlaygroundUiState.dropdownExpanded,
                setDropdownExpanded = rgbPlaygroundViewModel::setDropdownExpanded,
                modifier = Modifier.align(Alignment.Center).padding(24.dp)
                )
        }

        IconButton(
            onClick = {
                rgbPlaygroundViewModel.setControlsVisible(
                    !rgbPlaygroundUiState.controlsVisible
                )
            },
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            // visibility / expand-collapse icon
            Icon(
                painter = painterResource(R.drawable.palette),
                contentDescription = if (rgbPlaygroundUiState.controlsVisible) {
                    "Hide color controls"
                } else {
                    "Show color controls"
                },
            )
        }
    }

}

@Composable
fun RGBPlaygroundControls(
    colorChoice: ColorChoice,
    onColorSelected: (String) -> Unit,
    updateColorChannel: (String, Float) -> Unit,
    colorOptions: List<String>,
    dropdownExpanded: Boolean,
    setDropdownExpanded: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        tonalElevation = 4.dp,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "RGB Playground",
                fontSize = 30.sp
            )

            ColorSelector(
                selectedColor = colorChoice.name,
                onColorSelected = onColorSelected,
                colorOptions = colorOptions,
            )


            ColorSliders(
                color = colorChoice.color,
                updateColor = updateColorChannel,
            )

            ColorDropdownMenu(
                currentColor = colorChoice.name,
                onColorSelected = onColorSelected,
                isExpanded = dropdownExpanded,
                setExpanded = setDropdownExpanded,
                colorOptions = colorOptions,
            )
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorDropdownMenu(
    currentColor: String,
    onColorSelected: (String) -> Unit,
    isExpanded: Boolean,
    setExpanded: (Boolean) -> Unit,
    colorOptions: List<String>,
    modifier: Modifier = Modifier
) {
    //var isExpanded by remember {mutableStateOf(false)}

    ExposedDropdownMenuBox(
        expanded = isExpanded,
        onExpandedChange = { setExpanded(!isExpanded) },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            readOnly = true,
            value = currentColor,
            label = { Text("Colors") },
            onValueChange = {},
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = isExpanded
                )
            },
            colors = OutlinedTextFieldDefaults.colors(),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { setExpanded(false) }
        ) {
            colorOptions.forEach { color ->
                DropdownMenuItem(
                    text = { Text(text = color) },
                    onClick = {
                        onColorSelected(color)
                        setExpanded(false)
                    }
                )
            }
        }
    }
}

@Composable
fun ColorSelector(
    selectedColor: String,
    onColorSelected: (String) -> Unit,
    colorOptions: List<String>,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
    ) {
        Text(
            text = "Preset Colors",
            style = MaterialTheme.typography.titleMedium
        )
        colorOptions.forEach { color ->
            ColorOption(
                name = color,
                selected = color == selectedColor,
                onClick = { onColorSelected(color) },
            )
        }
    }
}

@Composable
fun ColorOption(
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )

        Text(text = name)
    }
}

@Composable
fun ColorSliders(
    color: Color,
    updateColor: (String, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
    ) {
        Text(
            text = "RGB Values",
            style = MaterialTheme.typography.titleMedium,
        )
        ColorSlider(
            name = "Red",
            value = color.red,
            onValueChange = { newValue -> updateColor("Red", newValue) }
        )

        ColorSlider(
            name = "Green",
            value = color.green,
            onValueChange = { newValue -> updateColor("Green", newValue) }
        )

        ColorSlider(
            name = "Blue",
            value = color.blue,
            onValueChange = { newValue -> updateColor("Blue", newValue) }
        )
    }
}


@Composable
fun ColorSlider(
    name: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(8.dp)
    ) {
        Text(
            text = name,
            modifier = Modifier.width(60.dp)
        )

        Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = String.format("%.2f", value),
            modifier = Modifier.width(48.dp)
        )
    }
}


@Preview(showBackground = true)
@Composable
fun RGBPlaygroundAppPreview() {
    RGBPlaygroundTheme {
        RGBPlaygroundApp(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        )
    }
}