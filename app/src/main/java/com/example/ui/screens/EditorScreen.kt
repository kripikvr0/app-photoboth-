package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CreationEntity
import com.example.data.DatabaseProvider
import com.example.ui.components.ComicButton
import com.example.ui.theme.*
import com.example.utils.ImageUtils
import com.example.utils.SoundManager
import java.io.File
import kotlinx.coroutines.launch

data class StickerData(
    val id: Int,
    val text: String,
    val isBubble: Boolean = false,
    var offset: Offset = Offset(100f, 100f),
    var scale: Float = 1f,
    var rotation: Float = 0f
)

val Y2kMatrix = ColorMatrix(floatArrayOf(
    1.2f, 0f, 0f, 0f, 20f,
    0f, 0.9f, 0f, 0f, 10f,
    0f, 0f, 1.3f, 0f, 50f,
    0f, 0f, 0f, 1f, 0f
))

val MonoMatrix = ColorMatrix().apply { setToSaturation(0f) }

val NeonMatrix = ColorMatrix(floatArrayOf(
    1.5f, 0f, 0f, 0f, 50f,
    0f, 1.5f, 0f, 0f, 0f,
    0f, 0f, 1.5f, 0f, 50f,
    0f, 0f, 0f, 1f, 0f
))

val DefaultMatrix = ColorMatrix()

enum class EditorLayout(val title: String) {
    SINGLE("Single Frame"),
    MANGA("Manga Grid"),
    SPLIT("Split Duo"),
    HERO("Action Hero")
}

enum class EditorTheme(val title: String) {
    AESTHETIC_KOREAN("Korean 4-Cut 📸"),
    COMIC("Comic Style 💥"),
    CONCERT_TICKET("Concert Ticket 🎫"),
    RECEIPT_SCRAPBOOK("Scrapbook Receipt 🧾")
}

