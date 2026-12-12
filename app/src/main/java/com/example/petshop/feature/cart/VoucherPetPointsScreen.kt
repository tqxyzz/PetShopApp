package com.example.petshop.feature.cart

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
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
import com.example.petshop.data.model.VoucherDetail
import com.example.petshop.data.model.sampleVoucherDetails
import com.example.petshop.feature.checkout.CheckoutViewModel
import com.example.petshop.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore

fun parseMinOrder(voucher: VoucherDetail): Int {
    val cond = (voucher.dieuKienKhuyenMai + " " + voucher.subtitle).lowercase()
    when {
        cond.contains("150") || cond.contains("150.000") -> return 150000
        cond.contains("450") || cond.contains("450.000") -> return 450000
        cond.contains("100") || cond.contains("100.000") -> return 100000
        cond.contains("250") || cond.contains("250.000") -> return 250000
        cond.contains("200") || cond.contains("200.000") -> return 200000
        else -> {
            if (cond.contains("điểm") || cond.contains("point") || cond.contains("không yêu cầu")) return 0
            val cleaned = cond.replace("[^0-9]".toRegex(), "")
            if (cleaned.isEmpty()) return 0
            val valInt = cleaned.toIntOrNull() ?: 0
            return if (valInt in 1..999) valInt * 1000 else valInt
        }
    }
}

fun calculateVoucherDiscount(voucher: VoucherDetail, subtotal: Int): Int {
    val code = voucher.chuongTrinhKhuyenMai.uppercase()
    val id = voucher.id.lowercase()
    val title = voucher.title.lowercase()

    val rawDiscount = when {
        id.contains("vc_1") || code.contains("FREESHIP") -> 30000
        id.contains("vc_2") || code.contains("WELCOME") -> 50000
        id.contains("vc_3") || code.contains("ROYAL") -> {
            val calc = (subtotal * 15) / 100
            if (calc > 100000) 100000 else calc
        }
        id.contains("vc_4") || code.contains("FIRST") -> 20000
        id.contains("vc_5") || code.contains("POINTS") -> 30000
        title.contains("%") -> {
            val calc = (subtotal * 15) / 100
            if (calc > 100000) 100000 else calc
        }
        else -> {
            CartViewModel.parsePrice(voucher.hanMucKhuyenMai).let { if (it > 0) it else 30000 }
        }
    }

    return if (rawDiscount > subtotal) subtotal else rawDiscount
}

