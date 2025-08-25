package com.mdy.shared.network

import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore

object FireStoreInstance {
    val database: FirebaseFirestore by lazy {
        Firebase.firestore
    }
}