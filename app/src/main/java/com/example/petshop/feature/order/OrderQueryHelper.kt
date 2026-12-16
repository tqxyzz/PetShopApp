package com.example.petshop.feature.order

import android.util.Log
import com.example.petshop.data.model.OrderModel
import com.example.petshop.utils.UserAccountUtils
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

enum class OrderStatusFilter {
    ALL,
    PENDING,
    PREPARING,
    SHIPPING,
    DELIVERED,
    REVIEWS,
    RETURNS,
    CANCELLED
}

object OrderFirestoreHelper {
    const val TAG = "OrderDebug"
    const val ORDERS_COLLECTION = "orders"
    const val ORDER_ITEMS_COLLECTION = "order_items"

    fun maskId(rawId: String?): String {
        if (rawId.isNullOrBlank()) return "none"
        return if (rawId.length <= 6) "${rawId.take(2)}***" else "${rawId.take(3)}***${rawId.takeLast(3)}"
    }

    fun getProjectId(): String {
        return try {
            FirebaseApp.getInstance().options.projectId ?: "unknown"
        } catch (_: Exception) {
            "unknown"
        }
    }

    fun matchesStatus(status: String, filter: OrderStatusFilter): Boolean {
        val s = status.trim()
        return when (filter) {
            OrderStatusFilter.ALL -> true
            OrderStatusFilter.CANCELLED -> s.contains("hủy", ignoreCase = true)
            OrderStatusFilter.RETURNS -> s.contains("Trả", ignoreCase = true) ||
                s.contains("Đổi", ignoreCase = true) ||
                s.contains("Đã giao", ignoreCase = true) ||
                s.contains("Hoàn tất", ignoreCase = true) ||
                s.contains("Hoàn thành", ignoreCase = true) ||
                s.contains("Đã nhận", ignoreCase = true)
            OrderStatusFilter.DELIVERED, OrderStatusFilter.REVIEWS ->
                !s.contains("hủy", ignoreCase = true) && (
                    s.contains("Đã giao", ignoreCase = true) ||
                        s.contains("Hoàn tất", ignoreCase = true) ||
                        s.contains("Hoàn thành", ignoreCase = true) ||
                        s.contains("Đã nhận", ignoreCase = true)
                    )
            OrderStatusFilter.SHIPPING ->
                !s.contains("hủy", ignoreCase = true) &&
                    !s.contains("Đã giao", ignoreCase = true) && (
                    s.contains("Đang giao", ignoreCase = true) ||
                        s.contains("vận chuyển", ignoreCase = true) ||
                        s.contains("Chờ giao", ignoreCase = true)
                    )
            OrderStatusFilter.PREPARING ->
                !s.contains("hủy", ignoreCase = true) && (
                    s.contains("chuẩn bị", ignoreCase = true) ||
                        s.contains("đóng gói", ignoreCase = true) ||
                        s.contains("lấy hàng", ignoreCase = true)
                    )
            OrderStatusFilter.PENDING ->
                !s.contains("hủy", ignoreCase = true) &&
                    !s.contains("chuẩn bị", ignoreCase = true) &&
                    !s.contains("đóng gói", ignoreCase = true) &&
                    !s.contains("lấy hàng", ignoreCase = true) &&
                    !s.contains("giao", ignoreCase = true) &&
                    !s.contains("vận chuyển", ignoreCase = true) && (
                    s.contains("Chờ", ignoreCase = true) ||
                        s.contains("duyệt", ignoreCase = true) ||
                        s.contains("xác nhận", ignoreCase = true)
                    )
        }
    }

    fun matchesSearch(order: OrderModel, query: String): Boolean {
        val q = query.trim()
        if (q.isBlank()) return true
        return order.id.contains(q, ignoreCase = true) ||
            order.status.contains(q, ignoreCase = true) ||
            order.productNames.any { it.contains(q, ignoreCase = true) }
    }

