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
                        val status = doc.getString("trang_thai_don_hang") ?: ""
                        if (status.contains("hủy", true) || status.contains("Đã hủy", true)) {
                            mapOf(
                                "id" to (doc.getString("ma_don_hang") ?: doc.id),
                                "date" to (doc.getString("thoi_gian") ?: doc.getString("ngay_dat_hang") ?: doc.getString("ngay_dat") ?: "Hôm nay"),
                                "thoi_gian" to (doc.getString("thoi_gian") ?: doc.getString("ngay_dat_hang") ?: ""),
                                "status" to "Đã hủy",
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Header
        ShopeeOrderHeader(onBack = onBack)

        // Horizontal Shopee Category Tabs
        OrderCategoryTabs(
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
                        painter = painterResource(id = R.drawable.ic_trash),
                        contentDescription = null,
                        tint = MutedText,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "Chưa có đơn hàng nào đã hủy",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                    Text(
                        text = "Các đơn hàng bạn hủy sẽ được lưu giữ tại đây.",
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
                    cartViewModel = cartViewModel,
                    onViewDetail = {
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
                    }
                )
            }
        }
    }

    // Detail Modal Dialog
    if (selectedOrderIdForDetail != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { selectedOrderIdForDetail = null },
            title = {
                Text(text = "Chi tiết đơn hàng đã hủy", fontWeight = FontWeight.Bold, fontSize = 16.sp)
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
                        Text(text = "Trạng thái: Đã hủy ❌", fontSize = 12.sp, color = DangerText, fontWeight = FontWeight.Bold)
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
}

@Composable
fun ShopeeOrderCard(
    order: Map<String, Any>,
    cartViewModel: CartViewModel,
    onViewDetail: () -> Unit,
    onCancelOrder: (() -> Unit)? = null,
    onBuyAgain: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val orderId = order["id"]?.toString() ?: ""
    val date = order["date"]?.toString() ?: ""
    val status = order["status"]?.toString() ?: "Chờ duyệt"
    val total = order["total"]?.toString() ?: "0đ"
    val items = (order["items"] as? List<Map<String, Any>>) ?: emptyList()

    var isExpanded by remember { mutableStateOf(false) }

    val statusColor = when {
        status.contains("hủy", true) -> DangerText
        status.contains("duyệt", true) || status.contains("xác nhận", true) -> AdminMaroon
        status.contains("giao", true) || status.contains("chuẩn bị", true) -> Color(0xFFD97706)
        else -> SuccessText
    }

    val statusBadgeText = when {
        status.contains("hủy", true) -> "Đã hủy"
        status.contains("duyệt", true) || status.contains("xác nhận", true) -> "Chờ xác nhận"
        status.contains("chuẩn bị", true) -> "Chờ lấy hàng"
        status.contains("giao", true) -> "Chờ giao hàng"
        status.contains("hoàn thành", true) || status.contains("đã giao", true) -> "Hoàn thành"
        else -> status
    }

    val displayedItems = if (isExpanded) items else items.take(1)
    val totalQuantity = items.sumOf { (it["so_luong_don_hang"]?.toString()?.toIntOrNull()) ?: 1 }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .shadow(2.dp, RoundedCornerShape(16.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurface)
            .border(1.dp, BorderDivider, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // 1. Mall Tag & Shop Name & Status Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(DangerText)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Mall",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "AVOCADO OFFICIAL STORE",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = statusBadgeText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(BorderDivider.copy(alpha = 0.5f)))

            // 2. Product Items List
            if (displayedItems.isEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SecondarySurface),
                        contentAlignment = Alignment.Center
                    ) { Text(text = "🐾", fontSize = 28.sp) }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Mã đơn hàng: #$orderId", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Text(text = "Ngày đặt: $date", fontSize = 11.sp, color = MutedText)
                    }
                }
            } else {
                displayedItems.forEach { item ->
                    val itemName = item["ten_san_pham"]?.toString() ?: item["ma_bien_the_san_pham"]?.toString() ?: "Sản phẩm thú cưng"
                    val itemImage = item["hinh_anh"]?.toString() ?: item["imageUrl"]?.toString() ?: ""
                    val itemVariant = item["selectedVariant"]?.toString() ?: "Tiêu chuẩn"
                    val itemQty = item["so_luong_don_hang"]?.toString() ?: "1"
                    val itemPrice = item["gia_don_hang"]?.toString() ?: "0đ"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFFF7F2))
                                .border(1.dp, BorderDivider, RoundedCornerShape(10.dp)),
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
                                Text(text = "🐶", fontSize = 32.sp)
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = itemName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "x$itemQty",
                                    fontSize = 12.sp,
                                    color = MutedText
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = itemVariant,
                                fontSize = 11.sp,
                                color = SecondarySoftText
                            )

                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = itemPrice,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )
                            }
                        }
                    }
                }
            }

            // Expand/Collapse toggle for multi-item orders
            if (items.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExpanded = !isExpanded }
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isExpanded) "Thu gọn ∧" else "Xem thêm (${items.size - 1} sản phẩm) ∨",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SecondarySoftText
                    )
                }
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(BorderDivider.copy(alpha = 0.5f)))

            // 3. Total Amount Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tổng số tiền (${if (totalQuantity > 0) totalQuantity else 1} sản phẩm): ",
                    fontSize = 12.sp,
                    color = PrimaryText
                )
                Text(
                    text = total,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminMaroon
                )
            }

            // 4. Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (status.contains("hủy", true)) {
                    Button(
                        onClick = onViewDetail,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CardSurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDivider),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = "Xem Chi tiết đơn hủy",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryText
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (onBuyAgain != null) {
                                onBuyAgain()
                            } else {
                                items.forEach { item ->
                                    val pid = item["ma_bien_the_san_pham"]?.toString() ?: ""
                                    val pTitle = item["ten_san_pham"]?.toString() ?: "Sản phẩm"
                                    val pBrand = item["thuong_hieu"]?.toString() ?: "PetShop"
                                    val pImg = item["hinh_anh"]?.toString() ?: ""
                                    val pPrice = item["gia_don_hang"]?.toString() ?: "0đ"
                                    val qty = item["so_luong_don_hang"]?.toString()?.toIntOrNull() ?: 1
                                    val variant = item["selectedVariant"]?.toString() ?: "Tiêu chuẩn"

                                    val prod = Product(
                                        id = pid,
                                        brand = pBrand,
                                        title = pTitle,
                                        currentPrice = pPrice,
                                        imageUrl = pImg
                                    )
                                    cartViewModel.addToCart(prod, qty, variant)
                                }
                                Toast.makeText(context, "Đã thêm sản phẩm vào giỏ hàng để mua lại! 🛒", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = "Mua lại",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                } else if (status.contains("duyệt", true) || status.contains("xác nhận", true)) {
                    Button(
                        onClick = onViewDetail,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CardSurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDivider),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = "Xem chi tiết",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryText
                        )
                    }

                    if (onCancelOrder != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onCancelOrder,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, DangerText.copy(alpha = 0.5f)),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = "Hủy đơn",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DangerText
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = onViewDetail,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CardSurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDivider),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = "Xem chi tiết",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryText
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            items.forEach { item ->
                                val pid = item["ma_bien_the_san_pham"]?.toString() ?: ""
                                val pTitle = item["ten_san_pham"]?.toString() ?: "Sản phẩm"
                                val pBrand = item["thuong_hieu"]?.toString() ?: "PetShop"
                                val pImg = item["hinh_anh"]?.toString() ?: ""
                                val pPrice = item["gia_don_hang"]?.toString() ?: "0đ"
                                val qty = item["so_luong_don_hang"]?.toString()?.toIntOrNull() ?: 1
                                val variant = item["selectedVariant"]?.toString() ?: "Tiêu chuẩn"

                                val prod = Product(
                                    id = pid,
                                    brand = pBrand,
                                    title = pTitle,
                                    currentPrice = pPrice,
                                    imageUrl = pImg
                                )
                                cartViewModel.addToCart(prod, qty, variant)
                            }
                            Toast.makeText(context, "Đã thêm sản phẩm vào giỏ hàng để mua lại! 🛒", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = "Mua lại",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OrderCategoryTabs(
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
    onBack: () -> Unit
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
                text = "Đơn đã mua",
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
            Box {
                Icon(
                    painter = painterResource(id = R.drawable.ic_headset),
                    contentDescription = "Hỗ trợ",
                    tint = PrimaryCTA,
                    modifier = Modifier.size(20.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(DangerText),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "1", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
