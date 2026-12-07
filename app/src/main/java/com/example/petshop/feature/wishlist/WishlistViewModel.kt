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

    /**
     * Tải danh sách tất cả sản phẩm thật từ Firestore collection "products"
     */
    fun taiDanhSachSanPham() {
        viewModelScope.launch {
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("products").get().addOnSuccessListener { snapshot ->
                    if (snapshot != null && !snapshot.isEmpty) {
                        val list = snapshot.documents.mapNotNull { doc ->
                            try {
                                doc.toObject(Product::class.java)?.copy(id = doc.id)
                            } catch (e: Exception) {
                                null
                            }
                        }
                        if (list.isNotEmpty()) {
                            _tatCaSanPham.value = list
                            capNhatDanhSachSanPhamYeuThich(_danhSachMaYeuThich.value, list)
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
     * Lắng nghe biến động danh sách mã yêu thích từ Firestore (favorites/uid)
     */
    private fun langNgheDanhSachYeuThich() {
        val user = FirebaseAuth.getInstance().currentUser
        val documentPath = if (user != null && user.uid.isNotBlank()) {
            "favorites/${user.uid}"
        } else {
            "favorites/guest_user"
        }

        val db = FirebaseFirestore.getInstance()
        val docRef = db.document(documentPath)

        listenerRegistration?.remove()
        listenerRegistration = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(LOG_TAG, "Lỗi lắng nghe Firestore favorites: ${error.localizedMessage}")
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                val idsList = snapshot.get("productIds") as? List<*>
                val setIds = idsList?.mapNotNull { it?.toString() }?.toSet() ?: emptySet()
                _danhSachMaYeuThich.value = setIds
                capNhatDanhSachSanPhamYeuThich(setIds, _tatCaSanPham.value)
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
        val matched = currentProds.filter { ids.contains(it.id) }
        _danhSachSanPhamYeuThich.value = matched
    }

    /**
     * Bật/tắt yêu thích cho một sản phẩm theo maSanPham
     */
    fun batTatYeuThich(maSanPham: String) {
        if (maSanPham.isBlank()) return

        val currentSet = _danhSachMaYeuThich.value.toMutableSet()
        if (currentSet.contains(maSanPham)) {
            currentSet.remove(maSanPham)
        } else {
            currentSet.add(maSanPham)
        }

        _danhSachMaYeuThich.value = currentSet
        capNhatDanhSachSanPhamYeuThich(currentSet, _tatCaSanPham.value)

        dongBoLenFirestore(currentSet)
    }

    /**
     * Xóa toàn bộ sản phẩm khỏi danh sách yêu thích
     */
    fun xoaHetYeuThich() {
        _danhSachMaYeuThich.value = emptySet()
        _danhSachSanPhamYeuThich.value = emptyList()

        dongBoLenFirestore(emptySet())
    }

    private fun dongBoLenFirestore(setIds: Set<String>) {
        val user = FirebaseAuth.getInstance().currentUser
        val documentPath = if (user != null && user.uid.isNotBlank()) {
            "favorites/${user.uid}"
        } else {
            "favorites/guest_user"
        }

        val db = FirebaseFirestore.getInstance()
        val docRef = db.document(documentPath)

        val mapData = hashMapOf(
            "productIds" to setIds.toList(),
            "updatedAt" to System.currentTimeMillis()
        )

        docRef.set(mapData)
            .addOnSuccessListener {
                Log.i(LOG_TAG, "Đã đồng bộ thành công danh sách yêu thích lên Firestore ($documentPath)")
            }
            .addOnFailureListener { e ->
                Log.e(LOG_TAG, "Lỗi đồng bộ danh sách yêu thích lên Firestore: ${e.localizedMessage}")
            }
    }

    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
    }
}
