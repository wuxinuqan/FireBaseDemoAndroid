package com.example.firebasedemoandroid

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.messaging.FirebaseMessaging

object FirebaseManager {
    private var isInitialized = false

    fun initialize(context: Context) {
        if (!isInitialized) {
            // Firebase is automatically initialized by google-services plugin
            // We just need to get the instances here
            isInitialized = true
        }
    }

    fun getAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    fun getFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    fun getStorage(): FirebaseStorage {
        return FirebaseStorage.getInstance()
    }

    fun getMessaging(): FirebaseMessaging {
        return FirebaseMessaging.getInstance()
    }
}