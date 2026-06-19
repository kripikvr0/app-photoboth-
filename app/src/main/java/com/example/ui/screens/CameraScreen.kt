package com.example.ui.screens

import android.content.Context
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.ui.components.ComicButton
import com.example.ui.theme.*
import com.example.utils.SoundManager
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.io.File
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.components.comicShadow

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(navController: NavController, initialLayout: String = "SINGLE") {
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)

    if (cameraPermissionState.status.isGranted) {
        CameraPreviewContent(navController, initialLayout)
    } else {
        Column(
            modifier = Modifier.fillMaxSize().background(SkyBlue).padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Camera permission needed!", style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(16.dp))
            ComicButton(onClick = { cameraPermissionState.launchPermissionRequest() }) {
                Text("GRANT", color = PitchBlack)
            }
        }
    }
}

@Composable
fun CameraPreviewContent(navController: NavController, initialLayout: String) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraController = remember { LifecycleCameraController(context) }
    
    val coroutineScope = rememberCoroutineScope()
    var showFlash by remember { mutableStateOf(false) }
    var timerValue by remember { mutableIntStateOf(0) } // 0 (off), 3, 5
    var countdown by remember { mutableIntStateOf(-1) }
    var showGrid by remember { mutableStateOf(true) }

    Box(modifier = Modifier.fillMaxSize().background(PitchBlack)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PreviewView(ctx).apply {
                    this.controller = cameraController
                    cameraController.bindToLifecycle(lifecycleOwner)
                }
            }
        )

        // Comic Grid Overlay
        if (showGrid) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth().border(1.dp, White.copy(alpha = 0.3f)))
                Box(modifier = Modifier.weight(1f).fillMaxWidth().border(1.dp, White.copy(alpha = 0.3f)))
            }
            Row(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f).fillMaxHeight().border(1.dp, White.copy(alpha = 0.3f)))
                Box(modifier = Modifier.weight(1f).fillMaxHeight().border(1.dp, White.copy(alpha = 0.3f)))
            }
        }

        if (showFlash) {
            Box(modifier = Modifier.fillMaxSize().background(White))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ComicButton(onClick = { showGrid = !showGrid }, color = if (showGrid) SkyBlue else White) {
                Text(if (showGrid) "GRID ON" else "GRID OFF", color = PitchBlack)
            }
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0, 3, 5).forEach { sec ->
                    ComicButton(
                        onClick = { timerValue = sec },
                        color = if (timerValue == sec) SkyBlue else White,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Text(if (sec == 0) "OFF" else "${sec}s", style = MaterialTheme.typography.bodySmall, color = PitchBlack)
                    }
                }
            }
            
            com.example.ui.components.AudioToggleButton()
        }

        if (countdown > 0) {
            val label = when(countdown) {
                3 -> "READY... READY..."
                2 -> "CHEEEEESE! 📸"
                1 -> "SMILE! 💥"
                else -> countdown.toString()
            }
            val bubbleBg = when(countdown) {
                3 -> SkyBlue
                2 -> LemonYellow
                else -> RoseRed
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PitchBlack.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .comicShadow(offset = 12.dp, color = PitchBlack)
                        .border(5.dp, PitchBlack)
                        .background(bubbleBg)
                        .padding(horizontal = 32.dp, vertical = 20.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = if (bubbleBg == LemonYellow || bubbleBg == SkyBlue) PitchBlack else White,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        ComicButton(
            onClick = {
                if (countdown > 0) return@ComicButton
                
                if (timerValue > 0) {
                    coroutineScope.launch {
                        for (i in timerValue downTo 1) {
                            countdown = i
                            SoundManager.playClick()
                            kotlinx.coroutines.delay(1000)
                        }
                        countdown = -1
                        snapAction(context, cameraController, coroutineScope, { showFlash = it }, navController, initialLayout)
                    }
                } else {
                    snapAction(context, cameraController, coroutineScope, { showFlash = it }, navController, initialLayout)
                }
            },
            color = RoseRed,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
        ) {
            Text("SNAP!", style = MaterialTheme.typography.displayMedium, color = White)
        }
    }
}

private fun snapAction(
    context: Context,
    cameraController: LifecycleCameraController,
    coroutineScope: kotlinx.coroutines.CoroutineScope,
    onFlash: (Boolean) -> Unit,
    navController: NavController,
    initialLayout: String
) {
    SoundManager.playShutter()
    coroutineScope.launch {
        onFlash(true)
        kotlinx.coroutines.delay(100)
        onFlash(false)
    }
    takePhoto(context, cameraController) { file ->
        val path = file.name
        navController.navigate("editor/$path?layout=$initialLayout") {
            popUpTo("camera") { inclusive = true }
        }
    }
}

private fun takePhoto(context: Context, cameraController: LifecycleCameraController, onPhotoSaved: (File) -> Unit) {
    val photoFile = File(context.cacheDir, "comic_snap_${System.currentTimeMillis()}.jpg")
    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    cameraController.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                onPhotoSaved(photoFile)
            }
            override fun onError(exc: ImageCaptureException) {
                exc.printStackTrace()
            }
        }
    )
}
