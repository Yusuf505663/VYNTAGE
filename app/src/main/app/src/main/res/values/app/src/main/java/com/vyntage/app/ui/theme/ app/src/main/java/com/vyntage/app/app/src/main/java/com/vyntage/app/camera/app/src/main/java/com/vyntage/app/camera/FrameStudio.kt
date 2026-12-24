package com.vyntage.app.camera

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import com.vyntage.app.film.loadBitmap
import com.vyntage.app.ui.theme.*

enum class Guide(val label: String, val desc: String) {
    OFF("Off", "No overlay."),
    THIRDS("Rule of thirds", "Place subjects on the lines or where they cross for natural balance."),
    GOLDEN("Golden ratio", "Divides the frame near 38% and 62%, a softer alternative to thirds."),
    SYMMETRY("Symmetry", "A centre axis for mirrored scenes, architecture and formal portraits."),
    DIAGONAL("Diagonals", "Corner-to-corner lines that help you find leading lines and dynamic angles.")
}

@Composable
fun FrameOverlay(guide: Guide, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val line = Champagne.copy(alpha = 0.75f)
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val sw = with(density) { 1.dp.toPx() }
        fun v(x: Float) = drawLine(line, Offset(x, 0f), Offset(x, h), sw)
        fun hz(y: Float) = drawLine(line, Offset(0f, y), Offset(w, y), sw)
        when (guide) {
            Guide.OFF -> Unit
            Guide.THIRDS -> { v(w / 3); v(w * 2 / 3); hz(h / 3); hz(h * 2 / 3) }
            Guide.GOLDEN -> {
                val p = 0.381966f
                v(w * p); v(w * (1 - p)); hz(h * p); hz(h * (1 - p))
            }
            Guide.SYMMETRY -> { v(w / 2); hz(h / 2) }
            Guide.DIAGONAL -> {
                drawLine(line, Offset(0f, 0f), Offset(w, h), sw)
                drawLine(line, Offset(w, 0f), Offset(0f, h), sw)
            }
        }
    }
}

@Composable
fun FrameStudioScreen() {
    val context = LocalContext.current
    var guide by remember { mutableStateOf(Guide.THIRDS) }
    var uri by remember { mutableStateOf<Uri?>(null) }
    val bitmap by produceState<ImageBitmap?>(null, uri) {
        value = uri?.let { context.loadBitmap(it) }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri = it }
    val bmp = bitmap

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Frame Studio", style = MaterialTheme.typography.headlineSmall, color = Champagne)
        Box(
            Modifier.fillMaxWidth().aspectRatio(4f / 5f)
                .clip(RoundedCornerShape(20.dp)).background(SurfaceHi)
                .border(0.5.dp, Champagne, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (bmp != null) {
                Image(bmp, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Text("Choose a photo to test a composition", color = Muted)
            }
            FrameOverlay(guide, Modifier.fillMaxSize())
        }
        Button(
            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            colors = ButtonDefaults.buttonColors(containerColor = Champagne, contentColor = Black),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Choose photo") }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Guide.entries) { g ->
                FilterChip(
                    selected = guide == g,
                    onClick = { guide = g },
                    label = { Text(g.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Champagne, selectedLabelColor = Black,
                        containerColor = SurfaceHi, labelColor = Ivory
                    )
                )
            }
        }
        Text(guide.desc, color = Ivory.copy(alpha = 0.85f))
    }
}