@Composable
fun VoucherPetPointsScreen(
    onBack: () -> Unit = {},
    onConfirm: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    cartViewModel: CartViewModel = viewModel(),
    checkoutViewModel: CheckoutViewModel = viewModel()
) {
    val context = LocalContext.current
    var isPointsEnabled by remember { mutableStateOf(cartViewModel.isUsePoints) }
    var selectedVoucherAmount by remember { mutableStateOf(cartViewModel.selectedVoucherDiscount) }
    var selectedVoucherId by remember { mutableStateOf<String?>(null) }

    var voucherList by remember { mutableStateOf<List<VoucherDetail>>(sampleVoucherDetails) }
    val subtotal = cartViewModel.calculateSubtotal()

    LaunchedEffect(Unit) {
        FirebaseFirestore.getInstance().collection("promotions")
            .get()
            .addOnSuccessListener { result ->
                val list = result.documents.mapNotNull { doc ->
                    doc.toObject(VoucherDetail::class.java)?.copy(id = doc.id)
                }
                if (list.isNotEmpty()) {
                    voucherList = list
                }
            }
    }

    val totalSaving = selectedVoucherAmount + if (isPointsEnabled) 15000 else 0

    Scaffold(
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp)
                    .background(CardSurface)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_check),
                                contentDescription = null,
                                tint = SuccessText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Giảm ${CartViewModel.formatPrice(selectedVoucherAmount)} + ${if (isPointsEnabled) "15.000đ điểm" else "0đ điểm"}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SecondaryText
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Tiết kiệm: ", fontSize = 12.sp, color = SecondaryText)
                            Text(
                                text = CartViewModel.formatPrice(totalSaving),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DangerText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(PrimaryCTA)
                            .clickable {
                                cartViewModel.selectedVoucherDiscount = selectedVoucherAmount
                                cartViewModel.isUsePoints = isPointsEnabled
                                checkoutViewModel.selectedVoucherDiscount = selectedVoucherAmount
                                checkoutViewModel.isUsePoints = isPointsEnabled
                                onConfirm()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_check),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Xác nhận áp dụng ưu đãi",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        },
        containerColor = GlobalBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SecondarySurface)
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = "Quay lại",
                        tint = PrimaryText,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "Khuyến Mãi & Pet Points",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AdminMaroon)
                        .clickable { onNavigateToProfile() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_person),
                        contentDescription = "Tài khoản",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // PET POINTS REDEMPTION CARD
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(SecondarySurface)
                    .border(1.dp, BorderDivider, RoundedCornerShape(20.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_leaf),
                                contentDescription = null,
                                tint = SuccessText,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Pet Points ",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText
                            )
                        }

                        Switch(
                            checked = isPointsEnabled,
                            onCheckedChange = { isPointsEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = AdminMaroon
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Số dư: 3.250 điểm (~32.500đ) • Giảm 15.000đ khi bật",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryText
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // SECTION: Chọn Voucher từ Firebase với kiểm tra điều kiện (Đơn tối thiểu)
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🎟", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Chọn mã giảm giá Avocado",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                    }
                    Text(
                        text = "Đơn hàng: ${CartViewModel.formatPrice(subtotal)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryCTA
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Option: Không dùng voucher
                VoucherOptionCard(
                    iconText = "0đ",
                    tagText = "Mặc định",
                    title = "Không dùng voucher",
                    subtitle = "Giảm 0đ cho đơn hàng",
                    isSelected = selectedVoucherId == null && selectedVoucherAmount == 0,
                    onClick = {
                        selectedVoucherId = null
                        selectedVoucherAmount = 0
                        cartViewModel.selectedVoucherDiscount = 0
                        checkoutViewModel.selectedVoucherDiscount = 0
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))

                voucherList.forEach { voucher ->
                    val minOrder = parseMinOrder(voucher)
                    val discountVal = calculateVoucherDiscount(voucher, subtotal)
                    val isEligible = subtotal >= minOrder
                    val isSelected = selectedVoucherId == voucher.id

                    VoucherOptionCard(
                        iconText = voucher.iconEmoji,
                        tagText = voucher.badge1,
                        title = voucher.title,
                        subtitle = voucher.dieuKienKhuyenMai.ifEmpty { voucher.subtitle },
                        isSelected = isSelected,
                        isEligible = isEligible,
                        onClick = {
                            if (!isEligible) {
                                Toast.makeText(
                                    context,
                                    "Đơn hàng chưa đạt giá trị tối thiểu (${CartViewModel.formatPrice(minOrder)}) để áp dụng mã này!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                selectedVoucherId = voucher.id
                                selectedVoucherAmount = discountVal
                                cartViewModel.selectedVoucherDiscount = discountVal
                                checkoutViewModel.selectedVoucherDiscount = discountVal
                                Toast.makeText(context, "Đã áp dụng mã ${voucher.chuongTrinhKhuyenMai} thành công!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun VoucherOptionCard(
    iconText: String,
    tagText: String,
    title: String,
    subtitle: String,
    isSelected: Boolean = false,
    isEligible: Boolean = true,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (isEligible) 2.dp else 0.dp, RoundedCornerShape(16.dp), ambientColor = BorderDivider)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isEligible) CardSurface else GlobalBackground)
            .border(
                1.dp,
                when {
                    !isEligible -> BorderDivider.copy(alpha = 0.5f)
                    isSelected -> PrimaryCTA
                    else -> BorderDivider
                },
                RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isEligible) SecondarySurface else SecondarySurface.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = iconText,
                    fontSize = if (iconText.length > 2) 11.sp else 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isEligible) SecondarySoftText else MutedText
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isEligible) SecondarySoft else SecondarySurface)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = tagText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isEligible) SecondarySoftText else MutedText
                        )
                    }

                    if (!isEligible) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFEE2E2))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Chưa đủ điều kiện đơn",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = DangerText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isEligible) PrimaryText else MutedText
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = if (isEligible) MutedText else MutedText.copy(alpha = 0.5f)
                )
            }

            RadioButton(
                selected = isSelected && isEligible,
                onClick = onClick,
                enabled = isEligible,
                colors = RadioButtonDefaults.colors(
                    selectedColor = PrimaryCTA,
                    unselectedColor = BorderDivider,
                    disabledUnselectedColor = BorderDivider.copy(alpha = 0.3f)
                )
            )
        }
    }
}
