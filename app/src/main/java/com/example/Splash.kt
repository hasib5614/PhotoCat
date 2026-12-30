package com.example

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun Splash(onDone: () -> Unit) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        t.animateTo(1f, tween(5000, easing = LinearEasing))
        onDone()
    }
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF1B1035), Color(0xFF05030D)))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                rotationY = sin(t.value * 4 * PI).toFloat() * 30f
                rotationX = sin(t.value * 2 * PI).toFloat() * 10f
                val zoom = 0.5f + 0.5f * (t.value * 4f).coerceAtMost(1f)
                scaleX = zoom
                scaleY = zoom
                cameraDistance = 12f * density
            }.padding(24.dp)
        ) {
            Line("PhotoCat", 46, Color(0xFFFFD54F))
            Spacer(Modifier.height(28.dp))
            Line("Owner: Masum", 24, Color.White)
            Line("Developer: Hasib", 22, Color.White)
            Spacer(Modifier.height(12.dp))
            Line("Contact Developer: 01306042918", 16, Color(0xFF80DEEA))
        }
    }
}

@Composable
private fun Line(text: String, size: Int, color: Color) = Text(
    text,
    style = TextStyle(
        color = color, fontSize = size.sp, fontWeight = FontWeight.Bold,
        shadow = Shadow(Color(0xFF7E57C2), Offset(6f, 8f), 2f)
    )
)
