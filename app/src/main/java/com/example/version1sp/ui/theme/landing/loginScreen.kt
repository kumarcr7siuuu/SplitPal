package com.example.splipal

import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.version1sp.R
import com.example.version1sp.ui.theme.PageIndicator
import com.example.version1sp.ui.theme.LocalScale


@Composable
fun LoginBackground() {
    Image(
        modifier = Modifier.fillMaxWidth().fillMaxHeight(),
        painter = painterResource(R.drawable.login),
        contentDescription = "bg_vector"
    )
}



@Composable
fun SpliPalLoginScreen(viewModel: com.example.version1sp.MainViewModel, onLoginSuccess: () -> Unit, onNavigateToSignup: () -> Unit) {
    var isLogin by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val s = LocalScale.current

    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null
            ) { focusManager.clearFocus() }
    ) {
        // Decorative wave lines (you can add custom drawing here)
LoginBackground()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 22.dp)
                .padding(top = 40.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Title
            Text(
                text = "SplitPal",
                fontSize = (64 * s).sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                letterSpacing = 0.04.sp,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = "Enjoy together , happy and share\nyour time with transaction .",
                fontSize = (18 * s).sp,
                color = Color.Gray,
                lineHeight = (28 * s).sp,
                letterSpacing = -0.04.sp,
                )

            Spacer(modifier = Modifier.height((32 * s).dp))

            // Toggle Button (Login/Signup)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((56 * s).dp)
                    .clip(RoundedCornerShape((28 * s).dp))
                    .background(Color(0xFFE8E8E8)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Login Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape((28 * s).dp))
                        .background(if (isLogin) Color(0xFF2C2C2C) else Color.Transparent)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Login",
                        fontSize = (18 * s).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isLogin) Color.White else Color.Gray
                    )
                }

                // Signup Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape((28 * s).dp))
                        .clickable { onNavigateToSignup() }
                        .background(if (!isLogin) Color(0xFF2C2C2C) else Color.Transparent)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Signup",
                        fontSize = (18 * s).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (!isLogin) Color.White else Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height((24 * s).dp))

            // Email Input
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Phone number.") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height((70 * s).dp),
                shape = RoundedCornerShape((16 * s).dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFFF5F5F5),
                    focusedContainerColor = Color(0xFFF5F5F5),
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = Color(0xFF2C2C2C)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password Input
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password.") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height((70 * s).dp),
                shape = RoundedCornerShape((16 * s).dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFFF5F5F5),
                    focusedContainerColor = Color(0xFFF5F5F5),
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = Color(0xFF2C2C2C)
                )
            )

            Spacer(modifier = Modifier.weight(1f))

//            // "OR" divider with lines
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                verticalAlignment = Alignment.CenterVertically,
//                horizontalArrangement = Arrangement.Center
//            ) {
//                Divider(
//                    modifier = Modifier.weight(1f),
//                    color = Color.LightGray,
//                    thickness = 1.dp
//                )
//                Text(
//                    text = "or",
//                    modifier = Modifier.padding(horizontal = 16.dp),
//                    fontSize = 16.sp,
//                    color = Color.Gray
//                )
//                Divider(
//                    modifier = Modifier.weight(1f),
//                    color = Color.LightGray,
//                    thickness = 1.dp
//                )
//            }
//
//            Spacer(modifier = Modifier.height(32.dp))
//
//            // Login with Google Button
//            Button(
//                onClick = { /* Handle Google login */ },
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(56.dp),
//                shape = RoundedCornerShape(28.dp),
//                colors = ButtonDefaults.buttonColors(
//                    containerColor = Color(0xFF2C2C2C)
//                )
//            ) {
//                Row(
//                    verticalAlignment = Alignment.CenterVertically,
//                    horizontalArrangement = Arrangement.Center
//                ) {
//                    // Google Icon (you'll need to add the actual icon)
//                    Text(
//                        text = "G",
//                        fontSize = 20.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = Color.White,
//                        modifier = Modifier.padding(end = 12.dp)
//                    )
//                    Text(
//                        text = "Login with Google",
//                        fontSize = 18.sp,
//                        fontWeight = FontWeight.SemiBold,
//                        color = Color.White
//                    )
//                }
//            }


            // Page Indicator Dots
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                PageIndicator(3, 1)
            }
            Spacer(modifier = Modifier.height((12 * s).dp))

            // Main Login Button
            Button(
                onClick = { 
                    if (isLogin) {
                        viewModel.login(email, password, onSuccess = onLoginSuccess)
                    } else {
                        // Handle Signup
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height((59 * s).dp),
                shape = RoundedCornerShape((28 * s).dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF313234)
                )
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size((24 * s).dp))
                } else {
                    Text(
                        text = if (isLogin) "Login" else "Signup",
                        fontSize = (18 * s).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
            
            if (viewModel.error != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = viewModel.error ?: "",
                    color = Color.Red,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
//@Preview(showBackground = true)
//@Composable
//fun SpliPalApp() {
//
//        SpliPalLoginScreen()
//    }
