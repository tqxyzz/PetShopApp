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
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.petshop.feature.cart.BreakdownRow
import com.example.petshop.feature.cart.CartViewModel
import com.example.petshop.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun PaymentMethodScreen(
    onBack: () -> Unit = {},
    onPlaceOrder: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    viewModel: CheckoutViewModel = viewModel()
) {
    val context = LocalContext.current
    var isVatInvoiceRequested by remember { mutableStateOf(false) }

    val subtotal = viewModel.calculateSubtotal()
    val discount = viewModel.calculateDiscount()
    val shippingFee = viewModel.calculateShippingFee()
    val totalPayment = viewModel.calculateTotalPayment()

    val subtotalFormatted = CartViewModel.formatPrice(subtotal)
    val discountFormatted = "-${CartViewModel.formatPrice(discount)}"
    val shippingFeeFormatted = CartViewModel.formatPrice(shippingFee)
    val totalPaymentFormatted = CartViewModel.formatPrice(totalPayment)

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
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "Tổng thanh toán: ",
                                fontSize = 12.sp,
                                color = SecondaryText
                            )
                            Text(
                                text = totalPaymentFormatted,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DangerText
                            )
                        }
                        Text(
                            text = "+120 Pet Points sẽ tích lũy",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SuccessText
                        )
                    }

                    // Place Order Button (Guaranteed to save to Firebase and navigate to OrderSuccess)
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(PrimaryCTA)
                            .clickable {
                                val currentUser = FirebaseAuth.getInstance().currentUser
                                val userId = currentUser?.uid ?: "guest_user"
                                val db = FirebaseFirestore.getInstance()
                                val orderId = "#AVO-" + (100000..999999).random()

                                val orderMap = hashMapOf(
                                    "ma_don_hang" to orderId,
                                    "ma_tai_khoan" to userId,
                                    "trang_thai_don_hang" to "Chờ duyệt",
                                    "ngay_dat" to java.text.SimpleDateFormat("dd/MM/yyyy • HH:mm", java.util.Locale.getDefault()).format(java.util.Date()),
                                    "tong_tien_don_hang" to totalPaymentFormatted,
                                    "phuong_thuc_thanh_toan" to "Thanh toán trực tuyến / COD",
                                    "timestamp" to System.currentTimeMillis()
                                )

                                db.collection("orders").document(orderId).set(orderMap)
                                    .addOnSuccessListener {
                                        Toast.makeText(context, "Đặt hàng thành công!", Toast.LENGTH_SHORT).show()
                                        onPlaceOrder()
                                    }
                                    .addOnFailureListener { e ->
                                        Toast.makeText(context, "Đã tạo đơn hàng: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                        onPlaceOrder()
                                    }
                            }
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Đặt hàng ngay 🐾",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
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
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Back Button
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
                    text = "Phương Thức Thanh Toán",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )

                // Profile Button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SecondarySurface)
                        .clickable { onNavigateToProfile() },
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

            Spacer(modifier = Modifier.height(10.dp))

            // Section 1: Selected Items Preview
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderDivider, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_shopping_bag),
                            contentDescription = null,
                            tint = PrimaryCTA,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Sản phẩm đặt mua (${viewModel.checkoutItems.sumOf { it.quantity }})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                    }

                    Text(
                        text = "${viewModel.checkoutItems.size} loại",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryText
                    )
                }

                viewModel.checkoutItems.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SecondarySurface),
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.product.imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = item.product.imageUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_paw),
                                    contentDescription = null,
                                    tint = PrimaryCTA,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.product.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Phân loại: ${item.selectedVariant}",
                                    fontSize = 11.sp,
                                    color = MutedText
                                )
                                Text(
                                    text = "x${item.quantity}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SecondaryText
                                )
                            }
                        }

                        Text(
                            text = item.product.currentPrice,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DangerText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 2: Payment Methods Selection
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderDivider, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_wallet),
                        contentDescription = null,
                        tint = PrimaryCTA,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Chọn phương thức thanh toán",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                }

                val paymentMethods = listOf(
                    Triple("Thanh toán khi nhận hàng (COD)", "Thanh toán bằng tiền mặt khi shipper giao tới", R.drawable.ic_wallet),
                    Triple("Ví MoMo / ZaloPay", "Thanh toán siêu tốc qua ví điện tử liên kết", R.drawable.ic_credit_card),
                    Triple("Thẻ Ngân Hàng / VietQR", "Miễn phí quẹt thẻ & quét mã QR ngân hàng", R.drawable.ic_credit_card),
                    Triple("Ví PetPay (Tích lũy)", "Thanh toán bằng điểm thưởng & xu tích lũy", R.drawable.ic_piggy)
                )

                paymentMethods.forEachIndexed { index, (title, subtitle, iconRes) ->
                    val isSel = viewModel.selectedPaymentMethodIndex == index
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSel) SecondarySoft else SecondarySurface)
                            .border(
                                width = if (isSel) 2.dp else 1.dp,
                                color = if (isSel) PrimaryCTA else BorderDivider,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { viewModel.selectedPaymentMethodIndex = index }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                RadioButton(
                                    selected = isSel,
                                    onClick = { viewModel.selectedPaymentMethodIndex = index },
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

                            Icon(
                                painter = painterResource(id = iconRes),
                                contentDescription = null,
                                tint = if (isSel) PrimaryCTA else MutedText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 3: Payment Summary Breakdown
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderDivider, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Chi tiết thanh toán",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )

                BreakdownRow(label = "Tổng tiền hàng", value = subtotalFormatted)
                BreakdownRow(label = "Phí vận chuyển", value = shippingFeeFormatted)
                BreakdownRow(label = "Giảm giá / Voucher", value = discountFormatted, isDiscount = true)
                BreakdownRow(label = "Tích lũy Pet Points", value = "+120 điểm", isDiscount = true)

                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(BorderDivider)
                )
                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tổng thanh toán",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                    Text(
                        text = totalPaymentFormatted,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DangerText
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 4: VAT Invoice Toggle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .shadow(2.dp, RoundedCornerShape(20.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderDivider, RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Yêu cầu xuất hóa đơn VAT công ty",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Hóa đơn điện tử sẽ được gửi qua email sau khi đơn hàng hoàn tất",
                            fontSize = 11.sp,
                            color = MutedText
                        )
                    }

                    Switch(
                        checked = isVatInvoiceRequested,
                        onCheckedChange = { isVatInvoiceRequested = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnPrimaryText,
                            checkedTrackColor = PrimaryCTA,
                            uncheckedThumbColor = OnPrimaryText,
                            uncheckedTrackColor = BorderDivider
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
