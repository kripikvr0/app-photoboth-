package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.api.GeminiService
import com.example.data.CreationEntity
import com.example.data.DatabaseProvider
import com.example.ui.components.ComicButton
import com.example.ui.theme.*
import com.example.utils.ImageUtils
import com.example.utils.SoundManager
import kotlinx.coroutines.launch

data class BubbleData(
    val id: Int,
    val text: String,
    val type: String = "Speech", // 💥 Shout, 💬 Speech, 💭 Think
    var offset: Offset = Offset(50f, 50f)
)

enum class CollageLayout(val title: String) {
    MANGA("Manga Grid"),
    SPLIT("Split Duo"),
    HERO("Action Hero")
}

@Composable
fun CollageScreen(navController: NavController) {
    var gutterSize by remember { mutableStateOf(8f) }
    var bubbles by remember { mutableStateOf(listOf<BubbleData>()) }
    var bubbleIdCounter by remember { mutableStateOf(0) }
    var currentLayout by remember { mutableStateOf(CollageLayout.MANGA) }
    
    var showBubbleDialogForType by remember { mutableStateOf<String?>(null) }
    var bubbleTextInput by remember { mutableStateOf("") }
    
    var showAiMagicDialog by remember { mutableStateOf(false) }
    var aiSuggestions by remember { mutableStateOf(listOf<String>()) }
    var isAiLoading by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    var photoUri1 by remember { mutableStateOf<Uri?>(null) }
    var photoUri2 by remember { mutableStateOf<Uri?>(null) }
    var photoUri3 by remember { mutableStateOf<Uri?>(null) }
    
    val launcher1 = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? -> uri?.let { photoUri1 = it } }
    val launcher2 = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? -> uri?.let { photoUri2 = it } }
    val launcher3 = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? -> uri?.let { photoUri3 = it } }

    val graphicsLayer = rememberGraphicsLayer()
    val coroutineScope = rememberCoroutineScope()
    
    Column(modifier = Modifier.fillMaxSize().background(LemonYellow)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(RoseRed).border(4.dp, PitchBlack).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text("COLLAGE CREATOR", style = MaterialTheme.typography.headlineLarge, color = White)
            com.example.ui.components.AudioToggleButton()
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(CollageLayout.entries.toTypedArray()) { layout ->
                ComicButton(
                    onClick = { currentLayout = layout },
                    color = if (currentLayout == layout) SkyBlue else White
                ) {
                    Text(layout.title, color = PitchBlack)
                }
            }
        }

        // Collage Area
        Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(16.dp).background(White).border(4.dp, PitchBlack)) {
            Box(
                modifier = Modifier.fillMaxSize().drawWithContent {
                    graphicsLayer.record {
                        this@drawWithContent.drawContent()
                    }
                    drawLayer(graphicsLayer)
                }
            ) {
                // Real Bento Layout Preview
                Column(modifier = Modifier.fillMaxSize().padding(gutterSize.dp), verticalArrangement = Arrangement.spacedBy(gutterSize.dp)) {
                    when (currentLayout) {
                        CollageLayout.MANGA -> {
                            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gutterSize.dp)) {
                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(SkyBlue).border(4.dp, PitchBlack).clickable { launcher1.launch("image/*") }) {
                                    photoUri1?.let { AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                                }
                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(RoseRed).border(4.dp, PitchBlack).clickable { launcher2.launch("image/*") }) {
                                    photoUri2?.let { AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                                }
                            }
                            Box(modifier = Modifier.weight(1f).fillMaxWidth().background(LemonYellow).border(4.dp, PitchBlack).clickable { launcher3.launch("image/*") }) {
                                photoUri3?.let { AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                            }
                        }
                        CollageLayout.SPLIT -> {
                            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gutterSize.dp)) {
                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(SkyBlue).border(4.dp, PitchBlack).clickable { launcher1.launch("image/*") }) {
                                    photoUri1?.let { AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                                }
                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(RoseRed).border(4.dp, PitchBlack).clickable { launcher2.launch("image/*") }) {
                                    photoUri2?.let { AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                                }
                            }
                        }
                        CollageLayout.HERO -> {
                            Box(modifier = Modifier.weight(2f).fillMaxWidth().background(LemonYellow).border(4.dp, PitchBlack).clickable { launcher1.launch("image/*") }) {
                                photoUri1?.let { AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                            }
                            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gutterSize.dp)) {
                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(SkyBlue).border(4.dp, PitchBlack).clickable { launcher2.launch("image/*") }) {
                                    photoUri2?.let { AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                                }
                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(RoseRed).border(4.dp, PitchBlack).clickable { launcher3.launch("image/*") }) {
                                    photoUri3?.let { AsyncImage(model = it, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                                }
                            }
                        }
                    }
                }
                
                // Render bubbles
                bubbles.forEach { bubble ->
                   Box(
                        modifier = Modifier
                            .offset(x = bubble.offset.x.dp, y = bubble.offset.y.dp)
                            .pointerInput(bubble.id) {
                                detectTransformGestures { _, pan, _, _ ->
                                    val index = bubbles.indexOf(bubble)
                                    if (index != -1) {
                                        val newList = bubbles.toMutableList()
                                        val current = newList[index]
                                        newList[index] = current.copy(
                                            offset = current.offset + pan
                                        )
                                        bubbles = newList
                                    }
                                }
                            }
                    ) {
                        val shape = when (bubble.type) {
                            "💥 Shout" -> androidx.compose.foundation.shape.CutCornerShape(12.dp)
                            "💭 Think" -> androidx.compose.foundation.shape.RoundedCornerShape(50)
                            else -> androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                        }
                        val bgColor = when (bubble.type) {
                            "💥 Shout" -> LemonYellow
                            "💭 Think" -> SkyBlue
                            else -> White
                        }
                        
                        Text(
                            text = bubble.text,
                            style = MaterialTheme.typography.displayMedium,
                            color = PitchBlack,
                            modifier = Modifier
                                .background(bgColor, shape = shape)
                                .border(4.dp, PitchBlack, shape = shape)
                                .padding(horizontal = 24.dp, vertical = 16.dp)
                        )
                    }
                }
            }
        }

        // Top Controls: Bubble Palette
        LazyRow(
            modifier = Modifier.fillMaxWidth().background(ComicGray).border(4.dp, PitchBlack).padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val bubbleTypes = listOf("💥 Shout", "💬 Speech", "💭 Think")
            items(bubbleTypes) { type ->
                ComicButton(
                    onClick = {
                        SoundManager.playPageTurn()
                        bubbleTextInput = ""
                        showBubbleDialogForType = type
                    },
                    color = White
                ) {
                    Text(type, style = MaterialTheme.typography.bodyLarge, color = PitchBlack)
                }
            }
            item {
                ComicButton(
                    onClick = {
                        showAiMagicDialog = true
                        isAiLoading = true
                        coroutineScope.launch {
                            aiSuggestions = GeminiService.suggestDialogues()
                            isAiLoading = false
                        }
                    },
                    color = SkyBlue
                ) {
                    Text("🪄 MAGIC", style = MaterialTheme.typography.bodyLarge, color = PitchBlack)
                }
            }
            item {
                ComicButton(onClick = { bubbles = emptyList() }, color = PitchBlack) {
                    Text("CLEAR", style = MaterialTheme.typography.bodyLarge, color = White)
                }
            }
        }

        // Bottom Controls
        Column(modifier = Modifier.fillMaxWidth().background(White).border(4.dp, PitchBlack).padding(16.dp)) {
            Text("Frame Spacing", style = MaterialTheme.typography.bodyLarge, color = PitchBlack)
            Slider(
                value = gutterSize,
                onValueChange = { gutterSize = it },
                valueRange = 0f..24f,
                colors = SliderDefaults.colors(thumbColor = RoseRed, activeTrackColor = PitchBlack)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ComicButton(
                    onClick = {
                        SoundManager.playClick()
                        coroutineScope.launch {
                            val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                            val savedPath = ImageUtils.saveBitmapToGallery(context, bitmap, "ComicCollage_${System.currentTimeMillis()}")
                            if (savedPath != null) {
                                DatabaseProvider.db.creationDao().insertCreation(
                                    CreationEntity(imagePath = savedPath, type = "COLLAGE")
                                )
                                ImageUtils.shareImage(context, savedPath)
                            }
                        }
                    },
                    color = RoseRed,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("SHARE", style = MaterialTheme.typography.headlineLarge, color = White)
                }

                ComicButton(
                    onClick = { 
                        SoundManager.playClick()
                        coroutineScope.launch {
                            val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                            val savedPath = ImageUtils.saveBitmapToGallery(context, bitmap, "ComicCollage_${System.currentTimeMillis()}")
                            if (savedPath != null) {
                                DatabaseProvider.db.creationDao().insertCreation(
                                    CreationEntity(imagePath = savedPath, type = "COLLAGE")
                                )
                            }
                            navController.popBackStack()
                        }
                    }, 
                    color = SkyBlue, 
                    modifier = Modifier.weight(1f)
                ) {
                    Text("SAVE & EXIT", style = MaterialTheme.typography.headlineLarge, color = PitchBlack)
                }
            }
        }
    }

    // Custom Bubble Text Dialog
    if (showBubbleDialogForType != null) {
        AlertDialog(
            onDismissRequest = { showBubbleDialogForType = null },
            title = { Text("Enter text for ${showBubbleDialogForType}") },
            text = {
                TextField(
                    value = bubbleTextInput,
                    onValueChange = { bubbleTextInput = it },
                    singleLine = false,
                    maxLines = 3
                )
            },
            confirmButton = {
                ComicButton(onClick = {
                    if (bubbleTextInput.isNotBlank()) {
                        bubbles = bubbles + BubbleData(bubbleIdCounter++, bubbleTextInput, showBubbleDialogForType!!)
                    }
                    showBubbleDialogForType = null
                    bubbleTextInput = ""
                }, color = SkyBlue) {
                    Text("ADD")
                }
            },
            dismissButton = {
                ComicButton(onClick = { showBubbleDialogForType = null }, color = White) {
                    Text("CANCEL")
                }
            }
        )
    }

    // AI Magic Dialog
    if (showAiMagicDialog) {
        AlertDialog(
            onDismissRequest = { showAiMagicDialog = false },
            title = { 
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text("AI MAGIC DIALOGUES 🪄")
                    if (isAiLoading) {
                        Spacer(modifier = Modifier.width(8.dp))
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = SkyBlue)
                    }
                }
            },
            text = {
                if (isAiLoading) {
                    Text("Summoning the comic wit...")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        aiSuggestions.forEach { suggestion ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    val randomType = listOf("💥 Shout", "💬 Speech", "💭 Think").random()
                                    bubbles = bubbles + BubbleData(bubbleIdCounter++, suggestion, randomType)
                                    showAiMagicDialog = false
                                },
                                colors = CardDefaults.cardColors(containerColor = ComicGray),
                                border = androidx.compose.foundation.BorderStroke(2.dp, PitchBlack)
                            ) {
                                Text(
                                    text = suggestion,
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = PitchBlack
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                ComicButton(onClick = { showAiMagicDialog = false }, color = White) {
                    Text("CLOSE")
                }
            }
        )
    }
}
