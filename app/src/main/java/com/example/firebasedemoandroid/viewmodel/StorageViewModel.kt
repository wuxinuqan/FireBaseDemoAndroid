package com.example.firebasedemoandroid.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebasedemoandroid.FirebaseManager
import com.google.firebase.storage.StorageException
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class StorageFile(
    val name: String,
    val url: String,
    val size: Long,
    val created: Long
)

data class StorageState(
    val isLoading: Boolean = false,
    val files: List<StorageFile> = emptyList(),
    val uploadProgress: Float = 0f,
    val currentFileUrl: String? = null,
    val error: String? = null,
    val successMessage: String? = null
)

class StorageViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = FirebaseManager.getStorage()

    private val _storageState = MutableStateFlow(StorageState())
    val storageState: StateFlow<StorageState> = _storageState.asStateFlow()

    fun uploadFile(fileUri: Uri, path: String, fileName: String) {
        viewModelScope.launch {
            _storageState.value = _storageState.value.copy(
                isLoading = true,
                uploadProgress = 0f,
                error = null
            )

            try {
                val reference = storage.reference.child("$path/$fileName")
                val metadata = StorageMetadata.Builder()
                    .setContentType("application/octet-stream")
                    .build()

                reference.putFile(fileUri, metadata)
                    .addOnProgressListener { snapshot ->
                        val progress = (100.0 * snapshot.bytesTransferred / snapshot.totalByteCount).toFloat()
                        _storageState.value = _storageState.value.copy(uploadProgress = progress)
                    }
                    .await()

                val downloadUrl = reference.downloadUrl.await()
                val fileSize = reference.metadata.await().sizeBytes ?: 0L

                _storageState.value = StorageState(
                    isLoading = false,
                    uploadProgress = 100f,
                    currentFileUrl = downloadUrl.toString(),
                    successMessage = "文件上传成功",
                    files = _storageState.value.files + StorageFile(
                        name = fileName,
                        url = downloadUrl.toString(),
                        size = fileSize,
                        created = System.currentTimeMillis()
                    )
                )
                loadFiles(path)
            } catch (e: Exception) {
                val error = when ((e as StorageException)) {
                    else -> e.message ?: "文件上传失败"
                }
                _storageState.value = _storageState.value.copy(
                    isLoading = false,
                    error = error
                )
            }
        }
    }

    fun loadFiles(path: String) {
        viewModelScope.launch {
            _storageState.value = _storageState.value.copy(isLoading = true, error = null)

            try {
                val listResult = storage.reference.child(path)
                    .listAll()
                    .await()

                val files = listResult.items.map { storageReference ->
                    val metadata = storageReference.metadata.await()
                    val url = storageReference.downloadUrl.await()

                    StorageFile(
                        name = storageReference.name,
                        url = url.toString(),
                        size = metadata.sizeBytes ?: 0L,
                        created = metadata.creationTimeMillis
                    )
                }

                _storageState.value = StorageState(
                    isLoading = false,
                    files = files
                )
            } catch (e: Exception) {
                _storageState.value = _storageState.value.copy(
                    isLoading = false,
                    error = e.message ?: "加载文件列表失败"
                )
            }
        }
    }

    fun deleteFile(path: String, fileName: String) {
        viewModelScope.launch {
            _storageState.value = _storageState.value.copy(isLoading = true, error = null)

            try {
                storage.reference.child("$path/$fileName")
                    .delete()
                    .await()

                val updatedFiles = _storageState.value.files.filter { it.name != fileName }

                _storageState.value = StorageState(
                    isLoading = false,
                    files = updatedFiles,
                    successMessage = "文件删除成功"
                )
            } catch (e: Exception) {
                _storageState.value = _storageState.value.copy(
                    isLoading = false,
                    error = e.message ?: "文件删除失败"
                )
            }
        }
    }

    fun getFileDownloadUrl(path: String, fileName: String) {
        viewModelScope.launch {
            _storageState.value = _storageState.value.copy(isLoading = true, error = null)

            try {
                val url = storage.reference.child("$path/$fileName")
                    .downloadUrl
                    .await()

                _storageState.value = StorageState(
                    isLoading = false,
                    currentFileUrl = url.toString()
                )
            } catch (e: Exception) {
                _storageState.value = _storageState.value.copy(
                    isLoading = false,
                    error = e.message ?: "获取文件URL失败"
                )
            }
        }
    }

    fun clearMessages() {
        _storageState.value = _storageState.value.copy(
            error = null,
            successMessage = null,
            currentFileUrl = null,
            uploadProgress = 0f
        )
    }
}