@Composable
fun EditorScreen(navController: NavController, fileName: String, initialLayoutStr: String = "SINGLE") {
    val context = LocalContext.current
    val imageFile = File(context.cacheDir, fileName)

    var stickers by remember { mutableStateOf(listOf<StickerData>()) }
    var idCounter by remember { mutableStateOf(0) }
    var currentFilter by remember { mutableStateOf(DefaultMatrix) }
    var currentLayout by remember { 
        mutableStateOf(
            try { 
                EditorLayout.valueOf(initialLayoutStr) 
            } catch (e: Exception) { 
                EditorLayout.SINGLE 
            }
        ) 
    }
    var currentTheme by remember { mutableStateOf(EditorTheme.AESTHETIC_KOREAN) }
    var selectedStickerId by remember { mutableStateOf<Int?>(null) }
    var customStickerInput by remember { mutableStateOf("") }
    var activeTab by remember { mutableStateOf("LAYOUT") }
    
    // Theme Custom fields
    var ticketArtist by remember { mutableStateOf("LIVE TOUR 2026") }
    var ticketVenue by remember { mutableStateOf("Live at Photobooth Studio") }
    var ticketDate by remember { mutableStateOf("19 Jun | 10:00 AM") }
    var receiptName by remember { mutableStateOf("RECEIPTIFY") }
    var koreanFooterBrand by remember { mutableStateOf("SNAP STUDIO") }
    var frameCornerRoundness by remember { mutableStateOf(8f) }
    
    var gutterSize by remember { mutableStateOf(8f) }
    var gutterColor by remember { mutableStateOf(White) }
    
    var photoUri1 by remember { mutableStateOf<Uri?>(null) }
    var photoUri2 by remember { mutableStateOf<Uri?>(null) }
    var photoUri3 by remember { mutableStateOf<Uri?>(null) }
    
    val launcher1 = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? -> uri?.let { photoUri1 = it } }
    val launcher2 = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? -> uri?.let { photoUri2 = it } }
    val launcher3 = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? -> uri?.let { photoUri3 = it } }

    val graphicsLayer = rememberGraphicsLayer()
    val coroutineScope = rememberCoroutineScope()

    val renderingContent = @Composable {
        when (currentTheme) {
            EditorTheme.AESTHETIC_KOREAN -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF1F5F9)) // subtle slate background
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 280.dp)
                            .background(gutterColor, shape = RoundedCornerShape(4.dp))
                            .border(1.5.dp, PitchBlack.copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp))
                            .shadow(4.dp, shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        SelectedPhotoGrid(
                            currentLayout = currentLayout,
                            photoUri1 = photoUri1,
                            photoUri2 = photoUri2,
                            photoUri3 = photoUri3,
                            imageFile = imageFile,
                            currentFilter = currentFilter,
                            gutterSize = gutterSize,
                            cornerRoundness = frameCornerRoundness,
                            onPick1 = { launcher1.launch("image/*") },
                            onPick2 = { launcher2.launch("image/*") },
                            onPick3 = { launcher3.launch("image/*") },
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.Start) {
                                    Text(
                                        text = koreanFooterBrand.uppercase(),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = FontFamily.SansSerif,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 2.sp,
                                            fontSize = 9.sp
                                        ),
                                        color = if (gutterColor == PitchBlack) White else PitchBlack,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "DATE: 2026.06.19",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 7.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = if (gutterColor == PitchBlack) White.copy(alpha = 0.7f) else PitchBlack.copy(alpha = 0.6f)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(if (gutterColor == PitchBlack) White else PitchBlack)
                                        .padding(3.dp)
                                ) {
                                    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                                        val color = if (gutterColor == PitchBlack) PitchBlack else White
                                        drawRect(color, size = androidx.compose.ui.geometry.Size(6f, 6f))
                                        drawRect(color, topLeft = Offset(size.width - 6f, 0f), size = androidx.compose.ui.geometry.Size(6f, 6f))
                                        drawRect(color, topLeft = Offset(0f, size.height - 6f), size = androidx.compose.ui.geometry.Size(6f, 6f))
                                        drawRect(color, topLeft = Offset(size.width/2f - 3f, size.height/2f - 3f), size = androidx.compose.ui.geometry.Size(6f, 6f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            EditorTheme.COMIC -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(gutterColor)
                ) {
                    SelectedPhotoGrid(
                        currentLayout = currentLayout,
                        photoUri1 = photoUri1,
                        photoUri2 = photoUri2,
                        photoUri3 = photoUri3,
                        imageFile = imageFile,
                        currentFilter = currentFilter,
                        gutterSize = gutterSize,
                        cornerRoundness = frameCornerRoundness,
                        onPick1 = { launcher1.launch("image/*") },
                        onPick2 = { launcher2.launch("image/*") },
                        onPick3 = { launcher3.launch("image/*") },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            EditorTheme.CONCERT_TICKET -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFCBD5E1))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 320.dp)
                            .background(White, shape = RoundedCornerShape(12.dp))
                            .border(3.dp, PitchBlack, shape = RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "★ ADMIT ONE ENTRY ★",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = PitchBlack
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = ticketArtist.uppercase(),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Serif
                                ),
                                color = PitchBlack,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(1.dp))
                            Text(
                                text = ticketVenue,
                                style = MaterialTheme.typography.bodySmall,
                                color = PitchBlack,
                                maxLines = 1,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = ticketDate,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PitchBlack,
                                maxLines = 1
                            )
                        }

                        // Dashed division line
                        androidx.compose.foundation.Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .padding(vertical = 2.dp)
                        ) {
                            val strokeWidth = 3f
                            val dashWidth = 8f
                            val dashGap = 6f
                            var x = 0f
                            while (x < size.width) {
                                drawLine(
                                    color = PitchBlack,
                                    start = Offset(x, 0f),
                                    end = Offset(x + dashWidth, 0f),
                                    strokeWidth = strokeWidth
                                )
                                x += dashWidth + dashGap
                            }
                        }

                        // The Photo grid
                        SelectedPhotoGrid(
                            currentLayout = currentLayout,
                            photoUri1 = photoUri1,
                            photoUri2 = photoUri2,
                            photoUri3 = photoUri3,
                            imageFile = imageFile,
                            currentFilter = currentFilter,
                            gutterSize = gutterSize,
                            cornerRoundness = frameCornerRoundness,
                            onPick1 = { launcher1.launch("image/*") },
                            onPick2 = { launcher2.launch("image/*") },
                            onPick3 = { launcher3.launch("image/*") },
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )

                        // Dashed division line 2
                        androidx.compose.foundation.Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .padding(vertical = 2.dp)
                        ) {
                            val strokeWidth = 3f
                            val dashWidth = 8f
                            val dashGap = 6f
                            var x = 0f
                            while (x < size.width) {
                                drawLine(
                                    color = PitchBlack,
                                    start = Offset(x, 0f),
                                    end = Offset(x + dashWidth, 0f),
                                    strokeWidth = strokeWidth
                                )
                                x += dashWidth + dashGap
                            }
                        }

                        // Barcode Section
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(28.dp)
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                val bars = listOf(2, 4, 1, 3, 2, 5, 1, 2, 4, 2, 1, 3, 2, 1, 4, 3, 2, 5, 2, 1, 4)
                                bars.forEachIndexed { idx, w ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .width(w.dp)
                                            .background(if (idx % 2 == 0) PitchBlack else Color.Transparent)
                                    )
                                    Spacer(modifier = Modifier.width(1.dp))
                                }
                            }
                            Text(
                                text = "* 497865125109 *",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 8.sp),
                                color = PitchBlack
                            )
                        }
                    }
                }
            }
            EditorTheme.RECEIPT_SCRAPBOOK -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1E293B))
                        .border(4.dp, Color(0xFFEAB308), shape = RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 320.dp)
                            .background(Color(0xFFFAF9F6), shape = RoundedCornerShape(4.dp))
                            .border(2.dp, PitchBlack, shape = RoundedCornerShape(4.dp))
                            .padding(10.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "=== ${receiptName.uppercase()} ===",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 15.sp
                                    ),
                                    color = PitchBlack
                                )
                                Text(
                                    text = "DATE: 2026-06-19  08:30AM",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 8.sp),
                                    color = PitchBlack
                                )
                                Text(
                                    text = "TERMINAL: #A1-STU  CASHIER: MEOW",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 8.sp),
                                    color = PitchBlack
                                )
                                Text(
                                    text = "--------------------------",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = PitchBlack
                                )
                            }

                            SelectedPhotoGrid(
                                currentLayout = currentLayout,
                                photoUri1 = photoUri1,
                                photoUri2 = photoUri2,
                                photoUri3 = photoUri3,
                                imageFile = imageFile,
                                currentFilter = currentFilter,
                                gutterSize = gutterSize,
                                cornerRoundness = frameCornerRoundness,
                                onPick1 = { launcher1.launch("image/*") },
                                onPick2 = { launcher2.launch("image/*") },
                                onPick3 = { launcher3.launch("image/*") },
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "--------------------------",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = PitchBlack
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("SNAP STICKERS (x4)", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 9.sp), color = PitchBlack)
                                    Text("$0.00", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 9.sp), color = PitchBlack)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("SMILE TAX (HUMOR)", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 9.sp), color = PitchBlack)
                                    Text("$0.00", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 9.sp), color = PitchBlack)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("TOTAL SMILES", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 9.sp), color = PitchBlack)
                                    Text("UNLIMITED", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 9.sp), color = PitchBlack)
                                }
                                Text(
                                    text = "==========================",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = PitchBlack
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(20.dp)
                                        .padding(vertical = 1.dp),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    val bars = listOf(1, 4, 2, 2, 1, 5, 2, 1, 3, 3, 1, 2, 4, 1, 1, 5, 3, 1, 2, 4, 1, 2, 3)
                                    bars.forEachIndexed { idx, w ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .width(w.dp)
                                                .background(if (idx % 2 == 0) PitchBlack else Color.Transparent)
                                        )
                                        Spacer(modifier = Modifier.width(1.dp))
                                    }
                                }
                                Text(
                                    text = "THANK YOU FOR SNAPPING!",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 8.sp, fontWeight = FontWeight.Bold),
                                    color = PitchBlack
                                )
                            }
                        }

                        // Retro Star Sticker Badge (Scrapbook Overlay)
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 6.dp, y = (-8).dp)
                                .size(40.dp)
                                .background(LemonYellow, shape = CircleShape)
                                .border(2.dp, White, shape = CircleShape)
                                .border(3.dp, PitchBlack, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("★", style = MaterialTheme.typography.titleMedium, color = PitchBlack)
                        }
                    }
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(ComicGray)) {
        // App Bar
        Row(
            modifier = Modifier.fillMaxWidth().background(SkyBlue).border(4.dp, PitchBlack).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("STICKER EDITOR", style = MaterialTheme.typography.headlineLarge, color = PitchBlack)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                com.example.ui.components.AudioToggleButton()
                
                // EXPORT & SHARE BUTTON
                ComicButton(onClick = {
                    SoundManager.playClick()
                    Toast.makeText(context, "Exporting comic...", Toast.LENGTH_SHORT).show()
                    coroutineScope.launch {
                        val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                        val savedPath = ImageUtils.saveBitmapToGallery(context, bitmap, "ComicStrip_${System.currentTimeMillis()}")
                        if (savedPath != null) {
                            DatabaseProvider.db.creationDao().insertCreation(
                                CreationEntity(imagePath = savedPath, type = "STRIP")
                            )
                            ImageUtils.shareImage(context, savedPath)
                        } else {
                            Toast.makeText(context, "Export failed!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }, color = RoseRed) {
                    Text("SHARE", color = White)
                }

                // SAVE BUTTON
                ComicButton(onClick = { 
                    SoundManager.playClick()
                    coroutineScope.launch {
                        val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                        val savedPath = ImageUtils.saveBitmapToGallery(context, bitmap, "ComicStrip_${System.currentTimeMillis()}")
                        if (savedPath != null) {
                            DatabaseProvider.db.creationDao().insertCreation(
                                CreationEntity(imagePath = savedPath, type = "STRIP")
                            )
                            Toast.makeText(context, "Comic Saved Successfully!", Toast.LENGTH_SHORT).show()
                        }
                        navController.popBackStack()
                    }
                }, color = LemonYellow) {
                    Text("SAVE", color = PitchBlack)
                }
            }
        }

        // Canvas Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp)
                .border(4.dp, PitchBlack)
                .background(White)
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null
                ) {
                    selectedStickerId = null
                }
        ) {
            Box(
                modifier = Modifier.fillMaxSize().drawWithContent {
                    graphicsLayer.record {
                        this@drawWithContent.drawContent()
                    }
                    drawLayer(graphicsLayer)
                }
            ) {
                // Draw Layout Panels
                renderingContent()

                // Draw Stickers & Bubbles Overlays
                stickers.forEach { sticker ->
                    val isSelected = selectedStickerId == sticker.id
                    Box(
                        modifier = Modifier
                            .offset(x = sticker.offset.x.dp, y = sticker.offset.y.dp)
                            .graphicsLayer(
                                scaleX = sticker.scale,
                                scaleY = sticker.scale,
                                rotationZ = sticker.rotation
                            )
                            .border(
                                width = if (isSelected) 3.dp else 0.dp,
                                color = if (isSelected) RoseRed else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(if (isSelected) 8.dp else 0.dp)
                            .pointerInput(sticker.id) {
                                detectTransformGestures { _, pan, zoom, rotation ->
                                    selectedStickerId = sticker.id
                                    val index = stickers.indexOfFirst { it.id == sticker.id }
                                    if (index != -1) {
                                        val newList = stickers.toMutableList()
                                        val current = newList[index]
                                        newList[index] = current.copy(
                                            offset = current.offset + pan,
                                            scale = current.scale * zoom,
                                            rotation = current.rotation + rotation
                                        )
                                        stickers = newList
                                    }
                                }
                            }
                    ) {
                        Box(
                            modifier = Modifier.clickable {
                                SoundManager.playClick()
                                selectedStickerId = sticker.id
                            }
                        ) {
                            if (sticker.isBubble) {
                                Text(
                                    text = sticker.text,
                                    style = MaterialTheme.typography.displayMedium,
                                    color = PitchBlack,
                                    modifier = Modifier
                                        .background(White, shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                                        .border(4.dp, PitchBlack, shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                                        .padding(16.dp)
                                )
                            } else {
                                Text(
                                    text = sticker.text,
                                    style = MaterialTheme.typography.displayLarge,
                                    color = White,
                                    modifier = Modifier
                                        .background(RoseRed)
                                        .border(4.dp, PitchBlack)
                                        .padding(12.dp)
                                )
                            }

                            // Close Button on top-right of the sticker when selected
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 10.dp, y = (-10).dp)
                                        .size(24.dp)
                                        .background(PitchBlack, shape = androidx.compose.foundation.shape.CircleShape)
                                        .border(2.dp, White, shape = androidx.compose.foundation.shape.CircleShape)
                                        .clickable {
                                            SoundManager.playClick()
                                            stickers = stickers.filter { it.id != sticker.id }
                                            selectedStickerId = null
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "×",
                                        color = White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.offset(y = (-1).dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Fully Responsive Control Toolkit
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ComicGray)
                .border(4.dp, PitchBlack)
                .padding(12.dp)
        ) {
            // Selected Sticker Controls card at the top (if active)
            val selectedSticker = stickers.find { it.id == selectedStickerId }
            if (selectedSticker != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .border(3.dp, PitchBlack, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "EDIT ELEMENT: ",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = PitchBlack
                                )
                                Text(
                                    text = "\"${selectedSticker.text.take(15)}${if (selectedSticker.text.length > 15) "..." else ""}\"",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = RoseRed
                                )
                            }
                            // Deselect button
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(ComicGray, shape = CircleShape)
                                    .border(1.5.dp, PitchBlack, shape = CircleShape)
                                    .clickable { selectedStickerId = null },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("×", color = PitchBlack, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.offset(y = (-1).dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Sliders (Critical for Non-touch Emulators and general ease of use)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Size:", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = PitchBlack, modifier = Modifier.width(55.dp))
                            Slider(
                                value = selectedSticker.scale,
                                onValueChange = { newVal ->
                                    val index = stickers.indexOfFirst { it.id == selectedSticker.id }
                                    if (index != -1) {
                                        val newList = stickers.toMutableList()
                                        newList[index] = newList[index].copy(scale = newVal)
                                        stickers = newList
                                    }
                                },
                                valueRange = 0.5f..3.5f,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(thumbColor = SkyBlue, activeTrackColor = PitchBlack)
                            )
                            Text(
                                text = "${String.format("%.1f", selectedSticker.scale)}x",
                                style = MaterialTheme.typography.labelSmall,
                                color = PitchBlack,
                                modifier = Modifier.width(36.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Rotate:", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = PitchBlack, modifier = Modifier.width(55.dp))
                            Slider(
                                value = selectedSticker.rotation,
                                onValueChange = { newVal ->
                                    val index = stickers.indexOfFirst { it.id == selectedSticker.id }
                                    if (index != -1) {
                                        val newList = stickers.toMutableList()
                                        newList[index] = newList[index].copy(rotation = newVal)
                                        stickers = newList
                                    }
                                },
                                valueRange = -180f..180f,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(thumbColor = LemonYellow, activeTrackColor = PitchBlack)
                            )
                            Text(
                                text = "${selectedSticker.rotation.toInt()}°",
                                style = MaterialTheme.typography.labelSmall,
                                color = PitchBlack,
                                modifier = Modifier.width(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Action Buttons: Layering, Delete, Done
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ComicButton(
                                onClick = {
                                    SoundManager.playClick()
                                    val index = stickers.indexOfFirst { it.id == selectedSticker.id }
                                    if (index > 0) {
                                        val s = stickers[index]
                                        val newList = stickers.toMutableList()
                                        newList.removeAt(index)
                                        newList.add(index - 1, s)
                                        stickers = newList
                                    }
                                },
                                color = White,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Send Back 🔽", color = PitchBlack, fontSize = 11.sp, maxLines = 1)
                            }

                            ComicButton(
                                onClick = {
                                    SoundManager.playClick()
                                    val index = stickers.indexOfFirst { it.id == selectedSticker.id }
                                    if (index != -1 && index < stickers.size - 1) {
                                        val s = stickers[index]
                                        val newList = stickers.toMutableList()
                                        newList.removeAt(index)
                                        newList.add(index + 1, s)
                                        stickers = newList
                                    }
                                },
                                color = White,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Bring Front 🔼", color = PitchBlack, fontSize = 11.sp, maxLines = 1)
                            }

                            ComicButton(
                                onClick = {
                                    SoundManager.playClick()
                                    stickers = stickers.filter { it.id != selectedSticker.id }
                                    selectedStickerId = null
                                },
                                color = RoseRed,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("DELETE 🗑️", color = White, fontSize = 11.sp, maxLines = 1)
                            }
                        }
                    }
                }
            } else {
                // Friendly inline user instruction
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .background(White.copy(alpha = 0.5f), shape = RoundedCornerShape(8.dp))
                        .border(1.dp, PitchBlack.copy(alpha = 0.3f), shape = RoundedCornerShape(8.dp))
                        .padding(vertical = 4.dp, horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "💡 Tip: Tap on any sticker to resize, rotate, change depth, or delete!",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = PitchBlack.copy(alpha = 0.8f)
                    )
                }
            }

            // Tactile Tabs Nav Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabItems = listOf(
                    "LAYOUT" to "📐 LAYOUT",
                    "THEME" to "🎨 THEMES",
                    "FILTER" to "✨ FILTERS",
                    "STICKERS" to "💥 STICKERS"
                )
                tabItems.forEach { (key, label) ->
                    val isSelected = activeTab == key
                    val tabColor = when (key) {
                        "LAYOUT" -> SkyBlue
                        "THEME" -> LemonYellow
                        "FILTER" -> SkyBlueLight
                        "STICKERS" -> RoseRed
                        else -> White
                    }
                    Button(
                        onClick = {
                            SoundManager.playClick()
                            activeTab = key
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .border(2.dp, PitchBlack, RoundedCornerShape(6.dp)),
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) tabColor else White,
                            contentColor = if (isSelected && key == "STICKERS") White else PitchBlack
                        ),
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal,
                                fontSize = 10.5.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            // Scrollable Panel content based on Active Tab
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 180.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                when (activeTab) {
                    "LAYOUT" -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("GALLERY LAYOUTS", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = PitchBlack)
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(EditorLayout.entries.toTypedArray()) { layout ->
                                    ComicButton(
                                        onClick = { currentLayout = layout },
                                        color = if (currentLayout == layout) SkyBlue else White
                                    ) {
                                        Text(layout.title, color = PitchBlack)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("FRAME COLOR", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = PitchBlack)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val colors = if (currentTheme == EditorTheme.AESTHETIC_KOREAN) {
                                        listOf(White, Color(0xFFFFDFDF), Color(0xFFE8DFFA), Color(0xFFDFF0FA), Color(0xFFE6FADF), PitchBlack)
                                    } else {
                                        listOf(White, LemonYellow, SkyBlue, RoseRed, PitchBlack, ComicGray)
                                    }
                                    colors.forEach { color ->
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .background(color)
                                                .border(
                                                    width = if (gutterColor == color) 3.dp else 1.dp,
                                                    color = if (gutterColor == color) RoseRed else PitchBlack
                                                )
                                                .clickable { gutterColor = color }
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("SPACING: ", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = PitchBlack, modifier = Modifier.width(75.dp))
                                Slider(
                                    value = gutterSize,
                                    onValueChange = { gutterSize = it },
                                    valueRange = 2f..24f,
                                    modifier = Modifier.weight(1f),
                                    colors = SliderDefaults.colors(thumbColor = RoseRed, activeTrackColor = PitchBlack)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("CURVE: ", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = PitchBlack, modifier = Modifier.width(75.dp))
                                Slider(
                                    value = frameCornerRoundness,
                                    onValueChange = { frameCornerRoundness = it },
                                    valueRange = 0f..24f,
                                    modifier = Modifier.weight(1f),
                                    colors = SliderDefaults.colors(thumbColor = SkyBlue, activeTrackColor = PitchBlack)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                ComicButton(onClick = { stickers = emptyList() }, color = PitchBlack) {
                                    Text("RESET", color = White)
                                }
                            }
                        }
                    }

                    "THEME" -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("DESIGN THEME TEMPLATES", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = PitchBlack)
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(EditorTheme.entries.toTypedArray()) { theme ->
                                    ComicButton(
                                        onClick = {
                                            currentTheme = theme
                                            SoundManager.playPageTurn()
                                        },
                                        color = if (currentTheme == theme) LemonYellow else White
                                    ) {
                                        Text(theme.title, color = PitchBlack)
                                    }
                                }
                            }

                            if (currentTheme == EditorTheme.AESTHETIC_KOREAN) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(White, shape = RoundedCornerShape(8.dp))
                                        .border(2.dp, PitchBlack, shape = RoundedCornerShape(8.dp))
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("Customize Korean 4-Cut:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = PitchBlack)
                                    TextField(
                                        value = koreanFooterBrand,
                                        onValueChange = { koreanFooterBrand = it },
                                        label = { Text("Brand / Footer Logo") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = TextFieldDefaults.colors(focusedContainerColor = ComicGray, unfocusedContainerColor = ComicGray)
                                    )
                                }
                            } else if (currentTheme == EditorTheme.CONCERT_TICKET) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(White, shape = RoundedCornerShape(8.dp))
                                        .border(2.dp, PitchBlack, shape = RoundedCornerShape(8.dp))
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("Customize Concert Ticket:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = PitchBlack)
                                    TextField(
                                        value = ticketArtist,
                                        onValueChange = { ticketArtist = it },
                                        label = { Text("Band / Tour Title") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = TextFieldDefaults.colors(focusedContainerColor = ComicGray, unfocusedContainerColor = ComicGray)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        TextField(
                                            value = ticketVenue,
                                            onValueChange = { ticketVenue = it },
                                            label = { Text("Venue Location") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                            colors = TextFieldDefaults.colors(focusedContainerColor = ComicGray, unfocusedContainerColor = ComicGray)
                                        )
                                        TextField(
                                            value = ticketDate,
                                            onValueChange = { ticketDate = it },
                                            label = { Text("Date/Time Info") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                            colors = TextFieldDefaults.colors(focusedContainerColor = ComicGray, unfocusedContainerColor = ComicGray)
                                        )
                                    }
                                }
                            } else if (currentTheme == EditorTheme.RECEIPT_SCRAPBOOK) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(White, shape = RoundedCornerShape(8.dp))
                                        .border(2.dp, PitchBlack, shape = RoundedCornerShape(8.dp))
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("Customize Receipt Strip:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = PitchBlack)
                                    TextField(
                                        value = receiptName,
                                        onValueChange = { receiptName = it },
                                        label = { Text("Store / Header Logo") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = TextFieldDefaults.colors(focusedContainerColor = ComicGray, unfocusedContainerColor = ComicGray)
                                    )
                                }
                            }
                        }
                    }

                    "FILTER" -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("POST COLOR FILTERS", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = PitchBlack)
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item {
                                    ComicButton(onClick = { currentFilter = DefaultMatrix }, color = if (currentFilter == DefaultMatrix) SkyBlue else White) { Text("Normal 📷", color = PitchBlack) }
                                }
                                item {
                                    ComicButton(onClick = { currentFilter = Y2kMatrix }, color = if (currentFilter == Y2kMatrix) SkyBlue else White) { Text("Y2K Retro 📼", color = PitchBlack) }
                                }
                                item {
                                    ComicButton(onClick = { currentFilter = MonoMatrix }, color = if (currentFilter == MonoMatrix) SkyBlue else White) { Text("Noir B&W 🖤", color = PitchBlack) }
                                }
                                item {
                                    ComicButton(onClick = { currentFilter = NeonMatrix }, color = if (currentFilter == NeonMatrix) SkyBlue else White) { Text("Neon Glow ⚡", color = PitchBlack) }
                                }
                            }
                        }
                    }

                    "STICKERS" -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Preset row 1
                            Text("COMIC ACTION WORDS 💥", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = PitchBlack)
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val stickerTexts = listOf("POW!", "BAM!", "ZAP!", "BOOM!", "SMASH!", "WHAM!")
                                items(stickerTexts) { text ->
                                    ComicButton(
                                        onClick = {
                                            SoundManager.playPageTurn()
                                            stickers = stickers + StickerData(id = idCounter++, text = text, isBubble = false)
                                        },
                                        color = RoseRed
                                    ) {
                                        Text(text, color = White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // Preset row 2
                            Text("SPEECH BUBBLES 💭", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = PitchBlack)
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val bubbleTexts = listOf("💬 Hello!", "💥 POW!", "💭 Oh No!", "💬 Cool!", "💭 Ah...")
                                items(bubbleTexts) { text ->
                                    ComicButton(
                                        onClick = {
                                            SoundManager.playPageTurn()
                                            stickers = stickers + StickerData(id = idCounter++, text = text, isBubble = true)
                                        },
                                        color = LemonYellow
                                    ) {
                                        Text(text, color = PitchBlack)
                                    }
                                }
                            }

                            // Custom Text sticker row
                            Text("WRITE YOUR OWN MEME / STICKER ✍️", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = PitchBlack)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextField(
                                    value = customStickerInput,
                                    onValueChange = { customStickerInput = it },
                                    placeholder = { Text("Write anything...") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = White,
                                        unfocusedContainerColor = White,
                                        focusedIndicatorColor = PitchBlack,
                                        unfocusedIndicatorColor = PitchBlack
                                    )
                                )
                                ComicButton(
                                    onClick = {
                                        if (customStickerInput.isNotBlank()) {
                                            SoundManager.playPageTurn()
                                            stickers = stickers + StickerData(id = idCounter++, text = customStickerInput, isBubble = false)
                                            customStickerInput = ""
                                        }
                                    },
                                    modifier = Modifier.height(56.dp),
                                    color = SkyBlue
                                ) {
                                    Text("ADD ⚡", color = PitchBlack, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PanelPhoto(
    model: Any?,
    fallbackText: String,
    modifier: Modifier = Modifier,
    colorFilter: ColorFilter?,
    cornerRoundness: Float = 0f,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = if (cornerRoundness > 0) 1.5.dp else 0.dp,
                shape = RoundedCornerShape(cornerRoundness.dp)
            )
            .background(ComicGray, shape = RoundedCornerShape(cornerRoundness.dp))
            .border(
                width = if (cornerRoundness > 0) 1.5.dp else 3.dp,
                color = if (cornerRoundness > 0) PitchBlack.copy(alpha = 0.15f) else PitchBlack,
                shape = RoundedCornerShape(cornerRoundness.dp)
            )
            .clip(RoundedCornerShape(cornerRoundness.dp))
            .clickable { onClick() }
    ) {
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                colorFilter = colorFilter
            )
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(fallbackText, style = MaterialTheme.typography.bodyLarge, color = PitchBlack)
            }
        }
    }
}

@Composable
fun SelectedPhotoGrid(
    currentLayout: EditorLayout,
    photoUri1: Uri?,
    photoUri2: Uri?,
    photoUri3: Uri?,
    imageFile: File,
    currentFilter: ColorMatrix,
    gutterSize: Float,
    cornerRoundness: Float = 0f,
    onPick1: () -> Unit,
    onPick2: () -> Unit,
    onPick3: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filter = ColorFilter.colorMatrix(currentFilter)
    
    // Aesthetic defaults if not captured or picked yet
    val defaultPic1 = R.drawable.photoboth_app_icon_1781881677964
    val defaultPic2 = R.drawable.comic_booth_icon_1781807138883
    val defaultPic3 = R.drawable.photoboth_app_icon_1781881677964

    val finalPic1 = photoUri1 ?: if (imageFile.exists()) imageFile else defaultPic1
    val finalPic2 = photoUri2 ?: defaultPic2
    val finalPic3 = photoUri3 ?: defaultPic3

    Column(
        modifier = modifier.padding(gutterSize.dp),
        verticalArrangement = Arrangement.spacedBy(gutterSize.dp)
    ) {
        when (currentLayout) {
            EditorLayout.SINGLE -> {
                PanelPhoto(
                    model = finalPic1,
                    fallbackText = "+ PHOTO",
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    colorFilter = filter,
                    cornerRoundness = cornerRoundness,
                    onClick = onPick1
                )
            }
            EditorLayout.MANGA -> {
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gutterSize.dp)
                ) {
                    PanelPhoto(
                        model = finalPic1,
                        fallbackText = "+ PHOTO",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        colorFilter = filter,
                        cornerRoundness = cornerRoundness,
                        onClick = onPick1
                    )
                    PanelPhoto(
                        model = finalPic2,
                        fallbackText = "+ PHOTO",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        colorFilter = filter,
                        cornerRoundness = cornerRoundness,
                        onClick = onPick2
                    )
                }
                PanelPhoto(
                    model = finalPic3,
                    fallbackText = "+ PHOTO",
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    colorFilter = filter,
                    cornerRoundness = cornerRoundness,
                    onClick = onPick3
                )
            }
            EditorLayout.SPLIT -> {
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gutterSize.dp)
                ) {
                    PanelPhoto(
                        model = finalPic1,
                        fallbackText = "+ PHOTO",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        colorFilter = filter,
                        cornerRoundness = cornerRoundness,
                        onClick = onPick1
                    )
                    PanelPhoto(
                        model = finalPic2,
                        fallbackText = "+ PHOTO",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        colorFilter = filter,
                        cornerRoundness = cornerRoundness,
                        onClick = onPick2
                    )
                }
            }
            EditorLayout.HERO -> {
                PanelPhoto(
                    model = finalPic1,
                    fallbackText = "+ PHOTO",
                    modifier = Modifier.weight(1.8f).fillMaxWidth(),
                    colorFilter = filter,
                    cornerRoundness = cornerRoundness,
                    onClick = onPick1
                )
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gutterSize.dp)
                ) {
                    PanelPhoto(
                        model = finalPic2,
                        fallbackText = "+ PHOTO",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        colorFilter = filter,
                        cornerRoundness = cornerRoundness,
                        onClick = onPick2
                    )
                    PanelPhoto(
                        model = finalPic3,
                        fallbackText = "+ PHOTO",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        colorFilter = filter,
                        cornerRoundness = cornerRoundness,
                        onClick = onPick3
                    )
                }
            }
        }
    }
}
