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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.petshop.R
import com.example.petshop.ui.components.PetShopTextField
import com.example.petshop.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun PendingOrdersScreen(
    onBack: () -> Unit,
    onNavigateToTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var orderList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    var selectedOrderIdForDetail by remember { mutableStateOf<String?>(null) }
    var orderDetailMap by remember { mutableStateOf<Map<String, Any>>(emptyMap()) }
    var orderItemsList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoadingDetail by remember { mutableStateOf(false) }
    var orderIdToCancel by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val userId = currentUser?.uid ?: "guest_user"
        FirebaseFirestore.getInstance().collection("orders")
            .whereEqualTo("ma_tai_khoan", userId)
            .addSnapshotListener { snapshot, error ->
                isLoading = false
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        val status = doc.getString("trang_thai_don_hang") ?: "Chờ duyệt"
                        if (status.contains("Chờ", true) || status.contains("duyệt", true)) {
                            mapOf(
                                "id" to (doc.getString("ma_don_hang") ?: doc.id),
                                "date" to (doc.getString("ngay_dat") ?: "Hôm nay"),
                                "status" to status,
                                "payment" to (doc.getString("phuong_thuc_thanh_toan") ?: "COD"),
                                "total" to (doc.get("tong_tien_don_hang")?.toString() ?: "0đ")
                            )
                        } else null
                    }
                    orderList = list
                }
            }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GlobalBackground)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(CardSurface)
                    .border(1.dp, BorderDivider, CircleShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "‹",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Đơn hàng của tôi",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
                Text(
                    text = "Đơn hàng đang chờ cửa hàng xác nhận",
                    fontSize = 11.sp,
                    color = MutedText
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(SecondarySoft)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${orderList.size} đơn",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondarySoftText
                )
            }
        }

        // Horizontal Category Tabs (LazyRow to prevent spacing issues)
        OrderCategoryTabs(
            selectedTab = "Chờ duyệt",
            onNavigateToTab = onNavigateToTab
        )

        // Search Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            PetShopTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = "",
                placeholder = "Tìm theo mã đơn hoặc tên sản phẩm...",
                leadingIconRes = R.drawable.ic_filter
            )
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryCTA)
            }
        } else if (orderList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderDivider, RoundedCornerShape(24.dp))
                    .padding(36.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_shopping_bag),
                        contentDescription = null,
                        tint = MutedText,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "Chưa có đơn hàng chờ duyệt nào",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                    Text(
                        text = "Các đơn hàng bạn đặt sẽ xuất hiện tại đây khi chờ cửa hàng xác nhận.",
                        fontSize = 12.sp,
                        color = MutedText,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            orderList.forEach { order ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                        .clip(RoundedCornerShape(24.dp))
                        .background(CardSurface)
                        .border(1.dp, BorderDivider, RoundedCornerShape(24.dp))
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${order["id"]} • ${order["date"]}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SecondarySoft)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "🕒 ${order["status"]}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SecondarySoftText
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SecondarySurface)
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = order["payment"].toString(),
                                    fontSize = 12.sp,
                                    color = SecondaryText
                                )
                                Text(
                                    text = "Tổng thanh toán: ${order["total"]}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val orderId = order["id"]?.toString() ?: ""
                                    val status = order["status"]?.toString() ?: ""
                                    if (status.contains("Chờ", true) || status.contains("duyệt", true)) {
                                        orderIdToCancel = orderId
                                    } else {
                                        Toast.makeText(context, "Chỉ được hủy đơn khi đang ở trạng thái Chờ duyệt!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderDivider)
                            ) {
                                Text(
                                    text = "Hủy đơn",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SecondaryText
                                )
                            }

                            Button(
                                onClick = {
                                    val orderId = order["id"]?.toString() ?: ""
                                    selectedOrderIdForDetail = orderId
                                    isLoadingDetail = true
                                    val db = FirebaseFirestore.getInstance()
                                    db.collection("orders").document(orderId).get().addOnSuccessListener { doc ->
                                        orderDetailMap = doc.data ?: emptyMap()
                                    }
                                    db.collection("order_items").whereEqualTo("ma_don_hang", orderId).get().addOnSuccessListener { snapshot ->
                                        orderItemsList = snapshot.documents.map { it.data ?: emptyMap() }
                                        isLoadingDetail = false
                                    }.addOnFailureListener {
                                        isLoadingDetail = false
                                    }
                                },
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                            ) {
                                Text(
                                    text = "Xem chi tiết ›",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnPrimaryText
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedOrderIdForDetail != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { selectedOrderIdForDetail = null },
            title = {
                Text(text = "Chi tiết đơn hàng", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isLoadingDetail) {
                        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = PrimaryCTA)
                        }
                    } else {
                        Text(text = "Mã đơn: ${orderDetailMap["ma_don_hang"] ?: selectedOrderIdForDetail}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Trạng thái: ${orderDetailMap["trang_thai_don_hang"] ?: "Chờ duyệt"}", fontSize = 12.sp, color = AdminMaroon, fontWeight = FontWeight.Bold)
                        Text(text = "Ngày đặt: ${orderDetailMap["ngay_dat_hang"] ?: "Hôm nay"}", fontSize = 12.sp, color = SecondaryText)
                        Text(text = "Người nhận: ${orderDetailMap["ten_nguoi_nhan"] ?: ""} (${orderDetailMap["SDT_nguoi_nhan"] ?: ""})", fontSize = 12.sp)
                        Text(text = "Địa chỉ: ${orderDetailMap["dia_chi_giao_hang"] ?: ""}", fontSize = 12.sp)
                        Text(text = "Thanh toán: ${orderDetailMap["phuong_thuc_thanh_toan"] ?: "COD"}", fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Danh sách sản phẩm trong đơn:", fontSize = 13.sp, fontWeight = FontWeight.Bold)

                        if (orderItemsList.isEmpty()) {
                            Text(text = "Không có thông tin sản phẩm chi tiết", fontSize = 12.sp, color = MutedText)
                        } else {
                            orderItemsList.forEach { item ->
                                val itemName = item["ten_san_pham"]?.toString() ?: item["ma_bien_the_san_pham"]?.toString() ?: "Sản phẩm"
                                val itemBrand = item["thuong_hieu"]?.toString() ?: ""
                                val itemImage = item["hinh_anh"]?.toString() ?: item["imageUrl"]?.toString() ?: ""
                                val itemVariant = item["selectedVariant"]?.toString() ?: "Tiêu chuẩn"
                                val itemQty = item["so_luong_don_hang"]?.toString() ?: "1"
                                val itemPrice = item["gia_don_hang"]?.toString() ?: "0đ"

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SecondarySurface)
                                        .padding(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(CardSurface)
                                                .border(1.dp, BorderDivider, RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (itemImage.isNotEmpty()) {
                                                AsyncImage(
                                                    model = itemImage,
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                Text(text = "🐾", fontSize = 22.sp)
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            if (itemBrand.isNotEmpty()) {
                                                Text(text = itemBrand.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MutedText)
                                            }
                                            Text(
                                                text = itemName,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PrimaryText,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Phân loại: $itemVariant",
                                                fontSize = 11.sp,
                                                color = SecondarySoftText,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(text = "SL: x$itemQty", fontSize = 11.sp, color = SecondaryText)
                                                Text(text = itemPrice, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryCTA)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Tổng thanh toán: ${orderDetailMap["tong_tien_don_hang"] ?: "0đ"}", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = AdminMaroon)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedOrderIdForDetail = null },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(text = "Đóng", color = Color.White)
                }
            }
        )
    }

    if (orderIdToCancel != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { orderIdToCancel = null },
            title = {
                Text(text = "Xác nhận hủy đơn", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Text(text = "Bạn có chắc chắn muốn xác nhận hủy đơn hàng ${orderIdToCancel} không?", fontSize = 14.sp)
            },
            confirmButton = {
                Button(
                    onClick = {
                        val targetOrderId = orderIdToCancel!!
                        orderIdToCancel = null
                        val db = FirebaseFirestore.getInstance()

                        // Delete from orders collection
                        db.collection("orders")
                            .whereEqualTo("ma_don_hang", targetOrderId)
                            .get()
                            .addOnSuccessListener { snapshot ->
                                for (doc in snapshot.documents) {
                                    doc.reference.delete()
                                }
                            }

                        // Delete from order_items collection
                        db.collection("order_items")
                            .whereEqualTo("ma_don_hang", targetOrderId)
                            .get()
                            .addOnSuccessListener { snapshot ->
                                for (doc in snapshot.documents) {
                                    doc.reference.delete()
                                }
                                Toast.makeText(context, "Đã hủy và xóa hoàn toàn đơn hàng $targetOrderId trên Firebase!", Toast.LENGTH_SHORT).show()
                            }
                            .addOnFailureListener {
                                Toast.makeText(context, "Lỗi khi xóa đơn hàng trên Firebase", Toast.LENGTH_SHORT).show()
                            }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerText),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(text = "Xác nhận hủy", color = Color.White)
                }
            },
            dismissButton = {
                Button(
                    onClick = { orderIdToCancel = null },
                    colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(text = "Không", color = PrimaryText)
                }
            }
        )
    }
}

@Composable
fun OrderCategoryTabs(
    selectedTab: String,
    onNavigateToTab: (String) -> Unit
) {
    val tabs = listOf("Chờ duyệt", "Đang chuẩn bị", "Đang giao", "Đánh giá", "Trả hàng")
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(tabs) { tab ->
            val isSelected = tab == selectedTab
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isSelected) AdminMaroon else SecondarySurface)
                    .border(
                        1.dp,
                        if (isSelected) AdminMaroon else BorderDivider,
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { onNavigateToTab(tab) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tab,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) OnPrimaryText else SecondaryText
                )
            }
        }
    }
}
