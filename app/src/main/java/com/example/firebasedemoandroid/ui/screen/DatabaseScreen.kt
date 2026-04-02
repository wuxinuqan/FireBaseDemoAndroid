package com.example.firebasedemoandroid.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.firebasedemoandroid.viewmodel.DatabaseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatabaseScreen(
    databaseViewModel: DatabaseViewModel,
    authViewModel: com.example.firebasedemoandroid.viewmodel.AuthViewModel
) {
    val databaseState by databaseViewModel.databaseState.collectAsState()
    val authState by authViewModel.authState.collectAsState()

    // Document ID query states
    var showDocumentQueryDialog by remember { mutableStateOf(false) }
    var documentIdInput by remember { mutableStateOf("YFQ0XF7pOkbqTLJBgaou") }
    var showDeleteDocumentDialog by remember { mutableStateOf(false) }

    // Document edit states
    var showEditDocumentDialog by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf("") }
    var editEmail by remember { mutableStateOf("") }

    // Add document states
    var showAddDocumentDialog by remember { mutableStateOf(false) }
    var addName by remember { mutableStateOf("") }
    var addEmail by remember { mutableStateOf("") }
    var addPassword by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("数据库操作") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // User info
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "当前用户: ${authState.user ?: "未登录"}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Document ID Query Section
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("按ID查询文档", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = documentIdInput,
                            onValueChange = { documentIdInput = it },
                            label = { Text("文档ID") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                if (documentIdInput.isNotEmpty()) {
                                    databaseViewModel.loadDocumentById(documentIdInput)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !databaseState.isLoading && documentIdInput.isNotEmpty()
                        ) {
                            Icon(Icons.Default.Search, null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("查询")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Document Details Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (databaseState.currentDocument != null)
                        MaterialTheme.colorScheme.tertiaryContainer
                    else
                        MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "文档详情",
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (databaseState.currentDocument == null) {
                        Text(
                            text = "请输入文档ID进行查询",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        val document = databaseState.currentDocument
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "ID: ${document?.id}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "用户名: ${document?.getString("name") ?: "无"}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "邮箱: ${document?.getString("email") ?: "无"}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "创建时间: ${formatTimestamp(document?.getLong("createdAt") ?: System.currentTimeMillis())}",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    editName = document?.getString("name") ?: ""
                                    editEmail = document?.getString("email") ?: ""
                                    showEditDocumentDialog = true
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Edit, null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("编辑文档")
                            }

                            Button(
                                onClick = {
                                    showDeleteDocumentDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Delete, null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("删除文档")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Add Document Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "新增文档",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            addName = ""
                            addEmail = ""
                            addPassword = ""
                            showAddDocumentDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("新增用户文档")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Edit Document Dialog
            if (showEditDocumentDialog) {
                AlertDialog(
                    onDismissRequest = { showEditDocumentDialog = false },
                    title = { Text("编辑文档") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = editName,
                                onValueChange = { editName = it },
                                label = { Text("用户名") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = editEmail,
                                onValueChange = { editEmail = it },
                                label = { Text("邮箱") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val documentId = databaseState.currentDocument?.id ?: documentIdInput
                                databaseViewModel.updateDocument(documentId, editName, editEmail)
                                showEditDocumentDialog = false
                            }
                        ) {
                            Text("保存")
                        }
                    },
                    dismissButton = {
                        Button(
                            onClick = { showEditDocumentDialog = false }
                        ) {
                            Text("取消")
                        }
                    }
                )
            }

            // Add Document Dialog
            if (showAddDocumentDialog) {
                AlertDialog(
                    onDismissRequest = { showAddDocumentDialog = false },
                    title = { Text("新增用户文档") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = addName,
                                onValueChange = { addName = it },
                                label = { Text("用户名") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = addEmail,
                                onValueChange = { addEmail = it },
                                label = { Text("邮箱") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                            )
                            OutlinedTextField(
                                value = addPassword,
                                onValueChange = { addPassword = it },
                                label = { Text("密码") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (addName.isNotEmpty() && addEmail.isNotEmpty() && addPassword.isNotEmpty()) {
                                    databaseViewModel.addDocument(addName, addEmail, addPassword)
                                    showAddDocumentDialog = false
                                }
                            },
                            enabled = addName.isNotEmpty() && addEmail.isNotEmpty() && addPassword.isNotEmpty()
                        ) {
                            Text("创建")
                        }
                    },
                    dismissButton = {
                        Button(
                            onClick = { showAddDocumentDialog = false }
                        ) {
                            Text("取消")
                        }
                    }
                )
            }

            // Delete Document Dialog
            if (showDeleteDocumentDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDocumentDialog = false },
                    title = { Text("确认删除") },
                    text = {
                        Text("确定要删除这个文档吗？此操作无法撤销。")
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val documentId = databaseState.currentDocument?.id ?: documentIdInput
                                databaseViewModel.deleteDocument(documentId)
                                showDeleteDocumentDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("删除")
                        }
                    },
                    dismissButton = {
                        Button(
                            onClick = { showDeleteDocumentDialog = false }
                        ) {
                            Text("取消")
                        }
                    }
                )
            }

            // Error message
            databaseState.error?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                LaunchedEffect(error) {
                    kotlinx.coroutines.delay(3000)
                    databaseViewModel.clearMessages()
                }
            }

            // Success message
            databaseState.successMessage?.let { message ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                LaunchedEffect(message) {
                    kotlinx.coroutines.delay(3000)
                    databaseViewModel.clearMessages()
                }
            }
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val format = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
    return format.format(date)
}
