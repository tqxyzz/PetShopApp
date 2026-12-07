package com.example.petshop.utils

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import org.json.JSONArray

fun importProductsFromAssets(context: Context, onComplete: (Boolean, String) -> Unit = { _, _ -> }) {
    val db = FirebaseFirestore.getInstance()
    val collections = listOf(
        Triple("categories.json", "categories", "id"),
        Triple("brands.json", "brands", "ma_thuong_hieu"),
        Triple("products.json", "products", "id"),
        Triple("roles.json", "roles", "ma_vai_tro"),
        Triple("accounts.json", "accounts", "ma_tai_khoan"),
        Triple("variants.json", "product_variants", "ma_bien_the_san_pham"),
        Triple("images.json", "product_images", "ma_anh_san_pham"),
        Triple("addresses.json", "addresses", "ma_dia_chi"),
        Triple("favorites.json", "favorites", "ma_yeu_thich"),
        Triple("cart_items.json", "cart_items", "ma_chi_tiet_gio_hang"),
        Triple("orders.json", "orders", "ma_don_hang"),
        Triple("order_items.json", "order_items", "ma_chi_tiet_don_hang"),
        Triple("promotions.json", "promotions", "ma_khuyen_mai"),
        Triple("order_promotions.json", "order_promotions", "ma"),
        Triple("reviews.json", "reviews", "ma_danh_gia"),
        Triple("chats.json", "chats", "ma_phien_tro_chuyen")
    )

    var completedCount = 0
    var hasError = false

    for ((fileName, collectionName, idKey) in collections) {
        try {
            val jsonString = context.assets.open(fileName)
                .bufferedReader()
                .use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            val batch = db.batch()

            for (i in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(i)
                val id = item.getString(idKey)
                val map = hashMapOf<String, Any>()

                val keys = item.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    if (!item.isNull(key)) {
                        map[key] = item.get(key)
                    }
                }

                val docRef = db.collection(collectionName).document(id)
                batch.set(docRef, map)
            }

            batch.commit()
                .addOnSuccessListener {
                    completedCount++
                    if (completedCount == collections.size && !hasError) {
                        onComplete(true, "Đã import thành công toàn bộ 16 bảng ERD lên Firestore!")
                    }
                }
                .addOnFailureListener { e ->
                    if (!hasError) {
                        hasError = true
                        val err = "Lỗi bảng '$collectionName': ${e.localizedMessage}"
                        Log.e("FirestoreImporter", err, e)
                        onComplete(false, err)
                    }
                }
        } catch (e: Exception) {
            if (!hasError) {
                hasError = true
                val err = "Lỗi file $fileName: ${e.localizedMessage}"
                Log.e("FirestoreImporter", err, e)
                onComplete(false, err)
            }
        }
    }
}
