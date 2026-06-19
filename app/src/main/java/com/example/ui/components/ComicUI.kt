package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PitchBlack

fun Modifier.comicShadow(
    offset: Dp = 8.dp,
    color: Color = PitchBlack,
    cornerRadius: Dp = 0.dp
) = this.drawBehind {
    val offsetPx = offset.toPx()
    drawIntoCanvas { canvas ->
        val paint = Paint().apply {
            this.color = color
            this.style = PaintingStyle.Fill
        }
        if (cornerRadius > 0.dp) {
            canvas.drawRoundRect(
                left = offsetPx,
                top = offsetPx,
                right = size.width + offsetPx,
                bottom = size.height + offsetPx,
                radiusX = cornerRadius.toPx(),
                radiusY = cornerRadius.toPx(),
                paint = paint
            )
        } else {
            canvas.drawRect(
                left = offsetPx,
                top = offsetPx,
                right = size.width + offsetPx,
                bottom = size.height + offsetPx,
                paint = paint
            )
        }
    }
}

@Composable
fun ComicButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    content: @Composable RowScope.() -> Unit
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
            .border(4.dp, PitchBlack)
            .background(color)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            content = { content() }
        )
    }
}

@Composable
fun ComicCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .padding(bottom = 8.dp, end = 8.dp)
            .comicShadow(offset = 8.dp, color = PitchBlack)
            .border(4.dp, PitchBlack)
            .background(color)
            .padding(16.dp),
        content = content
    )
}

fun Modifier.halftoneBackground(
    dotColor: Color = Color(0x0A000000), // very subtle translucent black for paper look
    spacing: Float = 40f,
    radius: Float = 4f
) = this.drawBehind {
    val width = size.width
    val height = size.height
    var x = spacing / 2
    while (x < width) {
        var y = spacing / 2
        while (y < height) {
            drawCircle(
                color = dotColor,
                radius = radius,
                center = Offset(x, y)
            )
            y += spacing
        }
        x += spacing
    }
}

