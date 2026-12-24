package com.vyntage.app.film

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.vyntage.app.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class Look(val label: String, val sat: Float, val contrast: Float, val warmth: Float) {
    ORIGINAL("Original", 1f, 1f, 0f),
    VINTAGE("Vintage", 0.6f, 1.05f, 0.12f),
    CINEMATIC("Cinematic", 0.85f, 1.2f, -0.06f),
    FADED("Faded", 0.8f, 0.9f, 0.05f),
    MONO("Mono", 0f, 1.15f, 0f)
}

/** Builds the colour matrix for a look plus a fade (0 = none, 1 = maximum lift). */
fun buildMatrix(look: Look, fade: Float): ColorMatrix {
    val m = ColorMatrix().apply { setToSaturation(look.sat) }
    val c = look.contrast
    val base = (1 - c) * 128f
    val rOff = base + look.warmth * 128f
    val bOff = base - look.warmth * 128f
    m.timesAssign(ColorMatrix(floatArrayOf(
        c, 0f, 0f, 0f, rOff,
        0f, c, 0f, 0f, base,
        0f, 0f, c, 0f, bOff,
        0f, 0f, 0f, 1f, 0f
    )))
    val f = fade.coerceIn(0f, 1f)
    m.timesAssign(ColorMatrix(floatArrayOf(
        1 - f, 0f, 0f, 0f, f * 64f,
        0f, 1 - f, 0f, 0f, f * 64f,
        0f, 0f, 1 - f, 0f, f * 64f,
        0f, 0f, 0f, 1f, 0f
    )))
    return m
}

suspend fun Context.loadBitmap(uri: Uri): ImageBitmap? = withContext(Dispatchers.IO) {
    contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = 2 })
    }?.asImageBitmap()
}

@Composable
fun FilmLabScreen() {
    val context = LocalContext.current
    var uri by remember { mutableStateOf<Uri?>(null) }
    var look by remember { mutableStateOf(Look.VINTAGE) }
    var fade by remember { mutableFloatStateOf(0.2f) }
    var showOriginal by remember { mutableStateOf(false) }
    val bitmap by produceState<ImageBitmap?>(null, uri) {
        value = uri?.let { context.loadBitmap(it) }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri = it }
    val bmp = bitmap

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Film Lab", style = MaterialTheme.typography.headlineSmall, color = Champagne)
        Box(
            Modifier.fillMaxWidth().aspectRatio(4f / 5f)
                .clip(RoundedCornerShape(20.dp)).background(SurfaceHi)
                .pointerInput(bmp) {
                    // Press and hold to compare with the original.
                    detectTapGestures(onPress = {
                        showOriginal = true
                        tryAwaitRelease()
                        showOriginal = false
                    })
                },
            contentAlignment = Alignment.Center
        ) {
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = "Photo preview. Hold to compare with original.",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    colorFilter = if (showOriginal) null
                    else ColorFilter.colorMatrix(buildMatrix(look, fade))
                )
            } else {
                Text("Choose a photo to start grading", color = Muted)
            }
        }
        if (bmp != null) {
            Text("Hold the photo to compare with the original.", color = Muted,
                style = MaterialTheme.typography.bodySmall)
        }

        Button(
            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            colors = ButtonDefaults.buttonColors(containerColor = Champagne, contentColor = Black),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Choose photo") }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(Look.entries) { l ->
                FilterChip(
                    selected = look == l,
                    onClick = { look = l },
                    label = { Text(l.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Champagne, selectedLabelColor = Black,
                        containerColor = SurfaceHi, labelColor = Ivory
                    )
                )
            }
        }

        Text("Fade", color = Ivory)
        Slider(
            value = fade,
            onValueChange = { fade = it },
            colors = SliderDefaults.colors(thumbColor = Champagne, activeTrackColor = Champagne)
        )
    }
}
