package com.example.petshop.data.model

import com.google.firebase.firestore.DocumentSnapshot

data class OrderModel(
    val id: String = "",
    val status: String = "",
    val timestamp: Long = 0L,
    val productNames: List<String> = emptyList(),
    val items: List<Map<String, Any>> = emptyList()
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): OrderModel {
            val id = doc.getString("ma_don_hang") ?: doc.id
            val status = doc.getString("trang_thai_don_hang") ?: "Chờ xác nhận"
            val timestamp = doc.getLong("timestamp") ?: doc.getDate("ngay_dat")?.time ?: System.currentTimeMillis()
            return OrderModel(
                id = id,
                status = status,
                timestamp = timestamp
            )
        }
    }
}
