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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.petshop.R
import com.example.petshop.feature.cart.CartViewModel
import com.example.petshop.ui.components.PetShopTextField
import com.example.petshop.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun PendingOrdersScreen(
    onBack: () -> Unit,
    onNavigateToTab: (String) -> Unit,
    modifier: Modifier = Modifier,
    cartViewModel: CartViewModel = viewModel()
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
        val db = FirebaseFirestore.getInstance()

        db.collection("orders")
            .whereEqualTo("ma_tai_khoan", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    isLoading = false
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val rawOrders = snapshot.documents.mapNotNull { doc ->
                        val status = doc.getString("trang_thai_don_hang") ?: "Chờ xác nhận"
                        if (status.contains("Chờ", true) || status.contains("duyệt", true) || status.contains("xác nhận", true)) {
                            mapOf(
                                "id" to (doc.getString("ma_don_hang") ?: doc.id),
                                "date" to (doc.getString("thoi_gian") ?: doc.getString("ngay_dat_hang") ?: doc.getString("ngay_dat") ?: "Hôm nay"),
                                "thoi_gian" to (doc.getString("thoi_gian") ?: doc.getString("ngay_dat_hang") ?: ""),
                                "status" to "Chờ xác nhận",
                                "payment" to (doc.getString("phuong_thuc_thanh_toan") ?: "COD"),
                                "total" to (doc.get("tong_tien_don_hang")?.toString() ?: "0đ")
                            )
                        } else null
                    }

                    if (rawOrders.isEmpty()) {
                        orderList = emptyList()
                        isLoading = false
                    } else {
                        db.collection("order_items")
                            .get()
                            .addOnSuccessListener { itemsSnapshot ->
                                val allItems = itemsSnapshot.documents.map { it.data ?: emptyMap() }
                                val fullOrders = rawOrders.map { orderMap ->
                                    val orderId = orderMap["id"]?.toString() ?: ""
                                    val itemsForOrder = allItems.filter { it["ma_don_hang"] == orderId }
                                    orderMap + ("items" to itemsForOrder)
                                }
                                orderList = fullOrders
                                isLoading = false
                            }
                            .addOnFailureListener {
                                orderList = rawOrders
                                isLoading = false
                            }
                    }
                } else {
                    isLoading = false
                }
            }
    }

    val filteredList = orderList.filter {
        searchQuery.isBlank() ||
                (it["id"]?.toString()?.contains(searchQuery, ignoreCase = true) == true)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GlobalBackground)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ShopeeOrderHeader(onBack = onBack)

        OrderCategoryTabs(
            selectedTab = "Chờ xác nhận",
            onNavigateToTab = onNavigateToTab,
            modifier = Modifier.offset(y = 4.dp)
        )

        Column(
            modifier = Modifier.offset(y = (-12).dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryCTA)
            }
        } else if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .shadow(2.dp, RoundedCornerShape(20.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderDivider, RoundedCornerShape(20.dp))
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
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "Chưa có đơn hàng chờ xác nhận nào",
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
            filteredList.forEach { order ->
                ShopeeOrderCard(
                    order = order,
                    onDetail = {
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
                    onCancel = {
                        val orderId = order["id"]?.toString() ?: ""
                        orderIdToCancel = orderId
                    }
                )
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
                        Text(text = "Trạng thái: Chờ xác nhận 🕒", fontSize = 12.sp, color = AdminMaroon, fontWeight = FontWeight.Bold)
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

                        db.collection("orders")
                            .whereEqualTo("ma_don_hang", targetOrderId)
                            .get()
                            .addOnSuccessListener { snapshot ->
                                for (doc in snapshot.documents) {
                                    doc.reference.update("trang_thai_don_hang", "Đã hủy")
                                }
                                Toast.makeText(context, "Đã hủy đơn hàng $targetOrderId thành công!", Toast.LENGTH_SHORT).show()
                            }
                            .addOnFailureListener {
                                Toast.makeText(context, "Lỗi khi cập nhật trạng thái đơn hàng trên Firebase", Toast.LENGTH_SHORT).show()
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
