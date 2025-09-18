package com.mandy.findbuddy

import android.app.Application
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.firestore.SetOptions

class FindBuddyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // 保存 FCM token
        FirebaseMessaging.getInstance().token.addOnSuccessListener { tok ->
            val uid = FirebaseAuth.getInstance().uid ?: return@addOnSuccessListener
            FirebaseFirestore.getInstance().collection("users")
                .document(uid).set(mapOf("fcm" to tok), SetOptions.merge())
        }
    }
}
