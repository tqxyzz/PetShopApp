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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.petshop.data.model.AddressModel
import com.example.petshop.data.model.VietnamLocationsData
import com.example.petshop.ui.components.LocationPickerDialog
import com.example.petshop.ui.components.PetShopTextField
import com.example.petshop.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ThemDiaChiScreen(
    onBack: () -> Unit,
    onAddressAdded: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var fullName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var provinceCity by remember { mutableStateOf("TP. Hồ Chí Minh") }
    var commune by remember { mutableStateOf("Phường Tân Phong") }
    var detailAddress by remember { mutableStateOf("") }
    var addressType by remember { mutableStateOf("Nhà riêng") }
    var note by remember { mutableStateOf("") }
    var isDefault by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    var showProvinceDialog by remember { mutableStateOf(false) }
    var showWardDialog by remember { mutableStateOf(false) }

    val currentProvinceObj = remember(provinceCity) {
        VietnamLocationsData.provinces.find { it.name == provinceCity }
            ?: VietnamLocationsData.provinces[0]
    }
    val wardNames = remember(currentProvinceObj) {
        currentProvinceObj.wards.map { it.name }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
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

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Thêm địa chỉ mới",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                    Text(
                        text = "Sổ địa chỉ nhận hàng • Avocado Pet",
                        fontSize = 11.sp,
                        color = MutedText
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PrimaryCTA.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_truck),
                        contentDescription = null,
                        tint = PrimaryCTA,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Form Card Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderDivider, RoundedCornerShape(24.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Thông tin người nhận",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(DangerBg)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Bắt buộc *",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = DangerText
                            )
                        }
                    }

                    PetShopTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = "Họ và tên *",
                        placeholder = "Ví dụ: Nguyễn Thùy Linh",
                        isRequired = true
                    )

                    PetShopTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = "Số điện thoại *",
                        placeholder = "Ví dụ: 0987654321",
                        isRequired = true
                    )

                    // Region selection fields (2-level: Province & Ward)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Khu vực giao hàng *", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SecondaryText)

                        // Province Selector Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(SecondarySurface)
                                .border(1.dp, BorderDivider, RoundedCornerShape(16.dp))
                                .clickable { showProvinceDialog = true }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = provinceCity, fontSize = 14.sp, color = PrimaryText, fontWeight = FontWeight.Medium)
                                Text(text = "▼", fontSize = 12.sp, color = MutedText)
                            }
                        }

                        // Ward / Commune Selector Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(SecondarySurface)
                                .border(1.dp, BorderDivider, RoundedCornerShape(16.dp))
                                .clickable { showWardDialog = true }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = commune, fontSize = 14.sp, color = PrimaryText, fontWeight = FontWeight.Medium)
                                Text(text = "▼", fontSize = 12.sp, color = MutedText)
                            }
                        }
                    }

                    PetShopTextField(
                        value = detailAddress,
                        onValueChange = { detailAddress = it },
                        label = "Địa chỉ cụ thể *",
                        placeholder = "Số nhà, tên đường, tòa nhà / chung cư...",
                        isRequired = true
                    )

                    // Address Type (Nhà riêng / Văn phòng)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "Loại địa chỉ", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SecondaryText)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf("Nhà riêng", "Văn phòng").forEach { type ->
                                val isSelected = addressType == type
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isSelected) SecondarySoft else SecondarySurface)
                                        .border(1.dp, if (isSelected) PrimaryCTA else BorderDivider, RoundedCornerShape(14.dp))
                                        .clickable { addressType = type },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            painter = painterResource(id = if (type == "Nhà riêng") R.drawable.ic_store else R.drawable.ic_person),
                                            contentDescription = null,
                                            tint = if (isSelected) SecondarySoftText else MutedText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = type,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) SecondarySoftText else SecondaryText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Delivery Note
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PetShopTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = "Ghi chú giao hàng (cho shipper)",
                            placeholder = "Ví dụ: Gọi trước khi giao 10 phút, nhà có cún cưng nên bấm chuông nhẹ..."
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Gọi trước khi giao", "Gửi bảo vệ / lễ tân", "Giao giờ hành chính").forEach { chip ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SecondarySurface)
                                        .border(1.dp, BorderDivider, RoundedCornerShape(10.dp))
                                        .clickable {
                                            note = if (note.isBlank()) chip else "$note, $chip"
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Text(text = chip, fontSize = 11.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }

                    // Default Switch Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SecondarySurface)
                            .border(1.dp, BorderDivider, RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Đặt làm địa chỉ mặc định",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Ưu tiên chọn sẵn địa chỉ này khi thanh toán đơn hàng",
                                    fontSize = 11.sp,
                                    color = MutedText,
                                    lineHeight = 15.sp
                                )
                            }

                            Switch(
                                checked = isDefault,
                                onCheckedChange = { isDefault = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = OnPrimaryText,
                                    checkedTrackColor = PrimaryCTA,
                                    uncheckedThumbColor = OnPrimaryText,
                                    uncheckedTrackColor = BorderDivider
                                )
                            )
                        }
                    }
                }
            }

            // Bottom Action Buttons (Hủy & Lưu địa chỉ)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onBack() },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface)
                ) {
                    Text(
                        text = "Hủy",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryText
                    )
                }

                Button(
                    onClick = {
                        if (fullName.isBlank() || phoneNumber.isBlank() || detailAddress.isBlank()) {
                            Toast.makeText(context, "Vui lòng điền đầy đủ họ tên, số điện thoại và địa chỉ cụ thể!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        isLoading = true
                        val currentUser = FirebaseAuth.getInstance().currentUser
                        val userId = currentUser?.uid ?: "guest_user"
                        val db = FirebaseFirestore.getInstance()
                        val docRef = db.collection("addresses").document()
                        val addressId = docRef.id

                        val address = AddressModel(
                            id = addressId,
                            ma_tai_khoan = userId,
                            fullName = fullName.trim(),
                            phoneNumber = phoneNumber.trim(),
                            provinceCity = provinceCity,
                            district = "",
                            commune = commune,
                            detailAddress = detailAddress.trim(),
                            note = note.trim(),
                            isDefault = isDefault,
                            addressType = addressType
                        )

                        if (isDefault) {
                            db.collection("addresses")
                                .whereEqualTo("ma_tai_khoan", userId)
                                .get()
                                .addOnSuccessListener { snapshots ->
                                    val batch = db.batch()
                                    for (doc in snapshots) {
                                        batch.update(doc.reference, "isDefault", false)
                                        batch.update(doc.reference, "default", false)
                                    }
                                    batch.set(docRef, address)
                                    batch.commit()
                                        .addOnSuccessListener {
                                            isLoading = false
                                            Toast.makeText(context, "Thêm địa chỉ thành công!", Toast.LENGTH_SHORT).show()
                                            onAddressAdded()
                                        }
                                        .addOnFailureListener { e ->
                                            isLoading = false
                                            Toast.makeText(context, "Lỗi: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                        }
                                }
                        } else {
                            docRef.set(address)
                                .addOnSuccessListener {
                                    isLoading = false
                                    Toast.makeText(context, "Thêm địa chỉ thành công!", Toast.LENGTH_SHORT).show()
                                    onAddressAdded()
                                }
                                .addOnFailureListener { e ->
                                    isLoading = false
                                    Toast.makeText(context, "Lỗi: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .weight(1.5f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_shield_check),
                            contentDescription = null,
                            tint = OnPrimaryText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isLoading) "Đang lưu..." else "Lưu địa chỉ",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnPrimaryText
                        )
                    }
                }
            }
        }

        // Province Picker Dialog
        if (showProvinceDialog) {
            LocationPickerDialog(
                title = "Chọn Tỉnh / Thành phố",
                items = VietnamLocationsData.provinces.map { it.name },
                onItemSelected = { selectedProv ->
                    provinceCity = selectedProv
                    val newProvObj = VietnamLocationsData.provinces.find { it.name == selectedProv }
                    commune = newProvObj?.wards?.firstOrNull()?.name ?: ""
                },
                onDismiss = { showProvinceDialog = false }
            )
        }

        // Ward Picker Dialog
        if (showWardDialog) {
            LocationPickerDialog(
                title = "Chọn Phường / Xã ($provinceCity)",
                items = wardNames,
                onItemSelected = { selectedWard ->
                    commune = selectedWard
                },
                onDismiss = { showWardDialog = false }
            )
        }
    }
}
