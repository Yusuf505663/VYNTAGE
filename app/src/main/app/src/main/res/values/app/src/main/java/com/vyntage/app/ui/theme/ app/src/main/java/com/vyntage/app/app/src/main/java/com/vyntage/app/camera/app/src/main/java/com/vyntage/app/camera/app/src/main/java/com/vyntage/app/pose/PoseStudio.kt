package com.vyntage.app.pose

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vyntage.app.ui.theme.*

data class Pose(val name: String, val category: String, val tip: String)

private val poses = listOf(
    Pose("Relaxed stand", "Standing", "Weight on one leg, shoulders loose, chin slightly lowered."),
    Pose("Hand in pocket", "Standing", "One hand in a pocket, the opposite shoulder dropped."),
    Pose("Seated lean", "Sitting", "Lean forward with elbows on knees for an engaged look."),
    Pose("Chair turn", "Sitting", "Sit backwards on a chair and rest arms on the backrest."),
    Pose("Classic headshot", "Portrait", "Angle shoulders about 45 degrees and turn the face to the light."),
    Pose("Over-shoulder", "Portrait", "Glance back over one shoulder with eyes to the lens."),
    Pose("Walking stride", "Street", "Mid-step with natural arm swing. Shoot slightly from low."),
    Pose("Doorway light", "Street", "Stand in a doorway with one shoulder into the light."),
    Pose("Full-length arc", "Full body", "Curve the spine, extend one arm and shift the hips."),
    Pose("Frame within frame", "Full body", "Stand off-centre so the environment frames the subject.")
)

@Composable
fun PoseStudioScreen() {
    val categories = listOf("All") + poses.map { it.category }.distinct()
    var selected by remember { mutableStateOf("All") }
    val favorites = remember { mutableStateListOf<String>() }
    val visible = poses.filter { selected == "All" || it.category == selected }

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Pose Studio", style = MaterialTheme.typography.headlineSmall, color = Champagne)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { c ->
                FilterChip(
                    selected = selected == c,
                    onClick = { selected = c },
                    label = { Text(c) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Champagne, selectedLabelColor = Black,
                        containerColor = SurfaceHi, labelColor = Ivory
                    )
                )
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(200.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(visible) { p ->
                val saved = p.name in favorites
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceHi,
                    border = BorderStroke(0.5.dp, Champagne),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(p.name, color = Ivory, style = MaterialTheme.typography.titleMedium)
                                Text(p.category, color = Champagne, style = MaterialTheme.typography.labelMedium)
                            }
                            IconButton(onClick = {
                                if (saved) favorites.remove(p.name) else favorites.add(p.name)
                            }) {
                                Icon(
                                    if (saved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = if (saved) "Remove from saved" else "Save pose",
                                    tint = Champagne
                                )
                            }
                        }
                        Text(p.tip, color = Muted, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
