package com.example.petshop.feature.order

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.petshop.R
import com.example.petshop.data.model.Product
import com.example.petshop.feature.cart.CartViewModel
import com.example.petshop.ui.components.PetShopTextField
import com.example.petshop.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun CancelledOrdersScreen(
    onBack: () -> Unit,
    onNavigateToTab: (String) -> Unit,
    onNavigateToChat: () -> Unit = {},
    modifier: Modifier = Modifier,
    cartViewModel: CartViewModel = viewModel()
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var orderList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    var selectedOrderForDetail by remember { mutableStateOf<Map<String, Any>?>(null) }

    LaunchedEffect(Unit) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val userId = currentUser?.uid ?: "guest_user"
        val db = FirebaseFirestore.getInstance()

        db.collection("orders")
            .whereEqualTo("ma_tai_khoan", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    isLoading = false
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val rawCancelledOrders = snapshot.documents.mapNotNull { doc ->
                        val status = doc.getString("trang_thai_don_hang") ?: ""
                        if (status.contains("hủy", ignoreCase = true)) {
                            val orderDate = doc.getString("thoi_gian")
                                ?: doc.getString("ngay_dat_hang")
                                ?: doc.getString("ngay_dat")
                                ?: "Hôm nay"
                            mapOf(
                                "id" to (doc.getString("ma_don_hang") ?: doc.id),
                                "date" to orderDate,
                                "thoi_gian" to (doc.getString("thoi_gian") ?: doc.getString("ngay_dat_hang") ?: ""),
                                "status" to "Đã hủy",
                                "payment" to (doc.getString("phuong_thuc_thanh_toan") ?: "COD"),
                                "total" to (doc.get("tong_tien_don_hang")?.toString() ?: "0đ"),
                                "recipient" to (doc.getString("ten_nguoi_nhan") ?: ""),
                                "phone" to (doc.getString("SDT_nguoi_nhan") ?: ""),
                                "address" to (doc.getString("dia_chi_giao_hang") ?: ""),
                                "shipper_note" to (doc.getString("shipper_note") ?: ""),
                                "docDbId" to doc.id
                            )
                        } else null
                    }

                    if (rawCancelledOrders.isEmpty()) {
                        orderList = emptyList()
                        isLoading = false
                    } else {
                        db.collection("order_items")
                            .get()
                            .addOnSuccessListener { itemsSnapshot ->
                                val allItems = itemsSnapshot.documents.map { it.data ?: emptyMap() }
                                val fullOrders = rawCancelledOrders.map { orderMap ->
                                    val orderId = orderMap["id"]?.toString() ?: ""
                                    val itemsForOrder = allItems.filter { it["ma_don_hang"] == orderId }
                                    orderMap + ("items" to itemsForOrder)
                                }
                                orderList = fullOrders
                                isLoading = false
                            }
                            .addOnFailureListener {
                                orderList = rawCancelledOrders
                                isLoading = false
                            }
                    }
                } else {
                    isLoading = false
                }
            }
    }

    val handleReorder: (Map<String, Any>) -> Unit = { orderMap ->
        val items = (orderMap["items"] as? List<*>) ?: emptyList<Any>()
        if (items.isNotEmpty()) {
            var addedCount = 0
            items.forEach { rawItem ->
                val item = rawItem as? Map<*, *> ?: return@forEach
                val title = item["ten_san_pham"]?.toString() ?: "Sản phẩm"
                val price = item["gia_don_hang"]?.toString() ?: "0đ"
                val imageUrl = item["hinh_anh"]?.toString() ?: item["imageUrl"]?.toString() ?: ""
                val brand = item["thuong_hieu"]?.toString() ?: "Avocado"
                val variant = item["selectedVariant"]?.toString() ?: "Tiêu chuẩn"
                val qty = (item["so_luong_don_hang"] as? Number)?.toInt() ?: 1
                val productId = item["ma_bien_the_san_pham"]?.toString() ?: "p_${title.hashCode()}"

                val product = Product(
                    id = productId,
                    title = title,
                    brand = brand,
                    imageUrl = imageUrl,
                    currentPrice = price,
                    oldPrice = price
                )
                cartViewModel.addToCart(product, qty, variant)
                addedCount++
            }
            Toast.makeText(context, "Đã thêm $addedCount sản phẩm vào giỏ hàng!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Không có sản phẩm để mua lại", Toast.LENGTH_SHORT).show()
        }
    }

    if (selectedOrderForDetail != null) {
        val detailOrder = selectedOrderForDetail!!
        val orderId = detailOrder["id"]?.toString() ?: ""
        val items = (detailOrder["items"] as? List<*>) ?: emptyList<Any>()

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(GlobalBackground)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSurface)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SecondarySurface)
                        .clickable { selectedOrderForDetail = null },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "‹", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = "Chi tiết đơn hàng đã hủy", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
            }

            // Status Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .shadow(3.dp, RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardSurface)
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Mã đơn: $orderId", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SecondarySoft)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = "❌ Đã hủy", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DangerText)
                        }
                    }

                    Text(text = "Thời gian đặt: ${detailOrder["date"]}", fontSize = 13.sp, color = SecondaryText)
                    Text(text = "Phương thức thanh toán: ${detailOrder["payment"]}", fontSize = 13.sp, color = SecondaryText)

                    val recipient = detailOrder["recipient"]?.toString() ?: ""
                    val phone = detailOrder["phone"]?.toString() ?: ""
                    val address = detailOrder["address"]?.toString() ?: ""
                    if (recipient.isNotBlank() || address.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Địa chỉ nhận hàng:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Text(text = "$recipient ($phone)", fontSize = 12.sp, color = SecondaryText)
                        Text(text = address, fontSize = 12.sp, color = SecondaryText)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Sản phẩm đã chọn mua:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)

                    items.forEach { rawItem ->
                        val item = rawItem as? Map<*, *> ?: return@forEach
                        val itemName = item["ten_san_pham"]?.toString() ?: "Sản phẩm"
                        val variant = item["selectedVariant"]?.toString() ?: "Tiêu chuẩn"
                        val qty = item["so_luong_don_hang"]?.toString() ?: "1"
                        val price = item["gia_don_hang"]?.toString() ?: "0đ"
                        val imageUrl = item["hinh_anh"]?.toString() ?: item["imageUrl"]?.toString() ?: ""

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SecondarySurface)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CardSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                if (imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = imageUrl,
                                        contentDescription = itemName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(text = "🐾", fontSize = 20.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = itemName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                                Text(text = "Phân loại: $variant • SL: x$qty", fontSize = 11.sp, color = SecondaryText)
                            }
                            Text(text = price, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AdminMaroon)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Tổng cộng:", fontSize = 14.sp, color = SecondaryText)
                        Text(text = detailOrder["total"]?.toString() ?: "0đ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AdminMaroon)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Mua lại button in order detail
                    Button(
                        onClick = { handleReorder(detailOrder) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AdminMaroon)
                    ) {
                        Text(
                            text = "🛒 Mua lại đơn hàng này",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = androidx.compose.ui.graphics.Color.White
                        )
                    }
                }
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(GlobalBackground)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Header
            ShopeeOrderHeader(onBack = onBack, onNavigateToChat = onNavigateToChat)

            // Category Navigation Tabs
            OrderCategoryTabs(
                selectedTab = "Đã hủy",
                onNavigateToTab = onNavigateToTab,
                modifier = Modifier.offset(y = 4.dp)
            )

            Column(
                modifier = Modifier.offset(y = (-12).dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Search Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    PetShopTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = "",
                        placeholder = "Tìm đơn hàng theo mã...",
                        leadingIconRes = R.drawable.ic_filter
                    )
                }

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryCTA)
                    }
                } else if (orderList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .shadow(4.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(CardSurface)
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(painter = painterResource(id = R.drawable.ic_shopping_bag), contentDescription = null, tint = MutedText, modifier = Modifier.size(36.dp))
                            Text(text = "Chưa có đơn hàng nào bị hủy", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                            Text(text = "Các đơn hàng bạn đã hủy sẽ xuất hiện tại đây.", fontSize = 12.sp, color = MutedText, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                } else {
                    val filtered = if (searchQuery.isBlank()) orderList else orderList.filter { (it["id"] as String).contains(searchQuery, true) }
                    filtered.forEach { order ->
                        ShopeeOrderCard(
                            order = order,
                            onReorder = { handleReorder(order) },
                            onDetail = { selectedOrderForDetail = order }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ShopeeOrderHeader(
    onBack: () -> Unit,
    onNavigateToChat: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSurface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_back),
                contentDescription = "Quay lại",
                tint = PrimaryText,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBack() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Đơn hàng của tôi",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryText
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = R.drawable.ic_filter),
                contentDescription = "Tìm kiếm",
                tint = SecondaryText,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable { onNavigateToChat() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_headset),
                    contentDescription = "Hỗ trợ",
                    tint = PrimaryCTA,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

