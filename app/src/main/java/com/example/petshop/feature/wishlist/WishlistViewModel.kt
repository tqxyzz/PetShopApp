package com.example.petshop.feature.wishlist

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.petshop.data.model.Product
import com.example.petshop.data.model.sampleProducts
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WishlistViewModel : ViewModel() {

    private val LOG_TAG = "WishlistViewModel"

    private val _danhSachMaYeuThich = MutableStateFlow<Set<String>>(emptySet())
    val danhSachMaYeuThich: StateFlow<Set<String>> = _danhSachMaYeuThich.asStateFlow()

    private val _danhSachSanPhamYeuThich = MutableStateFlow<List<Product>>(emptyList())
    val danhSachSanPhamYeuThich: StateFlow<List<Product>> = _danhSachSanPhamYeuThich.asStateFlow()

    private val _tatCaSanPham = MutableStateFlow<List<Product>>(emptyList())

    private var listenerRegistration: ListenerRegistration? = null

    init {
        taiDanhSachSanPham()
        langNgheDanhSachYeuThich()
    }

    private fun layMaTaiKhoanHienTai(): String {
        val user = FirebaseAuth.getInstance().currentUser
        return if (user != null && user.uid.isNotBlank()) {
            user.uid
        } else {
            "guest_user"
        }
    }

    /**
     * Tải danh sách tất cả sản phẩm thật từ Firestore collection "products"
     */
    fun taiDanhSachSanPham() {
        viewModelScope.launch {
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("products").get().addOnSuccessListener { snapshot ->
                    if (snapshot != null && !snapshot.isEmpty) {
                        val list = mutableListOf<Product>()
                        for (doc in snapshot.documents) {
                            try {
                                val item = doc.toObject(Product::class.java)?.copy(id = doc.id)
                                if (item != null) {
                                    list.add(item)
                                }
                            } catch (e: Exception) {
                                Log.w(LOG_TAG, "Bỏ qua doc lỗi: ${e.localizedMessage}")
                            }
                        }
                        if (list.isNotEmpty()) {
                            _tatCaSanPham.value = list
                            capNhatDanhSachSanPhamYeuThich(_danhSachMaYeuThich.value, list)
                        } else {
                            _tatCaSanPham.value = sampleProducts
                            capNhatDanhSachSanPhamYeuThich(_danhSachMaYeuThich.value, sampleProducts)
                        }
                    } else {
                        _tatCaSanPham.value = sampleProducts
                        capNhatDanhSachSanPhamYeuThich(_danhSachMaYeuThich.value, sampleProducts)
                    }
                }.addOnFailureListener {
                    _tatCaSanPham.value = sampleProducts
                    capNhatDanhSachSanPhamYeuThich(_danhSachMaYeuThich.value, sampleProducts)
                }
            } catch (e: Exception) {
                _tatCaSanPham.value = sampleProducts
                capNhatDanhSachSanPhamYeuThich(_danhSachMaYeuThich.value, sampleProducts)
            }
        }
    }

    /**
     * Lắng nghe biến động danh sách yêu thích từ Firestore collection "favorites" theo "ma_tai_khoan"
     */
    fun langNgheDanhSachYeuThich() {
        val maTaiKhoan = layMaTaiKhoanHienTai()
        val db = FirebaseFirestore.getInstance()

        listenerRegistration?.remove()
        listenerRegistration = db.collection("favorites")
            .whereEqualTo("ma_tai_khoan", maTaiKhoan)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(LOG_TAG, "Lỗi lắng nghe Firestore favorites: ${error.localizedMessage}")
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.isEmpty) {
                    val tapMaSp = mutableSetOf<String>()
                    for (doc in snapshot.documents) {
                        val maSp = doc.getString("ma_san_pham") ?: ""
                        if (maSp.isNotBlank()) {
                            tapMaSp.add(maSp)
                        }
                    }
                    _danhSachMaYeuThich.value = tapMaSp
                    capNhatDanhSachSanPhamYeuThich(tapMaSp, _tatCaSanPham.value)
                } else {
                    _danhSachMaYeuThich.value = emptySet()
                    _danhSachSanPhamYeuThich.value = emptyList()
                }
            }
    }

    private fun capNhatDanhSachSanPhamYeuThich(ids: Set<String>, products: List<Product>) {
        if (ids.isEmpty()) {
            _danhSachSanPhamYeuThich.value = emptyList()
            return
        }
        val currentProds = if (products.isNotEmpty()) products else sampleProducts
        val matched = mutableListOf<Product>()
        for (p in currentProds) {
            if (ids.contains(p.id)) {
                matched.add(p)
            }
        }
        _danhSachSanPhamYeuThich.value = matched
    }

    /**
     * Bật/tắt yêu thích cho một sản phẩm theo maSanPham
     */
    fun batTatYeuThich(maSanPham: String) {
        if (maSanPham.isBlank()) return

        val maTaiKhoan = layMaTaiKhoanHienTai()
        val maYeuThich = "fav_${maTaiKhoan}_${maSanPham}"
        val currentSet = _danhSachMaYeuThich.value.toMutableSet()
        val db = FirebaseFirestore.getInstance()

        if (currentSet.contains(maSanPham)) {
            // Hủy tim: Xóa hẳn document đó khỏi Firestore
            currentSet.remove(maSanPham)
            _danhSachMaYeuThich.value = currentSet
            capNhatDanhSachSanPhamYeuThich(currentSet, _tatCaSanPham.value)

            db.collection("favorites").document(maYeuThich).delete()
                .addOnSuccessListener {
                    Log.i(LOG_TAG, "Đã xóa thành công fav document: $maYeuThich")
                }
                .addOnFailureListener { e ->
                    Log.e(LOG_TAG, "Lỗi xóa fav document: ${e.localizedMessage}")
                }
        } else {
            // Thả tim: Ghi mới document riêng biệt với đủ 4 trường
            currentSet.add(maSanPham)
            _danhSachMaYeuThich.value = currentSet
            capNhatDanhSachSanPhamYeuThich(currentSet, _tatCaSanPham.value)

            val docData = hashMapOf(
                "ma_san_pham" to maSanPham,
                "ma_tai_khoan" to maTaiKhoan,
                "ma_yeu_thich" to maYeuThich,
                "ngay_yeu_thich" to System.currentTimeMillis()
            )

            db.collection("favorites").document(maYeuThich).set(docData)
                .addOnSuccessListener {
                    Log.i(LOG_TAG, "Đã thêm thành công fav document: $maYeuThich")
                }
                .addOnFailureListener { e ->
                    Log.e(LOG_TAG, "Lỗi thêm fav document: ${e.localizedMessage}")
                }
        }
    }

    /**
     * Xóa toàn bộ sản phẩm khỏi danh sách yêu thích
     */
    fun xoaHetYeuThich() {
        val maTaiKhoan = layMaTaiKhoanHienTai()
        _danhSachMaYeuThich.value = emptySet()
        _danhSachSanPhamYeuThich.value = emptyList()

        val db = FirebaseFirestore.getInstance()
        db.collection("favorites")
            .whereEqualTo("ma_tai_khoan", maTaiKhoan)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot != null && !snapshot.isEmpty) {
                    val batch = db.batch()
                    for (doc in snapshot.documents) {
                        batch.delete(doc.reference)
                    }
                    batch.commit().addOnSuccessListener {
                        Log.i(LOG_TAG, "Đã xóa toàn bộ favorites của $maTaiKhoan")
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e(LOG_TAG, "Lỗi xóa toàn bộ favorites: ${e.localizedMessage}")
            }
    }

    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
    }
}
