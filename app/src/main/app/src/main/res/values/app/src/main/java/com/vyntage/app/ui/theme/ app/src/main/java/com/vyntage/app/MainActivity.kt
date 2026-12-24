package com.vyntage.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.vyntage.app.camera.CameraScreen
import com.vyntage.app.camera.FrameStudioScreen
import com.vyntage.app.film.FilmLabScreen
import com.vyntage.app.pose.PoseStudioScreen
import com.vyntage.app.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { VyntageTheme { VyntageApp() } }
    }
}

enum class Dest(val route: String, val label: String, val icon: ImageVector, val blurb: String) {
    HOME("home", "Home", Icons.Filled.Home, "Your studio at a glance"),
    CAMERA("camera", "Camera", Icons.Filled.PhotoCamera, "Shoot with exposure and timer control"),
    FRAME("frame", "Frame", Icons.Filled.GridOn, "Composition guides explained"),
    POSE("pose", "Poses", Icons.Filled.Person, "Reference poses by category"),
    FILM("film", "Film Lab", Icons.Filled.Movie, "Vintage and cinematic looks")
}

@Composable
fun VyntageApp() {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route

    BoxWithConstraints(Modifier.fillMaxSize().background(Black)) {
        val wide = maxWidth >= 600.dp   // tablets and unfolded foldables get a rail
        Row(Modifier.fillMaxSize()) {
            if (wide) {
                NavigationRail(containerColor = Black) {
                    Dest.entries.forEach { d ->
                        NavigationRailItem(
                            selected = route == d.route,
                            onClick = { nav.navigateTo(d.route) },
                            icon = { Icon(d.icon, d.label) },
                            label = { Text(d.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = Champagne, selectedTextColor = Champagne,
                                indicatorColor = SurfaceHi,
                                unselectedIconColor = Muted, unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = Black,
                bottomBar = {
                    if (!wide && route != Dest.CAMERA.route) {
                        NavigationBar(containerColor = Surface0) {
                            Dest.entries.forEach { d ->
                                NavigationBarItem(
                                    selected = route == d.route,
                                    onClick = { nav.navigateTo(d.route) },
                                    icon = { Icon(d.icon, d.label) },
                                    label = { Text(d.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Champagne, selectedTextColor = Champagne,
                                        indicatorColor = SurfaceHi,
                                        unselectedIconColor = Muted, unselectedTextColor = Muted
                                    )
                                )
                            }
                        }
                    }
                }
            ) { pad ->
                NavHost(nav, startDestination = Dest.HOME.route, modifier = Modifier.padding(pad)) {
                    composable(Dest.HOME.route) { HomeScreen { nav.navigateTo(it) } }
                    composable(Dest.CAMERA.route) { CameraScreen() }
                    composable(Dest.FRAME.route) { FrameStudioScreen() }
                    composable(Dest.POSE.route) { PoseStudioScreen() }
                    composable(Dest.FILM.route) { FilmLabScreen() }
                }
            }
        }
    }
}

private fun NavHostController.navigateTo(route: String) = navigate(route) {
    popUpTo(graph.startDestinationId) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

@Composable
fun HomeScreen(onOpen: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp)) {
        Text("VYNTAGE", style = MaterialTheme.typography.headlineMedium,
            color = Champagne, letterSpacing = 6.sp)
        Text("See Beyond the Frame.", style = MaterialTheme.typography.bodyLarge,
            color = Ivory.copy(alpha = 0.8f))
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { onOpen(Dest.CAMERA.route) },
            colors = ButtonDefaults.buttonColors(containerColor = Champagne, contentColor = Black),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Open Camera Studio") }
        Spacer(Modifier.height(20.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(160.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(Dest.entries.filter { it != Dest.HOME }) { d ->
                Surface(
                    onClick = { onOpen(d.route) },
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceHi,
                    border = BorderStroke(0.5.dp, Champagne),
                    modifier = Modifier.fillMaxWidth().aspectRatio(1.1f)
                ) {
                    Column(
                        Modifier.padding(16.dp).fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(d.icon, null, tint = Champagne)
                        Column {
                            Text(d.label, color = Ivory, style = MaterialTheme.typography.titleMedium)
                            Text(d.blurb, color = Muted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
