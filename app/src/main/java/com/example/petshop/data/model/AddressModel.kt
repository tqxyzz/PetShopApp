package com.example.petshop.data.model

data class AddressModel(
    val id: String = "",
    val ma_tai_khoan: String = "",
    val fullName: String = "",
    val phoneNumber: String = "",
    val provinceCity: String = "",
    val district: String = "",
    val commune: String = "",
    val detailAddress: String = "",
    val note: String = "",
    val isDefault: Boolean = false,
    val addressType: String = "Nhà riêng" // Nhà riêng, Văn phòng
)
