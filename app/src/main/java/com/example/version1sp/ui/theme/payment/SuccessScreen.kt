package com.example.version1sp.ui.theme.payment

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.version1sp.R
import com.example.version1sp.ui.theme.landing.StartButton
import com.example.version1sp.ui.theme.LocalScale

@Composable
fun SuccessScreen(onContinueClick: () -> Unit) {
    val s = LocalScale.current
    val isDarkBg = androidx.compose.material3.MaterialTheme.colorScheme.background == Color(0xFF121212) || androidx.compose.material3.MaterialTheme.colorScheme.background == Color.Black
    Box(modifier = Modifier.fillMaxSize().background(androidx.compose.material3.MaterialTheme.colorScheme.background)) {
         if (!isDarkBg) {
             Image(
                 painter = painterResource(R.drawable.dasvec),
                 contentDescription = "bg",
                 contentScale = ContentScale.None,
                 modifier = Modifier.fillMaxSize()
             )
         }
         
         Column(
             modifier = Modifier
                 .fillMaxSize()
                 .padding(26.dp),
             horizontalAlignment = Alignment.CenterHorizontally,
             verticalArrangement = Arrangement.Center
         ) {
             Icon(
                 imageVector = Icons.Default.CheckCircle,
                 contentDescription = "Success",
                 tint = Color(0xFF00C853),
                 modifier = Modifier.size((100 * s).dp)
             )
             Spacer(modifier = Modifier.height((24 * s).dp))
             Text(
                 text = "Payment Successful!",
                 fontSize = (24 * s).sp,
                 fontWeight = FontWeight.Bold,
                 color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
             )
             Spacer(modifier = Modifier.height((48 * s).dp))
             StartButton(text = "Continue", onClick = onContinueClick)
         }
    }
}
