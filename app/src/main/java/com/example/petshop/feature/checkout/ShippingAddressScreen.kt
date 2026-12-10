package com.example.petshop.feature.checkout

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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.petshop.R
import com.example.petshop.data.model.AddressModel
import com.example.petshop.feature.cart.CartViewModel
import com.example.petshop.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ShippingAddressScreen(
    onBack: () -> Unit = {},
    onContinueToPayment: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToAddAddress: () -> Unit = {},
    onNavigateToEditAddress: (String) -> Unit = {},
    viewModel: CheckoutViewModel = viewModel()
) {
    val context = LocalContext.current
    var addressList by remember { mutableStateOf<List<AddressModel>>(emptyList()) }
    var selectedAddressId by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    val currentUser = FirebaseAuth.getInstance().currentUser
    val userId = currentUser?.uid ?: "guest_user"

    LaunchedEffect(userId) {
        FirebaseFirestore.getInstance().collection("addresses")
            .whereEqualTo("ma_tai_khoan", userId)
            .addSnapshotListener { snapshot, error ->
                isLoading = false
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        val isDef = doc.getBoolean("isDefault") ?: doc.getBoolean("default") ?: false
                        doc.toObject(AddressModel::class.java)?.copy(isDefault = isDef)
                    }
                    addressList = list
                    if (list.isNotEmpty() && selectedAddressId.isBlank()) {
                        val defaultAddr = list.find { it.isDefault } ?: list[0]
                        selectedAddressId = defaultAddr.id
                        viewModel.recipientName = defaultAddr.fullName
                        viewModel.recipientPhone = defaultAddr.phoneNumber
                        viewModel.fullAddress = "${defaultAddr.detailAddress}, ${defaultAddr.commune}, ${defaultAddr.district}, ${defaultAddr.provinceCity}"
                    }
                }
            }
    }

    val shippingFee = viewModel.calculateShippingFee()
    val shippingFeeText = if (shippingFee == 0) "Miễn phí 0đ" else CartViewModel.formatPrice(shippingFee)

    Scaffold(
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp)
                    .background(CardSurface)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Phí giao hàng: ", fontSize = 12.sp, color = SecondaryText)
                            Text(
                                text = shippingFeeText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AdminMaroon
                            )
                        }
                        Text(
                            text = "💸 Giảm 25.000đ Freeship",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SuccessText
                        )
                    }

                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(PrimaryCTA)
                            .clickable {
                                if (addressList.isEmpty()) {
                                    Toast.makeText(context, "Vui lòng thêm địa chỉ nhận hàng!", Toast.LENGTH_SHORT).show()
                                } else {
                                    onContinueToPayment()
                                }
                            }
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Tiếp tục thanh toán ›",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnPrimaryText
                        )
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
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Bar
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
                        .background(SecondarySurface)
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
                    text = "Địa Chỉ & Vận Chuyển",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SecondarySurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_person),
                        contentDescription = "Profile",
                        tint = PrimaryCTA,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Section 1: Address Section Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_truck),
                        contentDescription = null,
                        tint = PrimaryCTA,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Địa chỉ nhận hàng",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                }

                Text(
                    text = "+ Nhập mới",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryCTA,
                    modifier = Modifier.clickable { onNavigateToAddAddress() }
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
            } else if (addressList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .shadow(4.dp, RoundedCornerShape(20.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                        .clip(RoundedCornerShape(20.dp))
                        .background(CardSurface)
                        .border(1.dp, BorderDivider, RoundedCornerShape(20.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "Chưa có địa chỉ nhận hàng nào", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Text(text = "Vui lòng thêm địa chỉ nhận hàng để tiếp tục thanh toán.", fontSize = 12.sp, color = MutedText, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = { onNavigateToAddAddress() },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                        ) {
                            Text(text = "+ Thêm địa chỉ nhận hàng", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = OnPrimaryText)
                        }
                    }
                }
            } else {
                addressList.forEach { address ->
                    val isSelected = selectedAddressId == address.id
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .shadow(if (isSelected) 4.dp else 2.dp, RoundedCornerShape(20.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                            .clip(RoundedCornerShape(20.dp))
                            .background(CardSurface)
                            .border(
                                if (isSelected) 2.dp else 1.dp,
                                if (isSelected) PrimaryCTA else BorderDivider,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                selectedAddressId = address.id
                                viewModel.recipientName = address.fullName
                                viewModel.recipientPhone = address.phoneNumber
                                viewModel.fullAddress = "${address.detailAddress}, ${address.commune}, ${address.district}, ${address.provinceCity}"
                            }
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        selectedAddressId = address.id
                                        viewModel.recipientName = address.fullName
                                        viewModel.recipientPhone = address.phoneNumber
                                        viewModel.fullAddress = "${address.detailAddress}, ${address.commune}, ${address.district}, ${address.provinceCity}"
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = PrimaryCTA)
                                )

                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "${address.fullName} • ${address.phoneNumber}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryText
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(SecondarySurface)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = address.addressType,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = SecondaryText
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${address.detailAddress}, ${address.commune}, ${address.district}, ${address.provinceCity}",
                                        fontSize = 12.sp,
                                        color = SecondaryText,
                                        lineHeight = 16.sp
                                    )
                                }
                            }

                            // Edit & Delete buttons next to address
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SecondarySurface)
                                        .clickable { onNavigateToEditAddress(address.id) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "Sửa",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryCTA
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(DangerBg)
                                        .clickable {
                                            FirebaseFirestore.getInstance().collection("addresses")
                                                .document(address.id)
                                                .delete()
                                                .addOnSuccessListener {
                                                    Toast.makeText(context, "Đã xóa địa chỉ thành công", Toast.LENGTH_SHORT).show()
                                                }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_trash),
                                        contentDescription = "Delete",
                                        tint = DangerText,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Phương thức giao hàng
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_truck),
                    contentDescription = null,
                    tint = PrimaryCTA,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Phương thức giao hàng",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
            }

            val deliveryMethods = listOf(
                Triple("Hỏa tốc 2 Giờ (Avocado Express) 🚀", "Nhận trước 16:30 chiều nay", "10.000đ"),
                Triple("Giao hàng Nhanh (Tiêu chuẩn) ⚡", "Dự kiến ngày mai", "Miễn phí"),
                Triple("Giao tiết kiệm & Hàng kềnh 📦", "Dự kiến 2-3 ngày tới", "Miễn phí")
            )

            var selectedDelivery by remember { mutableStateOf("Hỏa tốc 2 Giờ (Avocado Express) 🚀") }

            deliveryMethods.forEach { (title, subtitle, price) ->
                val isSel = selectedDelivery == title
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .shadow(2.dp, RoundedCornerShape(20.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                        .clip(RoundedCornerShape(20.dp))
                        .background(CardSurface)
                        .border(
                            if (isSel) 2.dp else 1.dp,
                            if (isSel) PrimaryCTA else BorderDivider,
                            RoundedCornerShape(20.dp)
                        )
                        .clickable {
                            selectedDelivery = title
                            viewModel.selectedShippingOptionIndex = when {
                                title.contains("Hỏa tốc", true) -> 0
                                title.contains("Nhanh", true) || title.contains("Tiêu chuẩn", true) -> 1
                                else -> 2
                            }
                        }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            RadioButton(
                                selected = isSel,
                                onClick = {
                                    selectedDelivery = title
                                    viewModel.selectedShippingOptionIndex = when {
                                        title.contains("Hỏa tốc", true) -> 0
                                        title.contains("Nhanh", true) || title.contains("Tiêu chuẩn", true) -> 1
                                        else -> 2
                                    }
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = PrimaryCTA)
                            )
                            Column {
                                Text(
                                    text = title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = subtitle,
                                    fontSize = 11.sp,
                                    color = MutedText
                                )
                            }
                        }

                        Text(
                            text = price,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (price.contains("0.000")) DangerText else SuccessText
                        )
                    }
                }
            }
        }
    }
}
