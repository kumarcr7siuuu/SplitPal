package com.example.version1sp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.splipal.LoginBackground
import com.example.splipal.SpliPalLoginScreen
import com.example.version1sp.ui.theme.Version1SpTheme
import com.example.version1sp.ui.theme.landing.WelcomeScreen
//import com.example.version1sp.ui.theme.landing.LoginScreen

import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            var currentScreen by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(Screen.DASHBOARD) }

            Version1SpTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentScreen) {
                            Screen.WELCOME -> WelcomeScreen(onStartClick = { currentScreen = Screen.LOGIN })
                            Screen.LOGIN -> SpliPalLoginScreen(
                                viewModel = viewModel,
                                onLoginSuccess = { currentScreen = Screen.DASHBOARD },
                                onNavigateToSignup = { currentScreen = Screen.SIGNUP }
                            )
                            Screen.SIGNUP -> com.example.version1sp.ui.theme.landing.SpliPalSignupScreen(
                                viewModel = viewModel,
                                onSignupSuccess = { currentScreen = Screen.LOGIN },
                                onNavigateToLogin = { currentScreen = Screen.LOGIN }
                            )
                            Screen.DASHBOARD -> {
                                com.example.version1sp.ui.theme.Dash.SpliPalApp(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

enum class Screen { WELCOME, LOGIN, SIGNUP, DASHBOARD }


