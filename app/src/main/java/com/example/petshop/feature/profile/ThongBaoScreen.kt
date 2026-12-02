package com.example.petshop.feature.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.petshop.data.model.NotificationModel
import com.example.petshop.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ThongBaoScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var notifications by remember { mutableStateOf<List<NotificationModel>>(emptyList()) }
    var selectedCategory by remember { mutableStateOf("Tất cả") }
    var isLoading by remember { mutableStateOf(true) }

    val currentUser = FirebaseAuth.getInstance().currentUser
    val userId = currentUser?.uid ?: "guest_user"

    LaunchedEffect(userId) {
        FirebaseFirestore.getInstance().collection("notifications")
            .whereEqualTo("ma_tai_khoan", userId)
            .addSnapshotListener { snapshot, error ->
                isLoading = false
                if (error != null) {
                    Toast.makeText(context, "Lỗi tải thông báo: ${error.localizedMessage}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(NotificationModel::class.java)
                    }
                    if (list.isEmpty()) {
                        val sampleNotifs = listOf(
                            NotificationModel(id = "n1", ma_tai_khoan = userId, title = "Đơn hàng #AVO-8924 đã giao", message = "Shipper đã giao thành công đơn hàng hạt và pate cho bé Miu. Chúc Boss ngon miệng!", category = "Đơn hàng", timestamp = System.currentTimeMillis() - 3600000, isRead = false),
                            NotificationModel(id = "n2", ma_tai_khoan = userId, title = "Ưu đãi sinh nhật Boss Miu (-30%)", message = "Nhận ngay voucher giảm 30% phụ kiện và đồ chơi mừng sinh nhật tháng của bé Miu.", category = "Khuyến mãi", timestamp = System.currentTimeMillis() - 86400000, isRead = true),
                            NotificationModel(id = "n3", ma_tai_khoan = userId, title = "Bảo mật tài khoản", message = "Tài khoản của bạn đã được liên kết thành công với Google & số điện thoại bảo mật.", category = "Tài khoản", timestamp = System.currentTimeMillis() - 172800000, isRead = true),
                            NotificationModel(id = "n4", ma_tai_khoan = userId, title = "Nhắc nhở tiêm ngừa & dinh dưỡng", message = "Đã đến lịch kiểm tra cân nặng định kỳ hàng tháng cho bé Bơ Poodle.", category = "Thú cưng", timestamp = System.currentTimeMillis() - 259200000, isRead = false)
                        )
                        sampleNotifs.forEach { notif ->
                            FirebaseFirestore.getInstance().collection("notifications").document(notif.id).set(notif)
                        }
                    } else {
                        notifications = list.sortedByDescending { it.timestamp }
                    }
                }
            }
    }

    val filteredList = if (selectedCategory == "Tất cả") {
        notifications
    } else {
        notifications.filter { it.category == selectedCategory }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GlobalBackground)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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

            Text(
                text = "Thông Báo Của Tôi",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryText
            )

            // Mark all as read button
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(SecondarySoft)
                    .clickable {
                        notifications.forEach { notif ->
                            if (!notif.isRead) {
                                FirebaseFirestore.getInstance().collection("notifications")
                                    .document(notif.id)
                                    .update("isRead", true)
                            }
                        }
                        Toast.makeText(context, "Đã đánh dấu tất cả là đã đọc", Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Đọc tất cả",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondarySoftText
                )
            }
        }

        // Category Filter Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val categories = listOf("Tất cả", "Đơn hàng", "Khuyến mãi", "Tài khoản", "Thú cưng")
            categories.forEach { cat ->
                val isSelected = selectedCategory == cat
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) AdminMaroon else SecondarySurface)
                        .border(
                            1.dp,
                            if (isSelected) AdminMaroon else BorderDivider,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cat,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) OnPrimaryText else SecondaryText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Đang tải thông báo...", color = MutedText, fontSize = 13.sp)
            }
        } else if (filteredList.isEmpty()) {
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
                        painter = painterResource(id = R.drawable.ic_bell),
                        contentDescription = null,
                        tint = MutedText,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = "Chưa có thông báo nào",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                    Text(
                        text = "Các thông báo về đơn hàng và ưu đãi cho Boss sẽ xuất hiện tại đây.",
                        fontSize = 12.sp,
                        color = MutedText,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            filteredList.forEach { notif ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .shadow(2.dp, RoundedCornerShape(20.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (notif.isRead) CardSurface else SecondarySurface)
                        .border(
                            1.dp,
                            if (notif.isRead) BorderDivider else PrimaryCTA.copy(alpha = 0.5f),
                            RoundedCornerShape(20.dp)
                        )
                        .clickable {
                            if (!notif.isRead) {
                                FirebaseFirestore.getInstance().collection("notifications")
                                    .document(notif.id)
                                    .update("isRead", true)
                            }
                            Toast.makeText(context, notif.title, Toast.LENGTH_SHORT).show()
                        }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (notif.isRead) SecondarySurface else PrimaryCTA),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_bell),
                                contentDescription = null,
                                tint = if (notif.isRead) PrimaryCTA else OnPrimaryText,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = notif.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )
                                if (!notif.isRead) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(DangerText)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = notif.message,
                                fontSize = 12.sp,
                                color = SecondaryText,
                                lineHeight = 17.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SecondarySoft)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = notif.category,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SecondarySoftText
                                    )
                                }

                                Text(
                                    text = "Xóa",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DangerText,
                                    modifier = Modifier.clickable {
                                        FirebaseFirestore.getInstance().collection("notifications")
                                            .document(notif.id)
                                            .delete()
                                            .addOnSuccessListener {
                                                Toast.makeText(context, "Đã xóa thông báo", Toast.LENGTH_SHORT).show()
                                            }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
