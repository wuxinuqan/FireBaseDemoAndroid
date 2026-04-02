package com.example.firebasedemoandroid.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebasedemoandroid.FirebaseManager
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class DatabaseState(
    val isLoading: Boolean = false,
    val documents: List<DocumentSnapshot> = emptyList(),
    val currentDocument: DocumentSnapshot? = null,
    val error: String? = null,
    val successMessage: String? = null
)

class DatabaseViewModel(application: Application) : AndroidViewModel(application) {

    private val firestore = FirebaseManager.getFirestore()

    private val _databaseState = MutableStateFlow(DatabaseState())
    val databaseState: StateFlow<DatabaseState> = _databaseState.asStateFlow()

    // Document ID operations
    fun loadDocumentById(documentId: String) {
        viewModelScope.launch {
            _databaseState.value = _databaseState.value.copy(isLoading = true, error = null)

            try {
                val document = firestore.collection("users")
                    .document(documentId)
                    .get()
                    .await()

                if (document.exists()) {
                    _databaseState.value = DatabaseState(
                        isLoading = false,
                        currentDocument = document
                    )
                } else {
                    _databaseState.value = DatabaseState(
                        isLoading = false,
                        error = "文档不存在"
                    )
                }
            } catch (e: Exception) {
                _databaseState.value = _databaseState.value.copy(
                    isLoading = false,
                    error = e.message ?: "获取文档失败"
                )
            }
        }
    }

    fun updateDocument(documentId: String, name: String?, email: String?) {
        viewModelScope.launch {
            _databaseState.value = _databaseState.value.copy(isLoading = true, error = null)

            try {
                val updateData = mutableMapOf<String, Any>()
                name?.let { updateData["name"] = it }
                email?.let { updateData["email"] = it }
                updateData["updatedAt"] = System.currentTimeMillis()

                firestore.collection("users")
                    .document(documentId)
                    .update(updateData)
                    .await()

                _databaseState.value = DatabaseState(
                    isLoading = false,
                    successMessage = "文档更新成功"
                )
                // Reload document to show updated data
                loadDocumentById(documentId)
            } catch (e: Exception) {
                val error = when ((e as FirebaseFirestoreException)) {
                    else -> e.message ?: "更新文档失败"
                }
                _databaseState.value = _databaseState.value.copy(
                    isLoading = false,
                    error = error
                )
            }
        }
    }

    fun deleteDocument(documentId: String) {
        viewModelScope.launch {
            _databaseState.value = _databaseState.value.copy(isLoading = true, error = null)

            try {
                firestore.collection("users")
                    .document(documentId)
                    .delete()
                    .await()

                _databaseState.value = DatabaseState(
                    isLoading = false,
                    successMessage = "文档删除成功"
                )
                // Clear current document from state after deletion
                _databaseState.value = _databaseState.value.copy(currentDocument = null)
            } catch (e: Exception) {
                _databaseState.value = _databaseState.value.copy(
                    isLoading = false,
                    error = e.message ?: "删除文档失败"
                )
            }
        }
    }

    fun addDocument(name: String, email: String, password: String) {
        viewModelScope.launch {
            _databaseState.value = _databaseState.value.copy(isLoading = true, error = null)

            try {
                val documentData = mapOf(
                    "name" to name,
                    "email" to email,
                    "password" to password,
                    "createdAt" to System.currentTimeMillis()
                )

                // Auto-generate document ID
                val documentRef = firestore.collection("users").document()
                documentRef.set(documentData).await()

                _databaseState.value = DatabaseState(
                    isLoading = false,
                    successMessage = "文档创建成功，ID: ${documentRef.id}"
                )
                // Load the newly created document
                loadDocumentById(documentRef.id)
            } catch (e: Exception) {
                _databaseState.value = _databaseState.value.copy(
                    isLoading = false,
                    error = e.message ?: "创建文档失败"
                )
            }
        }
    }

    fun clearMessages() {
        _databaseState.value = _databaseState.value.copy(
            error = null,
            successMessage = null
        )
    }
}
