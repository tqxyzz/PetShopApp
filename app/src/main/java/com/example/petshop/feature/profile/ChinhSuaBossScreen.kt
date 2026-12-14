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
import com.example.petshop.data.model.PetModel
import com.example.petshop.ui.components.PetShopTextField
import com.example.petshop.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

@Composable
fun ChinhSuaBossScreen(
    petId: String = "",
    onBack: () -> Unit,
    onSaveSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentUser = FirebaseAuth.getInstance().currentUser
    val userId = currentUser?.uid ?: ""

    var currentPetId by remember { mutableStateOf(petId) }
    var petName by remember { mutableStateOf("") }
    var petBreed by remember { mutableStateOf("") }
    var petAge by remember { mutableStateOf("") }
    var petWeight by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf("Đực") }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(petId) {
        val db = FirebaseFirestore.getInstance()
        if (petId.isNotBlank()) {
            db.collection("Thong_Tin_Thu_Cung").document(petId).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val pet = doc.toObject(PetModel::class.java)
                        if (pet != null) {
                            currentPetId = doc.id
                            petName = pet.ten_thu_cung
                            petBreed = pet.loai_thu_cung
                            petAge = pet.tuoi_thu_cung
                            petWeight = pet.can_nang_thu_cung
                            if (pet.gioi_tinh_thu_cung.isNotBlank()) selectedGender = pet.gioi_tinh_thu_cung
                        }
                    }
                }
        } else if (userId.isNotBlank()) {
            db.collection("Thong_Tin_Thu_Cung")
                .whereEqualTo("ma_tai_khoan", userId)
                .get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot != null && !snapshot.isEmpty) {
                        val doc = snapshot.documents.first()
                        val pet = doc.toObject(PetModel::class.java)
                        if (pet != null) {
                            currentPetId = doc.id
                            petName = pet.ten_thu_cung
                            petBreed = pet.loai_thu_cung
                            petAge = pet.tuoi_thu_cung
                            petWeight = pet.can_nang_thu_cung
                            if (pet.gioi_tinh_thu_cung.isNotBlank()) selectedGender = pet.gioi_tinh_thu_cung
                        }
                    }
                }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GlobalBackground)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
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
                text = "Chỉnh Sửa Hồ Sơ Thú Cưng",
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
                    painter = painterResource(id = R.drawable.ic_person),
                    contentDescription = "Profile",
                    tint = PrimaryCTA,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Avatar & Boss ID Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.size(100.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(SecondarySurface)
                        .border(2.dp, PrimaryCTA, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_paw),
                        contentDescription = "Pet Avatar",
                        tint = PrimaryCTA,
                        modifier = Modifier.size(50.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Cập nhật thông tin bé cưng trên Firebase",
                fontSize = 12.sp,
                color = MutedText
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Basic Info Card Container
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                .clip(RoundedCornerShape(24.dp))
                .background(CardSurface)
                .border(1.dp, BorderDivider, RoundedCornerShape(24.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_store),
                    contentDescription = null,
                    tint = PrimaryCTA,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Thông tin cơ bản",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
            }

            PetShopTextField(
                value = petName,
                onValueChange = { petName = it },
                label = "Tên bé cưng",
                placeholder = "Nhập tên bé cưng",
                isRequired = true
            )

            PetShopTextField(
                value = petBreed,
                onValueChange = { petBreed = it },
                label = "Giống loài / Chủng loại",
                placeholder = "VD: Mèo Anh lông ngắn, Chó Poodle..."
            )

            PetShopTextField(
                value = petAge,
                onValueChange = { petAge = it },
                label = "Tuổi / Tháng tuổi",
                placeholder = "VD: 5 tháng, 1 tuổi..."
            )

            PetShopTextField(
                value = petWeight,
                onValueChange = { petWeight = it },
                label = "Cân nặng (kg)",
                placeholder = "VD: 3.5"
            )

            // Giới tính
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Giới tính bé cưng",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SecondaryText
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("Đực", "Cái").forEach { gender ->
                        val isSelected = selectedGender == gender
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) PrimaryCTA else SecondarySurface)
                                .border(
                                    1.dp,
                                    if (isSelected) PrimaryCTA else BorderDivider,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedGender = gender },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = gender,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) OnPrimaryText else SecondaryText
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Bottom Action Buttons
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    if (petName.isBlank()) {
                        Toast.makeText(context, "Vui lòng nhập tên bé cưng!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    val db = FirebaseFirestore.getInstance()
                    val targetId = if (currentPetId.isNotBlank()) currentPetId else db.collection("Thong_Tin_Thu_Cung").document().id

                    val updateMap = mapOf(
                        "ma_Thong_Tin_Thu_Cung" to targetId,
                        "ma_tai_khoan" to userId,
                        "ten_thu_cung" to petName.trim(),
                        "loai_thu_cung" to petBreed.trim(),
                        "tuoi_thu_cung" to petAge.trim(),
                        "can_nang_thu_cung" to petWeight.trim(),
                        "gioi_tinh_thu_cung" to selectedGender
                    )

                    isLoading = true
                    db.collection("Thong_Tin_Thu_Cung").document(targetId)
                        .set(updateMap, SetOptions.merge())
                        .addOnSuccessListener {
                            isLoading = false
                            Toast.makeText(context, "Đã cập nhật hồ sơ thú cưng thành công!", Toast.LENGTH_SHORT).show()
                            onSaveSuccess()
                        }
                        .addOnFailureListener { e ->
                            isLoading = false
                            Toast.makeText(context, "Lỗi cập nhật: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_shield_check),
                        contentDescription = null,
                        tint = OnPrimaryText,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isLoading) "Đang lưu..." else "Lưu thay đổi hồ sơ",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnPrimaryText
                    )
                }
            }

            Button(
                onClick = {
                    if (currentPetId.isNotBlank()) {
                        isLoading = true
                        FirebaseFirestore.getInstance().collection("Thong_Tin_Thu_Cung").document(currentPetId)
                            .delete()
                            .addOnSuccessListener {
                                isLoading = false
                                Toast.makeText(context, "Đã xóa hồ sơ thú cưng!", Toast.LENGTH_SHORT).show()
                                onSaveSuccess()
                            }
                            .addOnFailureListener { e ->
                                isLoading = false
                                Toast.makeText(context, "Lỗi xóa: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                            }
                    } else {
                        onSaveSuccess()
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DangerBg)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_trash),
                        contentDescription = null,
                        tint = DangerText,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Xóa hồ sơ bé cưng này",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DangerText
                    )
                }
            }
        }
    }
}
