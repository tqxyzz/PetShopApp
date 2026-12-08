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
fun SuaDiaChiScreen(
    addressId: String,
    onBack: () -> Unit,
    onAddressUpdated: () -> Unit,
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
    var isLoadingBySave by remember { mutableStateOf(false) }

    var showProvinceDialog by remember { mutableStateOf(false) }
    var showWardDialog by remember { mutableStateOf(false) }

    val currentProvinceObj = remember(provinceCity) {
        VietnamLocationsData.provinces.find { it.name == provinceCity }
            ?: VietnamLocationsData.provinces[0]
    }
    val wardNames = remember(currentProvinceObj) {
        currentProvinceObj.wards.map { it.name }
    }

    LaunchedEffect(addressId) {
        if (addressId.isNotBlank()) {
            FirebaseFirestore.getInstance().collection("addresses").document(addressId)
                .get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val isDef = doc.getBoolean("isDefault") ?: doc.getBoolean("default") ?: false
                        val addr = doc.toObject(AddressModel::class.java)
                        if (addr != null) {
                            fullName = addr.fullName
                            phoneNumber = addr.phoneNumber
                            provinceCity = addr.provinceCity.ifBlank { "TP. Hồ Chí Minh" }
                            commune = addr.commune.ifBlank { "Phường Tân Phong" }
                            detailAddress = addr.detailAddress
                            addressType = addr.addressType
                            note = addr.note
                            isDefault = isDef
                        }
                    }
                }
        }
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
                        text = "Chỉnh sửa địa chỉ",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                    Text(
                        text = "Cập nhật thông tin nhận hàng • Avocado",
                        fontSize = 11.sp,
                        color = MutedText
                    )
                }

                // Top-Right Delete Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(DangerBg)
                        .clickable {
                            if (addressId.isNotBlank()) {
                                FirebaseFirestore.getInstance().collection("addresses").document(addressId)
                                    .delete()
                                    .addOnSuccessListener {
                                        Toast.makeText(context, "Đã xóa địa chỉ thành công", Toast.LENGTH_SHORT).show()
                                        onAddressUpdated()
                                    }
                                    .addOnFailureListener { e ->
                                        Toast.makeText(context, "Lỗi xóa: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                    }
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_trash),
                            contentDescription = "Delete",
                            tint = DangerText,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Xóa",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DangerText
                        )
                    }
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
                        Column {
                            Text(
                                text = "Chi tiết địa chỉ",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText
                            )
                            Text(
                                text = "Đang chỉnh sửa địa chỉ đã lưu",
                                fontSize = 11.sp,
                                color = MutedText
                            )
                        }
                        if (isDefault) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SuccessBg)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "Mặc định",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessText
                                )
                            }
                        }
                    }

                    PetShopTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = "Họ và tên *",
                        placeholder = "Nhập họ tên",
                        isRequired = true
                    )

                    PetShopTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = "Số điện thoại *",
                        placeholder = "Nhập số điện thoại",
                        isRequired = true
                    )

                    // Region fields (2-level: Province & Ward)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Khu vực giao hàng *", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = SecondaryText)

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
                        placeholder = "Số nhà, tên đường...",
                        isRequired = true
                    )

                    // Address Type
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

                    PetShopTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = "Ghi chú giao hàng",
                        placeholder = "Ví dụ: Gọi trước khi giao 10 phút..."
                    )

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
                                    text = "Địa chỉ mặc định sẽ được chọn tự động khi đặt hàng",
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

            // Bottom Action Buttons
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
                            Toast.makeText(context, "Vui lòng điền đầy đủ thông tin bắt buộc!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        isLoadingBySave = true
                        val currentUser = FirebaseAuth.getInstance().currentUser
                        val userId = currentUser?.uid ?: "guest_user"
                        val db = FirebaseFirestore.getInstance()

                        val updatedMap = mapOf(
                            "fullName" to fullName.trim(),
                            "phoneNumber" to phoneNumber.trim(),
                            "provinceCity" to provinceCity,
                            "district" to "",
                            "commune" to commune,
                            "detailAddress" to detailAddress.trim(),
                            "note" to note.trim(),
                            "isDefault" to isDefault,
                            "default" to isDefault,
                            "addressType" to addressType
                        )

                        db.collection("addresses")
                            .whereEqualTo("ma_tai_khoan", userId)
                            .get()
                            .addOnSuccessListener { snapshots ->
                                val batch = db.batch()
                                for (doc in snapshots) {
                                    val isMatch = doc.id == addressId
                                    val shouldBeDefault = if (isMatch) isDefault else false
                                    batch.update(doc.reference, "isDefault", shouldBeDefault)
                                    batch.update(doc.reference, "default", shouldBeDefault)
                                }
                                val docRef = db.collection("addresses").document(addressId)
                                batch.update(docRef, updatedMap)
                                batch.commit()
                                    .addOnSuccessListener {
                                        isLoadingBySave = false
                                        Toast.makeText(context, "Cập nhật địa chỉ thành công!", Toast.LENGTH_SHORT).show()
                                        onAddressUpdated()
                                    }
                                    .addOnFailureListener { e ->
                                        isLoadingBySave = false
                                        Toast.makeText(context, "Lỗi: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                    }
                            }
                    },
                    enabled = !isLoadingBySave,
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
                            text = if (isLoadingBySave) "Đang lưu..." else "Lưu thay đổi",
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
