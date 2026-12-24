package com.vyntage.app.camera

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.MediaStore
import android.view.MotionEvent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.vyntage.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.math.roundToInt

@Composable
fun CameraScreen() {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(context.hasCameraPermission()) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
    }
    if (granted) {
        CameraContent()
    } else {
        Column(
            Modifier.fillMaxSize().background(Black).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("VYNTAGE needs camera access to shoot.", color = Ivory)
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { launcher.launch(Manifest.permission.CAMERA) },
                colors = ButtonDefaults.buttonColors(containerColor = Champagne, contentColor = Black)
            ) { Text("Allow camera") }
        }
    }
}

@Composable
private fun CameraContent() {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    val previewView = remember { PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER } }
    val imageCapture = remember {
        ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
    }
    var lens by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var flash by remember { mutableStateOf(false) }
    var timer by remember { mutableIntStateOf(0) }          // 0, 3 or 10 seconds
    var countdown by remember { mutableIntStateOf(0) }
    var guide by remember { mutableStateOf(Guide.THIRDS) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var ev by remember { mutableFloatStateOf(0f) }

    // (Re)bind the camera whenever the lens changes.
    LaunchedEffect(lens) {
        val provider = context.cameraProvider()
        val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
        provider.unbindAll()
        camera = provider.bindToLifecycle(
            owner, CameraSelector.Builder().requireLensFacing(lens).build(), preview, imageCapture
        )
        ev = 0f
    }
    LaunchedEffect(flash) {
        imageCapture.flashMode = if (flash) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
    }
    LaunchedEffect(ev, camera) {
        camera?.cameraControl?.setExposureCompensationIndex(ev.roundToInt())
    }

    val range = camera?.cameraInfo?.exposureState?.exposureCompensationRange
    val lo = range?.lower ?: 0
    val hi = range?.upper ?: 0

    fun shoot() {
        scope.launch {
            if (timer > 0) {
                for (s in timer downTo 1) { countdown = s; delay(1000) }
                countdown = 0
            }
            savePhoto(context, imageCapture)
        }
    }

    Box(Modifier.fillMaxSize().background(Black)) {
        AndroidView(
            factory = {
                previewView.apply {
                    setOnTouchListener { v, e ->
                        if (e.action == MotionEvent.ACTION_UP) {
                            val point = meteringPointFactory.createPoint(e.x, e.y)
                            camera?.cameraControl?.startFocusAndMetering(
                                FocusMeteringAction.Builder(point).build()
                            )
                            v.performClick()
                        }
                        true
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        FrameOverlay(guide, Modifier.fillMaxSize())

        // Top controls
        Row(
            Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(top = 40.dp, start = 12.dp, end = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { flash = !flash }) {
                Icon(if (flash) Icons.Filled.FlashOn else Icons.Filled.FlashOff, "Flash", tint = Champagne)
            }
            IconButton(onClick = { timer = when (timer) { 0 -> 3; 3 -> 10; else -> 0 } }) {
                Icon(Icons.Filled.Timer, "Timer", tint = if (timer > 0) Champagne else Ivory)
                if (timer > 0) Text("${timer}s", color = Champagne, style = MaterialTheme.typography.labelSmall)
            }
            IconButton(onClick = {
                lens = if (lens == CameraSelector.LENS_FACING_BACK)
                    CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK
            }) { Icon(Icons.Filled.Cameraswitch, "Switch camera", tint = Champagne) }
        }

        if (countdown > 0) {
            Text(
                "$countdown", color = Ivory, style = MaterialTheme.typography.displayLarge,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Bottom controls
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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

            if (hi > lo) {
                Row(Modifier.padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.WbSunny, null, tint = Champagne)
                    Slider(
                        value = ev,
                        onValueChange = { ev = it },
                        valueRange = lo.toFloat()..hi.toFloat(),
                        steps = (hi - lo - 1).coerceAtLeast(0),
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = Champagne, activeTrackColor = Champagne
                        )
                    )
                    Text("%+d".format(ev.roundToInt()), color = Ivory)
                }
            }

            Box(
                Modifier.size(76.dp).border(BorderStroke(3.dp, Champagne), CircleShape)
                    .padding(6.dp).background(Ivory, CircleShape)
                    .then(Modifier.clickableShutter { shoot() })
            )
        }
    }
}

// Helpers -------------------------------------------------------------

private fun Context.hasCameraPermission() =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

private suspend fun Context.cameraProvider(): ProcessCameraProvider =
    suspendCancellableCoroutine { cont ->
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({ cont.resume(future.get()) }, ContextCompat.getMainExecutor(this))
    }

private fun savePhoto(context: Context, imageCapture: ImageCapture) {
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "VYNTAGE_${System.currentTimeMillis()}.jpg")
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/VYNTAGE")
    }
    val options = ImageCapture.OutputFileOptions.Builder(
        context.contentResolver, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values
    ).build()
    imageCapture.takePicture(options, ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                Toast.makeText(context, "Saved to Pictures/VYNTAGE", Toast.LENGTH_SHORT).show()
            }
            override fun onError(exception: ImageCaptureException) {
                Toast.makeText(context, "Capture failed: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
        })
}

private fun Modifier.clickableShutter(onClick: () -> Unit): Modifier =
    this.then(Modifier.clickable(onClick = onClick))
