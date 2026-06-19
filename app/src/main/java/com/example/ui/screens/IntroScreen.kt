package com.example.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicCard
import com.example.ui.components.comicShadow
import com.example.ui.components.halftoneBackground
import com.example.ui.theme.*
import com.example.utils.SoundManager

@Composable
fun IntroScreen(navController: NavController) {
    var isMuted by remember { mutableStateOf(SoundManager.isMuted()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LemonYellow)
            .halftoneBackground()
            .padding(16.dp)
            .windowInsetsPadding(WindowInsets.systemBars)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            com.example.ui.components.AudioToggleButton()
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Awesome 3D layered comic style title card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            // Shadow layer underneath
            Box(
                modifier = Modifier
                    .offset(x = 6.dp, y = 6.dp)
                    .fillMaxWidth(0.95f)
                    .background(PitchBlack, shape = RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Text(
                    text = "COMIC\nPHOTOBOOTH",
                    style = MaterialTheme.typography.displayLarge,
                    color = PitchBlack,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            // Foreground layer
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .background(White, shape = RoundedCornerShape(16.dp))
                    .border(4.dp, PitchBlack, shape = RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "COMIC\nPHOTOBOOTH",
                        style = MaterialTheme.typography.displayLarge.copy(
                            shadow = Shadow(
                                color = SkyBlue,
                                offset = Offset(4f, 4f),
                                blurRadius = 2f
                            )
                        ),
                        color = PitchBlack,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "RETRO SNAP & BENTO STRIPS",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = RoseRed,
                        modifier = Modifier.padding(top = 4.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        ComicButton(
            onClick = { 
                SoundManager.playPageTurn()
                navController.navigate("camera") 
            },
            color = RoseRed,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("START SHOOTING!", style = MaterialTheme.typography.headlineLarge, color = White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ComicButton(
                onClick = { 
                    SoundManager.playPageTurn()
                    navController.navigate("collage") 
                },
                color = SkyBlue,
                modifier = Modifier.weight(1f)
            ) {
                Text("COLLAGE", style = MaterialTheme.typography.bodyLarge, color = PitchBlack)
            }

            ComicButton(
                onClick = { 
                    SoundManager.playPageTurn()
                    navController.navigate("gallery") 
                },
                color = White,
                modifier = Modifier.weight(1f)
            ) {
                Text("GALLERY", style = MaterialTheme.typography.bodyLarge, color = PitchBlack)
            }
        }

        Spacer(modifier = Modifier.height(36.dp))
        
        Text(
            text = "Select Layout Strip:",
            style = MaterialTheme.typography.headlineLarge,
            color = PitchBlack
        )
        Text(
            text = "Tap to jump straight into camera!",
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            color = PitchBlack.copy(alpha = 0.6f)
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
           InteractiveLayoutCard(
               title = "Classic Strip",
               subtitle = "Vertical strip template",
               color = LemonYellowLight,
               onClick = {
                   SoundManager.playPageTurn()
                   navController.navigate("camera?layout=SINGLE")
               },
               modifier = Modifier.weight(1f)
           )
           InteractiveLayoutCard(
               title = "Split Duo",
               subtitle = "Side-by-side grids",
               color = RoseRedLight,
               onClick = {
                   SoundManager.playPageTurn()
                   navController.navigate("camera?layout=SPLIT")
               },
               modifier = Modifier.weight(1f)
           )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 16.dp)) {
           InteractiveLayoutCard(
               title = "Manga Grid",
               subtitle = "3-panel storytelling",
               color = SkyBlueLight,
               onClick = {
                   SoundManager.playPageTurn()
                   navController.navigate("camera?layout=MANGA")
               },
               modifier = Modifier.weight(1f)
           )
           InteractiveLayoutCard(
               title = "Action Hero",
               subtitle = "Dynamic poster board",
               color = White,
               onClick = {
                   SoundManager.playPageTurn()
                   navController.navigate("camera?layout=HERO")
               },
               modifier = Modifier.weight(1f)
           )
        }
    }
}

@Composable
fun InteractiveLayoutCard(
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val shadowOffset by animateDpAsState(
        targetValue = if (isPressed) 0.dp else 6.dp, 
        animationSpec = spring(),
        label = "shadow"
    )
    val translation by animateDpAsState(
        targetValue = if (isPressed) 6.dp else 0.dp,
        animationSpec = spring(),
        label = "translation"
    )

    Box(
        modifier = modifier
            .padding(bottom = 6.dp, end = 6.dp)
            .offset(x = translation, y = translation)
            .comicShadow(offset = shadowOffset, color = PitchBlack)
            .border(3.dp, PitchBlack)
            .background(color)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(14.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                color = PitchBlack,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = PitchBlack.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}

