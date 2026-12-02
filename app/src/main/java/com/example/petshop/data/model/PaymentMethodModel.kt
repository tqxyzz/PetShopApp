package com.example.petshop.data.model

data class PaymentMethodModel(
    val id: String = "",
    val ma_tai_khoan: String = "",
    val type: String = "MoMo", // MoMo, Visa/Mastercard, ZaloPay, Tiền mặt (COD)
    val cardNumberMasked: String = "",
    val holderName: String = "",
    val isDefault: Boolean = false
)
