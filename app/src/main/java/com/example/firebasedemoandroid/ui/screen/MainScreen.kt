package com.example.firebasedemoandroid.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.firebasedemoandroid.viewmodel.AuthViewModel
import com.example.firebasedemoandroid.viewmodel.DatabaseViewModel
import com.example.firebasedemoandroid.viewmodel.MessagingViewModel
import com.example.firebasedemoandroid.viewmodel.StorageViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    onLogout: () -> Unit
) {
    val authState by authViewModel.authState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Firebase Demo") },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Database") },
                    label = { Text("数据库") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Storage") },
                    label = { Text("存储") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Notifications, contentDescription = "Messaging") },
                    label = { Text("推送") },
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // User info card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "欢迎回来!",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "当前用户: ${authState.user ?: "未登录"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Content based on selected tab
            when (selectedTab) {
                0 -> {
                    val databaseViewModel: DatabaseViewModel = viewModel()
                    DatabaseScreen(databaseViewModel, authViewModel)
                }
                1 -> {
                    val storageViewModel: StorageViewModel = viewModel()
                    StorageScreen(storageViewModel)
                }
                2 -> {
                    val messagingViewModel: MessagingViewModel = viewModel()
                    MessagingScreen(messagingViewModel)
                }
            }
        }
    }
}