package com.example.petshop.feature.order

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.AsyncImage
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.petshop.ui.theme.*

@Composable
fun OrderCategoryTabs(
    selectedTab: String,
    onNavigateToTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("Tất cả", "Chờ duyệt", "Đang chuẩn bị", "Đang giao", "Đánh giá", "Trả hàng", "Đã hủy")
    val activeTab = when (selectedTab) {
        "Chờ xác nhận" -> "Chờ duyệt"
        "Chờ lấy hàng" -> "Đang chuẩn bị"
        "Chờ giao hàng" -> "Đang giao"
        else -> selectedTab
    }
    val listState = rememberLazyListState()

    LaunchedEffect(activeTab) {
        val index = tabs.indexOf(activeTab)
        if (index >= 0) {
            try {
                listState.animateScrollToItem(index)
            } catch (_: Exception) {}
        }
    }

    LazyRow(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        items(tabs) { tab ->
            val isSelected = tab == activeTab
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clickable { onNavigateToTab(tab) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tab,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) AdminMaroon else SecondaryText
                )
            }
        }
    }
}

@Composable
fun ShopeeOrderCard(
    order: Map<String, Any>,
    onCancel: (() -> Unit)? = null,
    onReorder: (() -> Unit)? = null,
    onDetail: () -> Unit = {}
) {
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
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${order["id"]} • ${order["date"]}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(SecondarySoft)
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "📋 ${order["status"]}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondarySoftText
                    )
                }
            }

            val orderItems = order["items"] as? List<*>
            orderItems.orEmpty().take(2).forEach { rawItem ->
                val item = rawItem as? Map<*, *> ?: return@forEach
                val imageUrl = item["hinh_anh"]?.toString()
                    ?: item["imageUrl"]?.toString()
                    ?: ""
                val itemName = item["ten_san_pham"]?.toString()
                    ?: item["ma_bien_the_san_pham"]?.toString()
                    ?: "Sản phẩm"
                val quantity = item["so_luong_don_hang"]?.toString() ?: "1"

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SecondarySurface)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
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
                            Text(text = "🐾", fontSize = 22.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = itemName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(text = "Số lượng: x$quantity", fontSize = 11.sp, color = SecondaryText)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SecondarySurface)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = order["payment"]?.toString() ?: "COD",
                        fontSize = 11.sp,
                        color = SecondaryText
                    )
                    Text(
                        text = "Tổng thanh toán: ${order["total"]}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                onCancel?.let { cancelAction ->
                    Button(
                        onClick = cancelAction,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDivider)
                    ) {
                        Text(
                            text = "Hủy đơn",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DangerText
                        )
                    }
                }

                onReorder?.let { reorderAction ->
                    Button(
                        onClick = reorderAction,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AdminMaroon)
                    ) {
                        Text(
                            text = "🛒 Mua lại",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Button(
                    onClick = onDetail,
                    modifier = if (onCancel == null && onReorder == null) {
                        Modifier.fillMaxWidth().height(40.dp)
                    } else {
                        Modifier.weight(1.2f).height(40.dp)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                ) {
                    Text(
                        text = "Xem chi tiết ›",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnPrimaryText
                    )
                }
            }
        }
    }
}
