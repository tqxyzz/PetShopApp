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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.petshop.data.model.PaymentMethodModel
import com.example.petshop.ui.components.PetShopTextField
import com.example.petshop.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun PhuongThucThanhToanScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var methods by remember { mutableStateOf<List<PaymentMethodModel>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showAddDialog by remember { mutableStateOf(false) }

    // New method form state
    var selectedType by remember { mutableStateOf("MoMo") }
    var cardMask by remember { mutableStateOf("0987 *** 888") }
    var holder by remember { mutableStateOf("NGUYEN THUY LINH") }

    val currentUser = FirebaseAuth.getInstance().currentUser
    val userId = currentUser?.uid ?: "guest_user"

    LaunchedEffect(userId) {
        FirebaseFirestore.getInstance().collection("payment_methods")
            .whereEqualTo("ma_tai_khoan", userId)
            .addSnapshotListener { snapshot, error ->
                isLoading = false
                if (error != null) {
                    Toast.makeText(context, "Lỗi tải phương thức thanh toán: ${error.localizedMessage}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(PaymentMethodModel::class.java)
                    }
                    if (list.isEmpty()) {
                        val sampleMethods = listOf(
                            PaymentMethodModel(id = "pm1", ma_tai_khoan = userId, type = "MoMo", cardNumberMasked = "0987 *** 321", holderName = "Nguyễn Thùy Linh", isDefault = true),
                            PaymentMethodModel(id = "pm2", ma_tai_khoan = userId, type = "Visa/Mastercard", cardNumberMasked = "**** **** **** 4829", holderName = "NGUYEN THUY LINH", isDefault = false),
                            PaymentMethodModel(id = "pm3", ma_tai_khoan = userId, type = "Tiền mặt (COD)", cardNumberMasked = "Thanh toán khi nhận hạt & pate", holderName = "Thanh toán tiêu chuẩn", isDefault = false)
                        )
                        sampleMethods.forEach { pm ->
                            FirebaseFirestore.getInstance().collection("payment_methods").document(pm.id).set(pm)
                        }
                    } else {
                        methods = list
                    }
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

            Text(
                text = "Phương Thức Thanh Toán",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryText
            )

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PrimaryCTA.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_wallet),
                    contentDescription = "Wallet",
                    tint = PrimaryCTA,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Add New Payment Method Button Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(54.dp)
                .shadow(2.dp, RoundedCornerShape(20.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                .clip(RoundedCornerShape(20.dp))
                .background(SecondarySurface)
                .border(1.dp, PrimaryCTA.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                .clickable { showAddDialog = !showAddDialog },
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(PrimaryCTA),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = OnPrimaryText)
                }
                Text(
                    text = if (showAddDialog) "Đóng form liên kết" else "Liên kết phương thức thanh toán mới",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryCTA
                )
            }
        }

        // Form Dialog/Card when adding
        if (showAddDialog) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardSurface)
                    .border(1.dp, AdminMaroon, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Thêm liên kết thanh toán mới",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )

                    // Type selection
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("MoMo", "Visa/Mastercard", "COD").forEach { type ->
                            val isSelected = selectedType == type
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) AdminMaroon else SecondarySurface)
                                    .clickable { selectedType = type },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = type,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) OnPrimaryText else SecondaryText
                                )
                            }
                        }
                    }

                    PetShopTextField(
                        value = cardMask,
                        onValueChange = { cardMask = it },
                        label = "Số điện thoại / Số thẻ liên kết",
                        placeholder = "VD: 0987 *** 888"
                    )

                    PetShopTextField(
                        value = holder,
                        onValueChange = { holder = it },
                        label = "Chủ tài khoản",
                        placeholder = "VD: NGUYEN THUY LINH"
                    )

                    Button(
                        onClick = {
                            if (cardMask.isBlank() || holder.isBlank()) {
                                Toast.makeText(context, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val docRef = FirebaseFirestore.getInstance().collection("payment_methods").document()
                            val newMethod = PaymentMethodModel(
                                id = docRef.id,
                                ma_tai_khoan = userId,
                                type = selectedType,
                                cardNumberMasked = cardMask.trim(),
                                holderName = holder.trim(),
                                isDefault = methods.isEmpty()
                            )
                            docRef.set(newMethod)
                                .addOnSuccessListener {
                                    Toast.makeText(context, "Liên kết thành công!", Toast.LENGTH_SHORT).show()
                                    showAddDialog = false
                                }
                                .addOnFailureListener { e ->
                                    Toast.makeText(context, "Lỗi: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AdminMaroon)
                    ) {
                        Text(text = "Xác nhận liên kết an toàn", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OnPrimaryText)
                    }
                }
            }
        }

        // Section Title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Phương thức đã liên kết",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryText
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(SecondarySoft)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${methods.size} phương thức",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondarySoftText
                )
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Đang tải phương thức thanh toán...", color = MutedText, fontSize = 13.sp)
            }
        } else if (methods.isEmpty()) {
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
                        painter = painterResource(id = R.drawable.ic_wallet),
                        contentDescription = null,
                        tint = MutedText,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = "Chưa có phương thức thanh toán nào",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                    Text(
                        text = "Liên kết ví điện tử hoặc thẻ để thanh toán đơn hàng siêu tốc.",
                        fontSize = 12.sp,
                        color = MutedText,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            methods.forEach { pm ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                        .clip(RoundedCornerShape(24.dp))
                        .background(CardSurface)
                        .border(
                            if (pm.isDefault) 2.dp else 1.dp,
                            if (pm.isDefault) PrimaryCTA.copy(alpha = 0.6f) else BorderDivider,
                            RoundedCornerShape(24.dp)
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(SecondarySurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_wallet),
                                        contentDescription = null,
                                        tint = PrimaryCTA,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = pm.type,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryText
                                    )
                                    Text(
                                        text = pm.holderName,
                                        fontSize = 11.sp,
                                        color = MutedText
                                    )
                                }
                            }

                            if (pm.isDefault) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SuccessBg)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "✓ Mặc định",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessText
                                    )
                                }
                            }
                        }

                        Text(
                            text = pm.cardNumberMasked,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = SecondaryText
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!pm.isDefault) {
                                Text(
                                    text = "Đặt làm mặc định",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryCTA,
                                    modifier = Modifier.clickable {
                                        // Reset all to false, set this to true
                                        val batch = FirebaseFirestore.getInstance().batch()
                                        methods.forEach { m ->
                                            val ref = FirebaseFirestore.getInstance().collection("payment_methods").document(m.id)
                                            batch.update(ref, "default", m.id == pm.id)
                                        }
                                        batch.commit()
                                            .addOnSuccessListener {
                                                Toast.makeText(context, "Đã đặt làm phương thức mặc định", Toast.LENGTH_SHORT).show()
                                            }
                                    }
                                )
                            } else {
                                Spacer(modifier = Modifier.width(1.dp))
                            }

                            Text(
                                text = "Xóa liên kết",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DangerText,
                                modifier = Modifier.clickable {
                                    FirebaseFirestore.getInstance().collection("payment_methods")
                                        .document(pm.id)
                                        .delete()
                                        .addOnSuccessListener {
                                            Toast.makeText(context, "Đã xóa phương thức thanh toán", Toast.LENGTH_SHORT).show()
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
