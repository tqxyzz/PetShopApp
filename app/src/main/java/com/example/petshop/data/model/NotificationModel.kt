package com.example.petshop.data.model

data class NotificationModel(
    val id: String = "",
    val ma_tai_khoan: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "Đơn hàng", // Đơn hàng, Khuyến mãi, Tài khoản, Thú cưng
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
