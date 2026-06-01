package com.example.version1sp.ui.theme.landing

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
// ... other imports
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.version1sp.R
import com.example.version1sp.ui.theme.PageIndicator
import com.example.version1sp.ui.theme.LocalScale

// ... other imports

@Composable
fun WelcomeBackground() {
    Image(
        painter = painterResource(R.drawable.bgvector),
        contentDescription = "bg_vector",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun WelcomeScreen(onStartClick: () -> Unit) {
    val s = LocalScale.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        WelcomeBackground()
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .systemBarsPadding()
                .padding(horizontal = 32.dp)
                .padding(bottom = (48 * s).dp)
        ) {

            Text(
                text = "Simple.Paperless.\nSecure.",
                color = Color(0xFF313234),
                fontSize = (32 * s).sp,
                fontWeight = FontWeight.Bold,
                lineHeight = (40 * s).sp
            )

            Spacer(Modifier.height((24 * s).dp))

            PageIndicator(
                pageCount = 3,
                currentPage = 0
            )
            Spacer(Modifier.height((32 * s).dp))
            StartButton(
                text = "Start",
                onClick = onStartClick
            )
        }


    }
}

@Composable
fun StartButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val s = LocalScale.current
    Box(modifier = modifier)
    {
        Button(
            onClick = onClick,
            modifier = Modifier
                .height((69 * s).dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape((28 * s).dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF313234)
            )
        ) {
            Text(
                text = text,
                style = TextStyle(
                    fontSize = (19 * s).sp,
                    lineHeight = (23.62f * s).sp,
                    fontWeight = FontWeight(590),
                    color = Color(0xFFFFFFFF),
                    textAlign = TextAlign.Center,
                    letterSpacing = 0.38.sp,
                )

            )
        }
    }
}