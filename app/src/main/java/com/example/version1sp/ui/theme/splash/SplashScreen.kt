package com.example.version1sp.ui.theme.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.version1sp.R
import kotlinx.coroutines.delay

/**
 * Animated splash screen for SplitPal.
 *
 * Animation: "SpliPal" text slides from the right edge to center,
 * simultaneously fading from transparent to fully opaque and scaling
 * up slightly — giving a smooth "materialise from the right" feel.
 *
 * @param onSplashFinished called once the animation is done AND the
 *        minimum display time (2 s) has elapsed.  The caller should
 *        transition to the next screen.
 */
@Composable
fun SplashScreen(onSplashFinished: () -> Unit) {

    // ── animation trigger ─────────────────────────────────────────────
    var startAnimation by remember { mutableStateOf(false) }

    // Kick off the animation on first composition
    LaunchedEffect(Unit) {
        startAnimation = true
        // Guarantee the splash is visible for at least 2 seconds
        delay(2_000L)
        onSplashFinished()
    }

    // ── animated values ───────────────────────────────────────────────
    val transition = updateTransition(targetState = startAnimation, label = "splash")

    // Horizontal offset: starts at +300 dp off-screen, settles to 0
    val offsetX by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 1200, easing = EaseOutCubic) },
        label = "offsetX"
    ) { started -> if (started) 0f else 300f }

    // Alpha: transparent → fully opaque
    val alpha by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 1200, easing = EaseOutCubic) },
        label = "alpha"
    ) { started -> if (started) 1f else 0f }

    // Subtle scale: starts slightly smaller for a "coming into focus" feel
    val scale by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 1200, easing = EaseOutCubic) },
        label = "scale"
    ) { started -> if (started) 1f else 0.85f }

    // ── UI ────────────────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0F))      // near-black base
    ) {
        // Wave-pattern overlay (same wave lines, tinted dark grey)
        Image(
            painter = painterResource(R.drawable.splash_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize(),                   // subtle ghost of the wave
//            colorFilter = ColorFilter.tint(Color(0xFF9E9E9E))
        )

        // Centred "SpliPal" text with animation
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "SpliPal",
                color = Color.White,
                fontSize = 46.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.5).sp,
                modifier = Modifier
                    .graphicsLayer {
                        translationX = offsetX * density   // dp → px
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
            )
        }
    }
}
