package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.BmsViewModel
import com.example.ui.components.DreamGearsLogo
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.TechDarkBg
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    viewModel: BmsViewModel,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    var bootText by remember { mutableStateOf("BOOTING DGBMS CORE...") }
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        visible = true
        alphaAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(1000, easing = FastOutSlowInEasing)
        )
        
        // Cycle through some high-tech phrases
        delay(400)
        bootText = "LOADING CAN-BUS CONTROLLERS..."
        delay(400)
        bootText = "MOUNTING PROTOCOLS (JBD, JK, DALY)..."
        delay(450)
        bootText = "SECURING TRANSMISSION PORTS..."
        delay(350)
        bootText = "SYSTEM READY."
        delay(200)
        
        viewModel.dismissSplash()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(TechDarkBg, Color(0xFF07090E))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(1200)) + scaleIn(animationSpec = tween(1000))
            ) {
                DreamGearsLogo(
                    size = 190.dp,
                    showText = true,
                    lightBackground = false
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Progress bar and booting texts
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(alphaAnim.value)
            ) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .width(200.dp)
                        .height(4.dp),
                    color = NeonBlue,
                    trackColor = Color(0xFF1D2636)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = bootText,
                    color = NeonBlue.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "V3.5.2-RELEASE",
                    color = Color.Gray,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
