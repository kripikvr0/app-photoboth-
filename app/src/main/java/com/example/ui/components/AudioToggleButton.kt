package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.White
import com.example.utils.SoundManager

@Composable
fun AudioToggleButton(modifier: Modifier = Modifier) {
    var isMuted by remember { mutableStateOf(SoundManager.isMuted()) }

    ComicButton(
        onClick = {
            SoundManager.toggleMute()
            isMuted = SoundManager.isMuted()
            SoundManager.playClick()
        },
        color = White,
        modifier = modifier
    ) {
        if (isMuted) {
            Icon(imageVector = Icons.Default.VolumeOff, contentDescription = "Unmute", tint = PitchBlack)
        } else {
            Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Mute", tint = PitchBlack)
        }
    }
}
