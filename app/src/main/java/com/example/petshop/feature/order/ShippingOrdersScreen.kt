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
fun ShippingOrdersScreen(
    onBack: () -> Unit,
    onNavigateToTab: (String) -> Unit,
    modifier: Modifier = Modifier,
    cartViewModel: CartViewModel = viewModel()
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var orderList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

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
                        if (status.contains("giao", true) || status.contains("vận chuyển", true)) {
                            mapOf(
                                "id" to (doc.getString("ma_don_hang") ?: doc.id),
                                "date" to (doc.getString("thoi_gian") ?: doc.getString("ngay_dat_hang") ?: doc.getString("ngay_dat") ?: "Hôm nay"),
                                "thoi_gian" to (doc.getString("thoi_gian") ?: doc.getString("ngay_dat_hang") ?: ""),
                                "status" to "Chờ giao hàng",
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
            selectedTab = "Chờ giao hàng",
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
                        painter = painterResource(id = R.drawable.ic_truck),
                        contentDescription = null,
                        tint = MutedText,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "Chưa có đơn hàng đang giao",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                    Text(
                        text = "Các đơn hàng đang được vận chuyển sẽ hiển thị tại đây.",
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
                        Toast.makeText(context, "Chi tiết đơn hàng #${order["id"]}", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
        }
    }
}
