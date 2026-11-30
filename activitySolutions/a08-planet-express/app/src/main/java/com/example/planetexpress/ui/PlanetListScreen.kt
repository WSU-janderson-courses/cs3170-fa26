package com.example.planetexpress.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.planetexpress.data.Planet
import com.example.planetexpress.data.planets
import com.example.planetexpress.ui.theme.PillShape
import com.example.planetexpress.ui.theme.PlanetExpressTheme

@Composable
fun PlanetListScreen(
    onPlanetEntryClicked: (Int) -> Unit,
    modifier: Modifier = Modifier
) {

    LazyColumn(
        modifier = modifier
    ) {
        items(planets) {
            planet ->
            PlanetCard(
                planet = planet,
                onCardClick = {onPlanetEntryClicked(planet.id)},
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }
}

@Composable
fun PlanetCard(
    planet: Planet,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val planetColors = extractPlanetColors(planet)
    Card(
        colors = CardDefaults.cardColors(
            containerColor = planetColors.background,
            contentColor = planetColors.text
        ),
        shape = PillShape,
        elevation = CardDefaults.cardElevation(6.dp),
        modifier = modifier.clickable(
            enabled = true,
            onClick = onCardClick
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .height(height = 102.dp)
                .fillMaxWidth()
        ){
            Image(
                painter = painterResource(id = planet.imageRes),
                contentDescription = planet.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(84.dp)
)
            Text(text = planet.name,
                fontSize = 40.sp,
                modifier = Modifier.padding(start = 24.dp))
        }
    }

}



@Preview
@Composable
fun PlanetCardPreview()
{
    PlanetExpressTheme {
        PlanetCard(
            planet = planets.get(1),
            onCardClick = {}
        )
    }
}

@Preview
@Composable
fun PlanetListPreview()
{
    PlanetExpressTheme {
       PlanetListScreen(
           onPlanetEntryClicked = {}
       )
    }
}