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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.petshop.R
import com.example.petshop.ui.components.PetShopTextField
import com.example.petshop.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ReturnsScreen(
    onBack: () -> Unit,
    onNavigateToTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var returnTab by remember { mutableStateOf("Tạo yêu cầu") }
    var orderList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var returnReason by remember { mutableStateOf("Sản phẩm bị móp méo / rách bao bì") }
    var returnDescription by remember { mutableStateOf("") }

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
                        val status = doc.getString("trang_thai_don_hang") ?: ""
                        if (status.contains("giao", true) || status.contains("Hoàn tất", true) || status.contains("Đã nhận", true)) {
                            mapOf(
                                "id" to (doc.getString("ma_don_hang") ?: doc.id),
                                "date" to (doc.getString("ngay_dat") ?: "Gần đây"),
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
            .padding(bottom = 48.dp),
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
                    text = "Hỗ trợ đổi trả trong 7 ngày",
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
                    text = "${orderList.size} yêu cầu",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondarySoftText
                )
            }
        }

        OrderCategoryTabs(
            selectedTab = "Trả hàng",
            onNavigateToTab = onNavigateToTab
        )

        // Sub-tabs: Tạo yêu cầu / Đang xử lý
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("Tạo yêu cầu", "Đang xử lý").forEach { subTab ->
                val isSel = returnTab == subTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSel) PrimaryCTA else SecondarySurface)
                        .border(1.dp, if (isSel) PrimaryCTA else BorderDivider, RoundedCornerShape(16.dp))
                        .clickable { returnTab = subTab },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = subTab,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSel) OnPrimaryText else SecondaryText
                    )
                }
            }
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
        } else if (returnTab == "Tạo yêu cầu") {
            if (orderList.isEmpty()) {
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
                            painter = painterResource(id = R.drawable.ic_cart_add),
                            contentDescription = null,
                            tint = MutedText,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "Không có đơn hàng đủ điều kiện đổi trả",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                        Text(
                            text = "Chỉ các đơn hàng đã giao thành công trong vòng 7 ngày mới có thể tạo yêu cầu trả hàng.",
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
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Đơn ${order["id"]}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SuccessBg)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(text = "Đủ điều kiện đổi trả", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SuccessText)
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(text = "Lý do trả hàng *", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SecondaryText)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(SecondarySurface)
                                        .border(1.dp, BorderDivider, RoundedCornerShape(16.dp))
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = returnReason, fontSize = 14.sp, color = PrimaryText, fontWeight = FontWeight.Medium)
                                        Text(text = "▼", fontSize = 12.sp, color = MutedText)
                                    }
                                }
                            }

                            PetShopTextField(
                                value = returnDescription,
                                onValueChange = { returnDescription = it },
                                label = "Mô tả chi tiết tình trạng",
                                placeholder = "Mô tả vấn đề bạn gặp phải để Avocado Pet hỗ trợ nhanh nhất..."
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SecondarySurface)
                                    .clickable { Toast.makeText(context, "Chọn ảnh minh chứng lỗi", Toast.LENGTH_SHORT).show() }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_camera),
                                        contentDescription = null,
                                        tint = PrimaryCTA,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(text = "Ảnh minh chứng sản phẩm", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryCTA)
                                }
                            }

                            Button(
                                onClick = {
                                    Toast.makeText(context, "Gửi yêu cầu trả hàng thành công! Đang chờ duyệt hoàn tiền.", Toast.LENGTH_LONG).show()
                                    returnTab = "Đang xử lý"
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                            ) {
                                Text(
                                    text = "Gửi yêu cầu trả hàng",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnPrimaryText
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Chưa có yêu cầu đổi trả nào đang xử lý", fontSize = 13.sp, color = MutedText)
            }
        }
    }
}
