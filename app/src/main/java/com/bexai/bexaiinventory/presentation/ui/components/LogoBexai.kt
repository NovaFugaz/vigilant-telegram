package com.bexai.bexaiinventory.presentation.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bexai.bexaiinventory.presentation.ui.theme.BexAInventarioTheme
import com.bexai.bexaiinventory.presentation.ui.theme.NaranjaIntenso

// no se ocupa, pero ni idea por si se me ocurre algo
@Composable
fun LogoBexai(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp
) {
    // Animación de entrada
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val escala by animateFloatAsState(
        targetValue = if (visible) 1f else 0.5f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "escalaLogo"
    )
    val alfa by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "alfaLogo"
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = escala
                scaleY = escala
                alpha = alfa
            }
            .clip(RoundedCornerShape(size / 4))
            .background(NaranjaIntenso),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "BX",
            color = Color.White,
            fontSize = (size.value * 0.4f).sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LogoBexaiPreview() {
    BexAInventarioTheme {
        LogoBexai()
    }
}