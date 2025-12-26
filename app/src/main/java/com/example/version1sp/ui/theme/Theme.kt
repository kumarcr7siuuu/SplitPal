package com.example.version1sp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun Version1SpTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// (Note: This is a conceptual example. A full implementation is complex.)
class ContinuousCornerShape(private val radius: Dp) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val radiusPx = with(density) { radius.toPx() }
        val path = Path().apply {
            // Complex path drawing using cubic/quadratic Bézier curves
            // instead of simple arcs to create the continuous, smooth transition.
            // ... (moveTo, cubicTo, lineTo logic goes here) ...

            // For example, an over-simplified squircle concept:
            // This is NOT a copy/paste solution for a true squircle,
            // but shows where the logic goes.
            moveTo(size.width, size.height - radiusPx)
            cubicTo(
                size.width, size.height - 0.5f * radiusPx,
                size.width - 0.5f * radiusPx, size.height,
                size.width - radiusPx, size.height
            )
            // ... continue around the shape ...
            close()
        }
        return Outline.Generic(path)
    }
}


/**
 * A composable that displays a row of dots to indicate the current page.
 *
 * @param pageCount The total number of pages (dots).
 * @param currentPage The index of the currently active page (dot).
 * @param modifier Optional modifier for the Row.
 */
@Composable
fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp), // Space between dots
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            IndicatorDot(isActive = (index == currentPage))
        }
    }
}

/**
 * A private helper composable for drawing a single animated dot.
 */
@Composable
private fun IndicatorDot(isActive: Boolean) {
    // Use the same dark color as your button
    val activeColor = Color(0xFF313234)
    // A light gray for inactive dots
    val inactiveColor = Color(0xFFD0D0D0)
    val dotHeight = 8.dp
    val activeWidth = 24.dp

    // Animate the color
    val color by animateColorAsState(
        targetValue = if (isActive) activeColor else inactiveColor,
        animationSpec = tween(300),
        label = "DotColorAnimation"
    )

    // Animate the width
    val width by animateDpAsState(
        targetValue = if (isActive) activeWidth else dotHeight,
        animationSpec = tween(300),
        label = "DotWidthAnimation"
    )

    Box(
        modifier = Modifier
            .height(dotHeight)
            .width(width)
            // Use a large corner radius to create the stadium/circle shape
            .clip(RoundedCornerShape(50))
            .background(color)
    )
}