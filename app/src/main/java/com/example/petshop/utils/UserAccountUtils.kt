package com.example.petshop.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object UserAccountUtils {

    /**
     * Lấy ma_tai_khoan của người dùng hiện tại từ Firestore collection "accounts" theo Email.
     * Nếu người dùng chưa đăng nhập hoặc không tìm thấy, tự động fallback an toàn về "acc_002".
     */
    fun fetchCurrentAccountId(onResult: (String) -> Unit) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val userEmail = currentUser?.email?.trim()?.lowercase()

        if (!userEmail.isNullOrBlank()) {
            // Map sample emails directly to sample ma_tai_khoan for seamless integration
            if (userEmail == "trinhquy@gmail.com") {
                onResult("acc_002")
                return
            }
            if (userEmail == "admin@petshop.com") {
                onResult("acc_001")
                return
            }

            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("accounts")
                    .whereEqualTo("email", currentUser.email?.trim())
                    .get()
                    .addOnSuccessListener { snapshot ->
                        if (snapshot != null && !snapshot.isEmpty) {
                            val accId = snapshot.documents.first().getString("ma_tai_khoan")
                            if (!accId.isNullOrBlank()) {
                                onResult(accId)
                                return@addOnSuccessListener
                            }
                        }
                        onResult(currentUser.uid)
                    }
                    .addOnFailureListener {
                        onResult(currentUser.uid)
                    }
            } catch (e: Exception) {
                onResult(currentUser.uid)
            }
        } else {
            onResult("user_default")
        }
    }
}
