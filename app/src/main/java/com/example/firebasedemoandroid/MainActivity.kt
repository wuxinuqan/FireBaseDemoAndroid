package com.example.firebasedemoandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.firebasedemoandroid.ui.screen.AuthScreen
import com.example.firebasedemoandroid.ui.screen.MainScreen
import com.example.firebasedemoandroid.ui.theme.FireBaseDemoAndroidTheme
import com.example.firebasedemoandroid.viewmodel.AuthViewModel
import com.example.firebasedemoandroid.viewmodel.DatabaseViewModel
import com.example.firebasedemoandroid.viewmodel.MessagingViewModel
import com.example.firebasedemoandroid.viewmodel.StorageViewModel
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {

    private val authViewModel by viewModels<AuthViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        FirebaseAuth.getInstance().firebaseAuthSettings.setAppVerificationDisabledForTesting(true)
        // Initialize Firebase
        FirebaseManager.initialize(this)
        setContent {
            FireBaseDemoAndroidTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FirebaseDemoApp(authViewModel)
                }
            }
        }
    }
}

@Composable
fun FirebaseDemoApp(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val authState by authViewModel.authState.collectAsState()

    var startDestination by remember { mutableStateOf("auth") }

    // Update start destination based on auth state
    LaunchedEffect(authState.isLoggedIn) {
        startDestination = if (authState.isLoggedIn) "main" else "auth"
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("auth") {
            AuthScreen(
                authViewModel = authViewModel,
                onAuthSuccess = {
                    navController.navigate("main") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }

        composable("main") {
            MainScreen(
                navController = navController,
                authViewModel = authViewModel,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate("auth") {
                        popUpTo("main") { inclusive = true }
                    }
                }
            )
        }
    }
}