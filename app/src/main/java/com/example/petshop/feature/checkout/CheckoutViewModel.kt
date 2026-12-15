package com.example.petshop.feature.checkout

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.petshop.data.model.Product
import com.example.petshop.feature.cart.CartItem
import com.example.petshop.feature.cart.CartViewModel

class CheckoutViewModel : ViewModel() {
    val checkoutItems = mutableStateListOf<CartItem>()

    var recipientName by mutableStateOf("Nguyễn Minh Châu")
    var recipientPhone by mutableStateOf("0908 123 456")
    var addressType by mutableStateOf("Nhà riêng")
    var fullAddress by mutableStateOf("Căn hộ 12.04, Tháp B, Chung cư Masteri Thảo Điền, 159 Xa Lộ Hà Nội, Phường Thảo Điền, Thành phố Thủ Đức, TP. Hồ Chí Minh")
    var shipperNote by mutableStateOf("")

    var selectedShippingOptionIndex by mutableStateOf(0) // 0: Hỏa tốc 2h
    var selectedPaymentMethodIndex by mutableStateOf(1) // 1: MoMo / ZaloPay

    fun setDirectBuyNow(product: Product, quantity: Int = 1, variant: String = "Tiêu chuẩn") {
        checkoutItems.clear()
        checkoutItems.add(CartItem(product = product, quantity = quantity, selectedVariant = variant))
    }

    fun setCartCheckout(items: List<CartItem>) {
        checkoutItems.clear()
        checkoutItems.addAll(items)
    }

    fun updateAddress(name: String, phone: String, address: String, type: String = "Nhà riêng") {
        recipientName = name
        recipientPhone = phone
        fullAddress = address
        addressType = type
    }

    fun calculateSubtotal(): Int {
        return checkoutItems.sumOf { CartViewModel.parsePrice(it.product.currentPrice) * it.quantity }
    }

    fun calculateShippingFee(): Int {
        return when (selectedShippingOptionIndex) {
            0 -> 10000 // Hỏa tốc 2H
            else -> 0
        }
    }

    var selectedVoucherDiscount by mutableStateOf(0)
    var selectedVoucherMinOrder by mutableStateOf(0)
    var isUsePoints by mutableStateOf(true)

    fun calculateDiscount(): Int {
        val subtotal = calculateSubtotal()
        val voucherPart = if (subtotal >= selectedVoucherMinOrder) selectedVoucherDiscount else 0
        val pointsPart = if (isUsePoints) 15000 else 0
        val totalDisc = voucherPart + pointsPart
        return if (totalDisc > subtotal) subtotal else totalDisc
    }

    fun calculateTotalPayment(): Int {
        val total = calculateSubtotal() - calculateDiscount() + calculateShippingFee()
        return if (total < 0) 0 else total
    }

    var createdOrderId by mutableStateOf("#AVO-982415")

    fun placeOrder(
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()

        com.example.petshop.utils.UserAccountUtils.fetchCurrentAccountId { userId ->
            val timestamp = System.currentTimeMillis()
            val orderId = "ord_$timestamp"
            createdOrderId = "#AVO-${timestamp.toString().takeLast(6)}"
            val totalPaymentStr = CartViewModel.formatPrice(calculateTotalPayment())
            val currentDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
            val currentTime = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
            val paymentMethodName = when (selectedPaymentMethodIndex) {
                0 -> "COD"
                1 -> "MoMo / ZaloPay"
                2 -> "Thẻ ATM / VietQR"
                3 -> "Thẻ Quốc Tế"
                else -> "Ví PetPay"
            }

            val orderData = hashMapOf<String, Any>(
                "ma_don_hang" to orderId,
                "ma_tai_khoan" to userId,
                "ten_nguoi_nhan" to recipientName,
                "SDT_nguoi_nhan" to recipientPhone,
                "dia_chi_giao_hang" to fullAddress,
                "tong_tien_don_hang" to totalPaymentStr,
                "trang_thai_don_hang" to "Chờ xác nhận",
                "ngay_dat_hang" to currentDate,
                "thoi_gian" to currentTime,
                "timestamp" to timestamp,
                "phuong_thuc_thanh_toan" to paymentMethodName,
                "shipper_note" to shipperNote
            )

            val batch = db.batch()
            val orderRef = db.collection("orders").document(orderId)
            batch.set(orderRef, orderData)

            checkoutItems.forEachIndexed { index, item ->
                val itemId = "ord_item_${orderId}_${index + 1}"
                val productId = item.product.id.ifEmpty { "p_${item.product.title.hashCode()}" }
                val itemData = hashMapOf<String, Any>(
                    "ma_chi_tiet_don_hang" to itemId,
                    "ma_don_hang" to orderId,
                    "ma_bien_the_san_pham" to productId,
                    "ten_san_pham" to item.product.title,
                    "thuong_hieu" to item.product.brand,
                    "hinh_anh" to item.product.imageUrl,
                    "selectedVariant" to item.selectedVariant,
                    "so_luong_don_hang" to item.quantity,
                    "gia_don_hang" to item.product.currentPrice
                )
                val itemRef = db.collection("order_items").document(itemId)
                batch.set(itemRef, itemData)
            }

            batch.commit()
                .addOnSuccessListener {
                    // Remove purchased items from cart in Firestore
                    checkoutItems.forEach { item ->
                        if (item.ma_chi_tiet_gio_hang.isNotEmpty()) {
                            db.collection("Chi_Tiet_Gio_Hang").document(item.ma_chi_tiet_gio_hang).delete()
                            db.collection("cart_items").document(item.ma_chi_tiet_gio_hang).delete()
                            db.collection("cart").document(item.ma_chi_tiet_gio_hang).delete()
                        } else {
                            val productId = item.product.id.ifEmpty { "p_${item.product.title.hashCode()}" }
                            val variantKey = item.selectedVariant.replace("[^a-zA-Z0-9]".toRegex(), "_")
                            val cartId = "cart_${userId}_${productId}_$variantKey"
                            db.collection("Chi_Tiet_Gio_Hang").document(cartId).delete()
                            db.collection("cart_items").document(cartId).delete()
                            db.collection("cart").document(cartId).delete()
                        }
                    }
                    onSuccess(createdOrderId)
                }
                .addOnFailureListener { e ->
                    onError(e.localizedMessage ?: "Lỗi đặt hàng")
                }
        }
    }
}
