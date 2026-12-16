package com.example.petshop.feature.order

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.petshop.R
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

    var selectedOrderIdForDetail by remember { mutableStateOf<String?>(null) }
    var orderDetailMap by remember { mutableStateOf<Map<String, Any>>(emptyMap()) }
    var orderItemList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }

    LaunchedEffect(Unit) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val userId = currentUser?.uid ?: "guest_user"
        FirebaseFirestore.getInstance().collection("đơn đặt hàng")
            .whereEqualTo("ma_tai_khoan", userId)
            .addSnapshotListener { snapshot, error ->
                isLoading = false
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        val status = doc.getString("trang_thai_don_hang") ?: ""
                        if (status.contains("hủy", true)) {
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
                                "docDbId" to doc.id
                            )
                        } else null
                    }
                    orderList = list
                }
            }
    }

    if (selectedOrderIdForDetail != null) {
        // Order Detail view
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(GlobalBackground)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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
                        .clickable { selectedOrderIdForDetail = null },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "‹", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = "Chi tiết đơn hàng", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
            }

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
                    Text(text = "Mã đơn: $selectedOrderIdForDetail", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                    Text(text = "Trạng thái: ${orderDetailMap["status"] ?: "Đã hủy"}", fontSize = 13.sp, color = SecondaryText)
                    Text(text = "Ngày đặt: ${orderDetailMap["date"] ?: ""}", fontSize = 13.sp, color = SecondaryText)
                    Text(text = "Tổng thanh toán: ${orderDetailMap["total"] ?: ""}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DangerText)

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Sản phẩm trong đơn:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)

                    orderItemList.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = item["name"].toString(), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                                Text(text = "Phân loại: ${item["variant"]} x${item["qty"]}", fontSize = 11.sp, color = MutedText)
                            }
                            Text(text = item["price"].toString(), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DangerText)
                        }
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Header
            ShopeeOrderHeader(onBack = onBack, onNavigateToChat = onNavigateToChat)

            // Horizontal Shopee Category Tabs
            CancelledOrderCategoryTabs(
                selectedTab = "Đã hủy",
                onNavigateToTab = onNavigateToTab
            )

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
                    placeholder = "Tìm đơn hàng theo mã đơn...",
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
                        Text(text = "Không có đơn hàng nào", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Text(text = "Các đơn hàng đã hủy hoặc đã hoàn tất sẽ hiển thị tại đây.", fontSize = 12.sp, color = MutedText, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            } else {
                val filtered = if (searchQuery.isBlank()) orderList else orderList.filter { (it["id"] as String).contains(searchQuery, true) }
                filtered.forEach { order ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .shadow(4.dp, RoundedCornerShape(20.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                            .clip(RoundedCornerShape(20.dp))
                            .background(CardSurface)
                            .border(1.dp, BorderDivider, RoundedCornerShape(20.dp))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "${order["id"]} • ${order["date"]}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SecondarySoft)
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Text(text = order["status"].toString(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SecondarySoftText)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Tổng thanh toán: ${order["total"]}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            val docDbId = order["docDbId"]?.toString() ?: ""
                                            if (docDbId.isNotBlank()) {
                                                FirebaseFirestore.getInstance().collection("đơn đặt hàng").document(docDbId).delete()
                                                    .addOnSuccessListener {
                                                        Toast.makeText(context, "Đã xóa đơn hàng", Toast.LENGTH_SHORT).show()
                                                    }
                                            }
                                        },
                                        modifier = Modifier.height(36.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDivider),
                                        contentPadding = PaddingValues(horizontal = 10.dp)
                                    ) {
                                        Text(text = "Xóa đơn", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DangerText)
                                    }

                                    Button(
                                        onClick = {
                                            selectedOrderIdForDetail = order["id"]?.toString()
                                            orderDetailMap = order
                                            val docDbId = order["docDbId"]?.toString() ?: ""
                                            if (docDbId.isNotBlank()) {
                                                FirebaseFirestore.getInstance().collection("order_items")
                                                    .whereEqualTo("ma_don_hang", order["id"])
                                                    .get()
                                                    .addOnSuccessListener { itemSnap ->
                                                        orderItemList = itemSnap.documents.map { d ->
                                                            mapOf(
                                                                "name" to (d.getString("ten_san_pham") ?: "Sản phẩm"),
                                                                "variant" to (d.getString("selectedVariant") ?: "Tiêu chuẩn"),
                                                                "qty" to (d.getLong("so_luong_don_hang") ?: 1),
                                                                "price" to (d.getString("gia_don_hang") ?: "0đ")
                                                            )
                                                        }
                                                    }
                                            }
                                        },
                                        modifier = Modifier.height(36.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                                        contentPadding = PaddingValues(horizontal = 12.dp)
                                    ) {
                                        Text(text = "Xem chi tiết ›", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OnPrimaryText)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CancelledOrderCategoryTabs(
    selectedTab: String,
    onNavigateToTab: (String) -> Unit
) {
    val tabs = listOf("Tất cả", "Chờ xác nhận", "Chờ lấy hàng", "Chờ giao hàng", "Đã giao", "Trả hàng", "Đã hủy")
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSurface)
            .border(1.dp, BorderDivider.copy(alpha = 0.5f)),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(tabs) { tab ->
            val isSelected = tab == selectedTab ||
                    (tab == "Chờ xác nhận" && selectedTab == "Chờ duyệt") ||
                    (tab == "Chờ giao hàng" && selectedTab == "Đang giao") ||
                    (tab == "Chờ lấy hàng" && selectedTab == "Đang chuẩn bị")

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onNavigateToTab(tab) }
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    text = tab,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) PrimaryCTA else SecondaryText
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .height(3.dp)
                        .width(if (isSelected) 28.dp else 0.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (isSelected) PrimaryCTA else Color.Transparent)
                )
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
