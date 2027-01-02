package com.aurora.player.presentation.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aurora.player.AppInfo
import com.aurora.player.design.components.Logo
import kotlinx.coroutines.delay

/** Mostrada somente enquanto o motor de mídia e o banco são abertos. */
@Composable
fun SplashScreen(font: FontFamily) {
    val entrance = remember { Animatable(0f) }
    var slow by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entrance.animateTo(1f, tween(250)) }
    // O indicador só aparece se a inicialização realmente demorar.
    LaunchedEffect(Unit) {
        delay(700)
        slow = true
    }

    Box(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(Color(0xFF10162B), Color(0xFF171A3D), Color(0xFF221742))),
        ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.graphicsLayer {
                alpha = entrance.value
                scaleX = 0.92f + 0.08f * entrance.value
                scaleY = 0.92f + 0.08f * entrance.value
            },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Logo(Modifier.size(96.dp))
            Spacer(Modifier.height(20.dp))
            Text(AppInfo.NAME, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, fontFamily = font)
            Spacer(Modifier.height(24.dp))
            Box(Modifier.width(160.dp).height(4.dp)) {
                if (slow) LinearProgressIndicator(Modifier.width(160.dp))
            }
        }
    }
}
