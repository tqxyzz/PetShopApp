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
fun ReviewsScreen(
    onBack: () -> Unit,
    onNavigateToTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var reviewTab by remember { mutableStateOf("Chờ đánh giá") }
    var orderList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var rating by remember { mutableStateOf(5) }
    var comment by remember { mutableStateOf("") }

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
                                "status" to status,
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
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(CardSurface)
                    .border(1.dp, BorderDivider, CircleShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "‹",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Đơn hàng của tôi",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
                Text(
                    text = "Chia sẻ trải nghiệm cùng cộng đồng",
                    fontSize = 10.sp,
                    color = MutedText
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(SecondarySoft)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${orderList.size} chờ đánh giá",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondarySoftText
                )
            }
        }

        OrderCategoryTabs(
            selectedTab = "Đánh giá",
            onNavigateToTab = onNavigateToTab
        )

        // Sub-tabs: Chờ đánh giá / Đã đánh giá (Standardized height 40.dp, rounded 12.dp, spacing 8.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Chờ đánh giá", "Đã đánh giá").forEach { subTab ->
                val isSel = reviewTab == subTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSel) PrimaryCTA else SecondarySurface)
                        .border(1.dp, if (isSel) PrimaryCTA else BorderDivider, RoundedCornerShape(12.dp))
                        .clickable { reviewTab = subTab },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = subTab,
                        fontSize = 12.sp,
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
                    .padding(30.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryCTA)
            }
        } else if (reviewTab == "Chờ đánh giá") {
            if (orderList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .shadow(3.dp, RoundedCornerShape(18.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                        .clip(RoundedCornerShape(18.dp))
                        .background(CardSurface)
                        .border(1.dp, BorderDivider, RoundedCornerShape(18.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_star),
                            contentDescription = null,
                            tint = MutedText,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "Chưa có đơn hàng nào cần đánh giá",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                        Text(
                            text = "Các đơn hàng đã giao thành công sẽ hiển thị ở đây để bạn đánh giá nhận xu Pet Points.",
                            fontSize = 11.sp,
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
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .shadow(3.dp, RoundedCornerShape(18.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                            .clip(RoundedCornerShape(18.dp))
                            .background(CardSurface)
                            .border(1.dp, BorderDivider, RoundedCornerShape(18.dp))
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Đơn ${order["id"]}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                                Text(text = order["date"].toString(), fontSize = 11.sp, color = MutedText)
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(text = "Chất lượng sản phẩm", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SecondaryText)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    repeat(5) { starIndex ->
                                        Text(
                                            text = "★",
                                            fontSize = 18.sp,
                                            color = if (starIndex < rating) Color(0xFFFFB800) else MutedText,
                                            modifier = Modifier.clickable { rating = starIndex + 1 }
                                        )
                                    }
                                }
                            }

                            PetShopTextField(
                                value = comment,
                                onValueChange = { comment = it },
                                label = "",
                                placeholder = "Boss nhà bạn có thích sản phẩm này không? Hãy chia sẻ nhận xét..."
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SecondarySurface)
                                        .clickable { Toast.makeText(context, "Chọn ảnh minh chứng", Toast.LENGTH_SHORT).show() }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_camera),
                                            contentDescription = null,
                                            tint = PrimaryCTA,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(text = "Thêm ảnh", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryCTA)
                                    }
                                }

                                Button(
                                    onClick = { Toast.makeText(context, "Đã gửi đánh giá thành công! +50 Pet Points", Toast.LENGTH_SHORT).show() },
                                    modifier = Modifier.height(40.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                                ) {
                                    Text(text = "Gửi đánh giá", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OnPrimaryText)
                                }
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
                Text(text = "Bạn chưa có đánh giá nào đã gửi", fontSize = 13.sp, color = MutedText)
            }
        }
    }
}