    /**
     * Listen to real-time orders for the currently signed-in user from Firestore collection "orders",
     * attach product names/items from "order_items" for search & detail display, and log every stage.
     */
    fun listenUserOrders(
        screenName: String,
        filter: OrderStatusFilter,
        onOrdersUpdated: (List<OrderModel>) -> Unit,
        onError: (String?) -> Unit = {}
    ): () -> Unit {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val projectId = getProjectId()

        if (currentUser == null) {
            Log.w(TAG, "[$screenName] project=$projectId uid=none -> User not signed in, returning 0 orders")
            onOrdersUpdated(emptyList())
            return {}
        }

        val uid = currentUser.uid
        val emailLower = currentUser.email?.trim()?.lowercase()
        val initialIds = buildList {
            add(uid)
            if (emailLower == "trinhquy@gmail.com") add("acc_002")
            if (emailLower == "admin@petshop.com") add("acc_001")
        }.distinct()

        val db = FirebaseFirestore.getInstance()
        var currentRegistration: ListenerRegistration? = null
        var isDisposed = false
        var activeIds: List<String> = emptyList()

        fun attachListener(targetIds: List<String>) {
            if (isDisposed || targetIds == activeIds) return
            activeIds = targetIds
            currentRegistration?.remove()

            val maskedIds = targetIds.joinToString(",") { maskId(it) }
            Log.d(
                TAG,
                "[$screenName] START query project=$projectId path=$ORDERS_COLLECTION where(ma_tai_khoan in [$maskedIds]) filter=$filter"
            )

            val query = if (targetIds.size == 1) {
                db.collection(ORDERS_COLLECTION).whereEqualTo("ma_tai_khoan", targetIds.first())
            } else {
                db.collection(ORDERS_COLLECTION).whereIn("ma_tai_khoan", targetIds.take(10))
            }

            currentRegistration = query.addSnapshotListener { snapshot, error ->
                if (isDisposed) return@addSnapshotListener
                if (error != null) {
                    Log.e(
                        TAG,
                        "[$screenName] ERROR query project=$projectId path=$ORDERS_COLLECTION: ${error.code} - ${error.message}",
                        error
                    )
                    onError(error.localizedMessage)
                    onOrdersUpdated(emptyList())
                    return@addSnapshotListener
                }

                if (snapshot == null) {
                    Log.w(TAG, "[$screenName] Snapshot is null for path=$ORDERS_COLLECTION")
                    onOrdersUpdated(emptyList())
                    return@addSnapshotListener
                }

                val sourceLabel = if (snapshot.metadata.isFromCache) "CACHE" else "SERVER"
                val rawCount = snapshot.documents.size
                val parsedModels = snapshot.documents.mapNotNull { OrderModel.fromDocument(it) }
                val filteredModels = parsedModels
                    .filter { matchesStatus(it.status, filter) }
                    .sortedByDescending { it.timestamp }

                Log.d(
                    TAG,
                    "[$screenName] RESULT source=$sourceLabel pendingWrites=${snapshot.metadata.hasPendingWrites()} " +
                        "rawDocs=$rawCount parsedModels=${parsedModels.size} afterStatusFilter=${filteredModels.size}"
                )

                if (filteredModels.isEmpty()) {
                    Log.d(TAG, "[$screenName] UI_RECEIVE count=0")
                    onOrdersUpdated(emptyList())
                    return@addSnapshotListener
                }

                // Emit orders immediately so UI is responsive even before order_items finishes
                Log.d(TAG, "[$screenName] UI_RECEIVE count=${filteredModels.size} (before order_items enrichment)")
                onOrdersUpdated(filteredModels)

                // Enrich with order_items for product-name search and item previews
                val orderIds = filteredModels.map { it.id }.distinct()
                val chunks = orderIds.chunked(10)
                val collectedItems = mutableListOf<Map<String, Any>>()
                var completedChunks = 0

                fun finishChunk() {
                    completedChunks++
                    if (completedChunks == chunks.size && !isDisposed) {
                        val enriched = filteredModels.map { order ->
                            val matchingItems = collectedItems.filter { it["ma_don_hang"] == order.id }
                            val names = matchingItems.mapNotNull { item ->
                                item["ten_san_pham"]?.toString()?.takeIf { it.isNotBlank() }
                                    ?: item["ma_bien_the_san_pham"]?.toString()?.takeIf { it.isNotBlank() }
                            }
                            order.copy(productNames = names, items = matchingItems)
                        }
                        Log.d(
                            TAG,
                            "[$screenName] ENRICHED order_items=${collectedItems.size} UI_RECEIVE count=${enriched.size}"
                        )
                        onOrdersUpdated(enriched)
                    }
                }

                chunks.forEach { chunk ->
                    db.collection(ORDER_ITEMS_COLLECTION)
                        .whereIn("ma_don_hang", chunk)
                        .get()
                        .addOnSuccessListener { itemsSnap ->
                            if (isDisposed) return@addOnSuccessListener
                            itemsSnap.documents.forEach { itemDoc ->
                                itemDoc.data?.let { collectedItems.add(it) }
                            }
                            finishChunk()
                        }
                        .addOnFailureListener { itemErr ->
                            Log.w(TAG, "[$screenName] Failed to load order_items chunk: ${itemErr.localizedMessage}")
                            finishChunk()
                        }
                }
            }
        }

        attachListener(initialIds)

        UserAccountUtils.fetchCurrentAccountId { resolvedAccId ->
            if (isDisposed) return@fetchCurrentAccountId
            if (resolvedAccId.isNotBlank() && resolvedAccId != "user_default" && !activeIds.contains(resolvedAccId)) {
                val expanded = (activeIds + resolvedAccId).distinct()
                Log.d(TAG, "[$screenName] Resolved extra accountId=${maskId(resolvedAccId)}, re-attaching listener")
                attachListener(expanded)
            }
        }

        return {
            isDisposed = true
            currentRegistration?.remove()
            currentRegistration = null
        }
    }

    fun deleteOrder(
        screenName: String,
        orderId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val db = FirebaseFirestore.getInstance()
        Log.d(TAG, "[$screenName] DELETE orderId=$orderId from $ORDERS_COLLECTION")
        db.collection(ORDERS_COLLECTION)
            .whereEqualTo("ma_don_hang", orderId)
            .get()
            .addOnSuccessListener { snapshot ->
                val batch = db.batch()
                if (snapshot.isEmpty) {
                    batch.delete(db.collection(ORDERS_COLLECTION).document(orderId))
                } else {
                    for (doc in snapshot.documents) {
                        batch.delete(doc.reference)
                    }
                }
                batch.commit()
                    .addOnSuccessListener {
                        Log.d(TAG, "[$screenName] DELETE success orderId=$orderId")
                        onSuccess()
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "[$screenName] DELETE commit failed orderId=$orderId", e)
                        onError(e.localizedMessage ?: "Lỗi xóa đơn hàng")
                    }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "[$screenName] DELETE query failed orderId=$orderId", e)
                onError(e.localizedMessage ?: "Lỗi xóa đơn hàng")
            }
    }
}
