package com.example.petshop.feature.cart

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.petshop.data.model.Product
import com.example.petshop.utils.UserAccountUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DecimalFormat

data class CartItem(
    val product: Product,
    var quantity: Int = 1,
    var selectedVariant: String = "Tiêu chuẩn",
    val ma_chi_tiet_gio_hang: String = "",
    val isSelected: Boolean = true
)

class CartViewModel : ViewModel() {
    val cartItems = mutableStateListOf<CartItem>()
    var isUsePoints by mutableStateOf(true)
    var selectedVoucherDiscount by mutableStateOf(0)
    var selectedVoucherMinOrder by mutableStateOf(0)
    var isLoading by mutableStateOf(false)

    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private var cartListener: ListenerRegistration? = null
    private var fallbackCartListener: ListenerRegistration? = null
    private var authStateListener: FirebaseAuth.AuthStateListener? = null

    init {
        authStateListener = FirebaseAuth.AuthStateListener {
            fetchCartFromFirestore()
        }
        auth.addAuthStateListener(authStateListener!!)
    }

    override fun onCleared() {
        super.onCleared()
        authStateListener?.let { auth.removeAuthStateListener(it) }
        cartListener?.remove()
        fallbackCartListener?.remove()
    }

    private fun getAccountId(onResult: (String) -> Unit) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            UserAccountUtils.fetchCurrentAccountId { accId ->
                if (accId.isNotBlank() && accId != "acc_002") {
                    onResult(accId)
                } else {
                    onResult(currentUser.uid)
                }
            }
        } else {
            onResult("user_default")
        }
    }

    fun fetchCartFromFirestore() {
        isLoading = true
        getAccountId { userId ->
            cartListener?.remove()
            fallbackCartListener?.remove()

            cartListener = db.collection("Chi_Tiet_Gio_Hang")
                .whereEqualTo("ma_tai_khoan", userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null || snapshot.isEmpty) {
                        fetchCartFromCollection("cart_items", userId)
                        return@addSnapshotListener
                    }
                    processCartSnapshot(snapshot.documents)
                }
        }
    }

    private fun fetchCartFromCollection(collectionName: String, userId: String) {
        fallbackCartListener?.remove()
        fallbackCartListener = db.collection(collectionName)
            .whereEqualTo("ma_tai_khoan", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    isLoading = false
                    return@addSnapshotListener
                }
                processCartSnapshot(snapshot.documents)
            }
    }

    private fun processCartSnapshot(cartDocs: List<com.google.firebase.firestore.DocumentSnapshot>) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (cartDocs.isEmpty()) {
                    withContext(Dispatchers.Main) {
                        cartItems.clear()
                        isLoading = false
                    }
                    return@launch
                }

                db.collection("products")
                    .get()
                    .addOnSuccessListener { prodResult ->
                        val allProducts = prodResult.documents.mapNotNull { d ->
                            d.toObject(Product::class.java)?.copy(id = d.id)
                        }

                        val matchedItems = cartDocs.mapNotNull { doc ->
                            val pid = doc.getString("ma_bien_the_san_pham") ?: doc.getString("productId") ?: doc.getString("id") ?: ""
                            val qty = doc.getLong("so_luong")?.toInt() ?: doc.getLong("quantity")?.toInt() ?: 1
                            val cid = doc.getString("ma_chi_tiet_gio_hang") ?: doc.id
                            val variantStr = doc.getString("selectedVariant") ?: doc.getString("phuong_thuc_phan_loai") ?: "Tiêu chuẩn"
                            val customPrice = doc.getString("customPrice") ?: doc.getString("currentPrice") ?: ""

                            val prod = allProducts.find { it.id == pid || it.title.contains(pid, true) }
                            if (prod != null) {
                                val finalProd = if (customPrice.isNotEmpty()) prod.copy(currentPrice = customPrice) else prod
                                CartItem(
                                    product = finalProd,
                                    quantity = qty,
                                    selectedVariant = variantStr,
                                    ma_chi_tiet_gio_hang = cid
                                )
                            } else null
                        }

                        viewModelScope.launch(Dispatchers.Main) {
                            cartItems.clear()
                            cartItems.addAll(matchedItems)
                            isLoading = false
                        }
                    }
                    .addOnFailureListener {
                        isLoading = false
                    }
            } catch (e: Exception) {
                Log.e("CartViewModel", "Lỗi xử lý giỏ hàng snapshot", e)
                withContext(Dispatchers.Main) {
                    isLoading = false
                }
            }
        }
    }

    fun addToCart(product: Product, quantity: Int = 1, variant: String = "Tiêu chuẩn") {
        getAccountId { userId ->
            val productId = if (product.id.isNotEmpty()) product.id else "p_${product.title.hashCode()}"
            val variantKey = variant.replace("[^a-zA-Z0-9]".toRegex(), "_")
            val cartId = "cart_${userId}_${productId}_$variantKey"

            val existing = cartItems.find { 
                (it.product.id == productId || it.product.id == product.id) && it.selectedVariant == variant 
            }
            val finalQty = if (existing != null) existing.quantity + quantity else quantity

            if (existing != null) {
                existing.quantity = finalQty
            } else {
                cartItems.add(
                    CartItem(
                        product = product,
                        quantity = finalQty,
                        selectedVariant = variant,
                        ma_chi_tiet_gio_hang = cartId
                    )
                )
            }

            val cartData = hashMapOf<String, Any>(
                "ma_chi_tiet_gio_hang" to cartId,
                "ma_tai_khoan" to userId,
                "ma_bien_the_san_pham" to productId,
                "selectedVariant" to variant,
                "customPrice" to product.currentPrice,
                "so_luong" to finalQty,
                "productId" to productId,
                "quantity" to finalQty
            )

            try {
                db.collection("Chi_Tiet_Gio_Hang").document(cartId).set(cartData)
                db.collection("cart_items").document(cartId).set(cartData)
                db.collection("cart").document(cartId).set(cartData)
                    .addOnSuccessListener {
                        Log.d("CartViewModel", "SUCCESS: Đã đẩy sản phẩm '${product.title}' (x$finalQty, $variant) cho ma_tai_khoan='$userId' [cartId=$cartId]")
                    }
                    .addOnFailureListener { e ->
                        Log.e("CartViewModel", "ERROR: Lỗi đẩy giỏ hàng lên Firebase", e)
                    }
            } catch (e: Exception) {
                Log.e("CartViewModel", "Lỗi gọi Firestore set cart", e)
            }
        }
    }

    fun updateQuantity(cartItem: CartItem, newQty: Int) {
        if (newQty <= 0) {
            removeFromCart(cartItem)
        } else {
            cartItem.quantity = newQty
            getAccountId { userId ->
                val productId = cartItem.product.id.ifEmpty { "p_${cartItem.product.title.hashCode()}" }
                val variantKey = cartItem.selectedVariant.replace("[^a-zA-Z0-9]".toRegex(), "_")
                val cartId = cartItem.ma_chi_tiet_gio_hang.ifEmpty { "cart_${userId}_${productId}_$variantKey" }

                val cartData = hashMapOf<String, Any>(
                    "ma_chi_tiet_gio_hang" to cartId,
                    "ma_tai_khoan" to userId,
                    "ma_bien_the_san_pham" to productId,
                    "selectedVariant" to cartItem.selectedVariant,
                    "customPrice" to cartItem.product.currentPrice,
                    "so_luong" to newQty,
                    "productId" to productId,
                    "quantity" to newQty
                )

                db.collection("Chi_Tiet_Gio_Hang").document(cartId).set(cartData)
                db.collection("cart_items").document(cartId).set(cartData)
                db.collection("cart").document(cartId).set(cartData)
            }
        }
    }

    fun removeFromCart(cartItem: CartItem) {
        cartItems.remove(cartItem)
        getAccountId { userId ->
            val productId = cartItem.product.id.ifEmpty { "p_${cartItem.product.title.hashCode()}" }
            val variantKey = cartItem.selectedVariant.replace("[^a-zA-Z0-9]".toRegex(), "_")
            val cartId = cartItem.ma_chi_tiet_gio_hang.ifEmpty { "cart_${userId}_${productId}_$variantKey" }

            db.collection("Chi_Tiet_Gio_Hang").document(cartId).delete()
            db.collection("cart_items").document(cartId).delete()
            db.collection("cart").document(cartId).delete()
                .addOnSuccessListener {
                    Log.d("CartViewModel", "Đã xóa giỏ hàng [cartId=$cartId] của ma_tai_khoan='$userId' khỏi Firebase")
                }
        }
    }

    fun clearCart() {
        val listCopy = cartItems.toList()
        listCopy.forEach { removeFromCart(it) }
        cartItems.clear()
    }

    fun toggleItemSelection(item: CartItem) {
        val index = cartItems.indexOf(item)
        if (index != -1) {
            cartItems[index] = item.copy(isSelected = !item.isSelected)
        }
    }

    fun toggleSelectAll(selectAll: Boolean) {
        for (i in cartItems.indices) {
            cartItems[i] = cartItems[i].copy(isSelected = selectAll)
        }
    }

    fun calculateSubtotal(): Int {
        val selected = cartItems.filter { it.isSelected }
        return selected.sumOf { parsePrice(it.product.currentPrice) * it.quantity }
    }

    fun calculateDiscount(): Int {
        val subtotal = calculateSubtotal()
        val voucherPart = if (subtotal >= selectedVoucherMinOrder) selectedVoucherDiscount else 0
        val pointsPart = if (isUsePoints) 15000 else 0
        val totalDisc = voucherPart + pointsPart
        return if (totalDisc > subtotal) subtotal else totalDisc
    }

    fun calculateShippingFee(): Int {
        return if (calculateSubtotal() > 300000) 0 else 25000
    }

    fun calculateTotalPayment(): Int {
        val total = calculateSubtotal() - calculateDiscount() + calculateShippingFee()
        return if (total < 0) 0 else total
    }

    companion object {
        fun parsePrice(priceStr: String?): Int {
            if (priceStr.isNullOrEmpty()) return 0
            val cleaned = priceStr.replace("[^0-9]".toRegex(), "")
            return cleaned.toIntOrNull() ?: 0
        }

        fun formatPrice(amount: Int): String {
            val formatter = DecimalFormat("#,###đ")
            return formatter.format(amount).replace(",", ".")
        }
    }
}
