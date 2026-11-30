package com.example.planetexpress

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.planetexpress.ui.PlanetDetailScreen
import com.example.planetexpress.ui.PlanetListScreen
import com.example.planetexpress.ui.PlanetZoomScreen
import com.example.planetexpress.ui.theme.PlanetExpressTheme


enum class PlanetScreen(@param:StringRes val title: Int) {
    List(title = R.string.app_name),
    Detail(title = R.string.planet_details),
    Zoom(title = R.string.zoom)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlanetExpressTheme {
                PlanetApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanetAppBar(
    currentScreen: PlanetScreen,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.planet_express),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),

                )
                Text(stringResource(id = currentScreen.title))
            }
        },
        colors = TopAppBarDefaults.mediumTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = modifier,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back_button)
                    )
                }
            }
        }
    )
}

@Composable
fun PlanetApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController() // add dependency and import
) {

    var currentPlanetId by remember { mutableIntStateOf(0) }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentScreen = PlanetScreen.valueOf(
        backStackEntry?.destination?.route ?: PlanetScreen.List.name
    )
    Scaffold(
        topBar = {
            PlanetAppBar(
                currentScreen = currentScreen,
                canNavigateBack = currentScreen.name != PlanetScreen.List.name,
                navigateUp = { navController.navigateUp() }
            )
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = PlanetScreen.List.name,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(route = PlanetScreen.List.name) {
                PlanetListScreen(
                    onPlanetEntryClicked = {
                        currentPlanetId = it
                        navController.navigate(route = PlanetScreen.Detail.name)
                    }
                )
            }

            composable(route = PlanetScreen.Detail.name) {
                PlanetDetailScreen(
                    planetId = currentPlanetId,
                    onBackClicked = {
                        navController.popBackStack(
                            PlanetScreen.List.name,
                            inclusive = false
                        )
                    },
                    onSwipeBack = {
                        Log.d("PlanetExpress", "onSwipeBack()")
                        navController.popBackStack(
                            PlanetScreen.List.name,
                            inclusive = false
                        )
                    },
                    onPlanetImageClicked = {
                        navController.navigate(route = PlanetScreen.Zoom.name)
                    }
                )
            }

            composable(route = PlanetScreen.Zoom.name) {
                PlanetZoomScreen(
                    planetId = currentPlanetId,
                    onSwipeBack = {
                        navController.popBackStack()
                    },
                    onBackClicked = {
                        navController.popBackStack()
                    }
                )
            }
        }

    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PlanetExpressTheme(
        darkTheme = true
    ) {
        PlanetApp(
            modifier = Modifier
                .fillMaxSize()
                .wrapContentSize(Alignment.Center)
        )
    }
}
