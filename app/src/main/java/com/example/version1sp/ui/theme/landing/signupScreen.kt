package com.example.version1sp.ui.theme.landing

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.version1sp.R
import com.example.version1sp.ui.theme.PageIndicator
import com.example.version1sp.MainViewModel

@Composable
fun SignupBackground() {
    Image(
        modifier = Modifier.fillMaxWidth().fillMaxHeight(),
        painter = painterResource(R.drawable.login), // Reusing the login background as requested/implied
        contentDescription = "bg_vector"
    )
}

@Composable
fun SpliPalSignupScreen(
    viewModel: MainViewModel? = null, 
    onSignupSuccess: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    // State for inputs
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    
    // UI is in "Signup" mode
    val isLogin = false

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        SignupBackground()
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp)
                .padding(top = 40.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Title
            Text(
                text = "SpliPal",
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                letterSpacing = 0.04.sp,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = "Enjoy together , happy and share\nyour time with transaction .",
                fontSize = 18.sp,
                color = Color.Gray,
                lineHeight = 28.sp,
                letterSpacing = -0.04.sp,
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Toggle Button (Login/Signup)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFFE8E8E8)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Login Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(28.dp))
                        .clickable { onNavigateToLogin() }
                        .background(Color.Transparent)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Login",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Gray
                    )
                }

                // Signup Button (Active)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFF2C2C2C))
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Signup",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Email Input
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email.") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(16.dp),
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
                    .height(60.dp),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFFF5F5F5),
                    focusedContainerColor = Color(0xFFF5F5F5),
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = Color(0xFF2C2C2C)
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            // Confirm Password Input (New)
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Confirm Password.") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFFF5F5F5),
                    focusedContainerColor = Color(0xFFF5F5F5),
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = Color(0xFF2C2C2C)
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // "OR" divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Divider(
                    modifier = Modifier.weight(1f),
                    color = Color.LightGray,
                    thickness = 1.dp
                )
                Text(
                    text = "or",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    fontSize = 16.sp,
                    color = Color.Gray
                )
                Divider(
                    modifier = Modifier.weight(1f),
                    color = Color.LightGray,
                    thickness = 1.dp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Signup with Google Button
            Button(
                onClick = { /* Handle Google signup */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2C2C2C)
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Placeholder for G icon
                    Text(
                        text = "G", 
                        fontSize = 20.sp, 
                        fontWeight = FontWeight.Bold, 
                        color = Color.White,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Text(
                        text = "Signup with Google",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            
            // Page Indicator
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                 PageIndicator(3, 1) // Using 1 (second page) as this is likely the step after welcome? Or matching the image which shows dots.
            }
           
            Spacer(modifier = Modifier.height(12.dp))

            // Signup Button
            Button(
                onClick = { 
                     // Handle signup logic
                     if (password == confirmPassword && email.isNotEmpty() && password.isNotEmpty()) {
                        viewModel?.signup(email, password, onSignupSuccess)
                     }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(59.dp)
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(28.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF313234)
                )
            ) {
                 Text(
                    text = "Signup",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}
