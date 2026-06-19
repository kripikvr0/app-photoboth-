package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.data.CreationEntity
import com.example.data.DatabaseProvider
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicCard
import com.example.ui.components.comicShadow
import com.example.ui.components.halftoneBackground
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun GalleryScreen(navController: NavController) {
    val creations by DatabaseProvider.db.creationDao().getAllCreations().collectAsState(initial = emptyList())
    var selectedCreation by remember { mutableStateOf<CreationEntity?>(null) }
    val coroutineScope = rememberCoroutineScope()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SkyBlue)
            .halftoneBackground()
    ) {
         // App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(LemonYellow)
                .border(4.dp, PitchBlack)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("MY GALLERY", style = MaterialTheme.typography.headlineLarge, color = PitchBlack)
            ComicButton(onClick = { navController.popBackStack() }, color = RoseRed) {
                Text("BACK", color = White)
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (creations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                ComicCard(
                    color = White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text("📭", style = MaterialTheme.typography.displayLarge, fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "GALLERY IS EMPTY!",
                            style = MaterialTheme.typography.headlineLarge,
                            color = PitchBlack,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Go snap some retro pop photos or build a collage to start your scrapbook story!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PitchBlack.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(creations) { creation ->
                    AsyncImage(
                        model = creation.imagePath,
                        contentDescription = null,
                        modifier = Modifier
                            .aspectRatio(0.8f) // elegant portrait layout
                            .comicShadow(offset = 6.dp)
                            .border(3.dp, PitchBlack)
                            .background(White)
                            .clickable { selectedCreation = creation },
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }

    if (selectedCreation != null) {
        Dialog(
            onDismissRequest = { selectedCreation = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PitchBlack.copy(alpha = 0.95f))
                    .padding(16.dp)
            ) {
                AsyncImage(
                    model = selectedCreation!!.imagePath,
                    contentDescription = "Full Screen",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 100.dp),
                    contentScale = ContentScale.Fit
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ComicButton(
                        onClick = { selectedCreation = null },
                        color = SkyBlue
                    ) {
                        Text("CLOSE", color = PitchBlack)
                    }
                    ComicButton(
                        onClick = {
                            coroutineScope.launch {
                                // Delete file
                                val file = File(selectedCreation!!.imagePath)
                                if (file.exists()) file.delete()
                                // Delete from DB
                                DatabaseProvider.db.creationDao().deleteCreation(selectedCreation!!)
                                selectedCreation = null
                            }
                        },
                        color = RoseRed
                    ) {
                        Text("DELETE", color = White)
                    }
                }
            }
        }
    }
}

