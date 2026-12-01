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
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.petshop.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun DanhSachBossScreen(
    onBack: () -> Unit,
    onNavigateToAddPet: () -> Unit,
    onNavigateToPetDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var petList by remember { mutableStateOf<List<PetModel>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val userId = currentUser?.uid ?: "guest_user"
        val db = FirebaseFirestore.getInstance()

        db.collection("Thong_Tin_Thu_Cung")
            .whereEqualTo("ma_tai_khoan", userId)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.isEmpty) {
                    // Seed sample pets to Firestore for this account so user has test data immediately
                    val pet1Id = db.collection("Thong_Tin_Thu_Cung").document().id
                    val pet2Id = db.collection("Thong_Tin_Thu_Cung").document().id

                    val pet1 = PetModel(
                        ma_Thong_Tin_Thu_Cung = pet1Id,
                        ma_tai_khoan = userId,
                        ten_thu_cung = "Miu",
                        tuoi_thu_cung = "5 tháng",
                        can_nang_thu_cung = "3.5",
                        gioi_tinh_thu_cung = "Cái",
                        loai_thu_cung = "Mèo Anh lông ngắn"
                    )
                    val pet2 = PetModel(
                        ma_Thong_Tin_Thu_Cung = pet2Id,
                        ma_tai_khoan = userId,
                        ten_thu_cung = "Bơ",
                        tuoi_thu_cung = "1 tuổi",
                        can_nang_thu_cung = "4.2",
                        gioi_tinh_thu_cung = "Đực",
                        loai_thu_cung = "Chó Poodle"
                    )

                    db.collection("Thong_Tin_Thu_Cung").document(pet1Id).set(pet1)
                    db.collection("Thong_Tin_Thu_Cung").document(pet2Id).set(pet2)
                }
            }

        db.collection("Thong_Tin_Thu_Cung")
            .whereEqualTo("ma_tai_khoan", userId)
            .addSnapshotListener { snapshot, error ->
                isLoading = false
                if (error != null) {
                    Toast.makeText(context, "Lỗi tải danh sách: ${error.localizedMessage}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(PetModel::class.java)
                    }
                    petList = list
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
                text = "Quản Lý Boss Cưng",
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

        // Top Info Banner: Không gian riêng cho Boss
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                .clip(RoundedCornerShape(24.dp))
                .background(CardSurface)
                .border(1.dp, BorderDivider, RoundedCornerShape(24.dp))
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(SecondarySoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_paw),
                        contentDescription = null,
                        tint = PrimaryCTA,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Không gian riêng cho Boss",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                        Text(text = "🥑", fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Cá nhân hóa trải nghiệm mua sắm cho từng Boss cưng của Sen! Chọn Boss đang ưu tiên để nhận gợi ý khẩu phần & ưu đãi phù hợp nhất.",
                        fontSize = 11.sp,
                        color = SecondaryText,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Title Row: Danh sách Boss cưng
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Danh sách Boss cưng",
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
                        text = "${petList.size} bé",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondarySoftText
                    )
                }
            }

            Text(
                text = "Firestore Sync ✓",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = SuccessText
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
        } else if (petList.isEmpty()) {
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
                        painter = painterResource(id = R.drawable.ic_paw),
                        contentDescription = null,
                        tint = MutedText,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "Chưa có hồ sơ Boss cưng nào",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                    Text(
                        text = "Hãy thêm hồ sơ bé cưng để nhận gợi ý khẩu phần & ưu đãi sinh nhật riêng biệt!",
                        fontSize = 12.sp,
                        color = MutedText,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        lineHeight = 17.sp
                    )
                }
            }
        } else {
            petList.forEachIndexed { index, pet ->
                val isPriority = index == 0
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .shadow(if (isPriority) 6.dp else 4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                        .clip(RoundedCornerShape(24.dp))
                        .background(CardSurface)
                        .border(
                            if (isPriority) 2.dp else 1.dp,
                            if (isPriority) AdminMaroon.copy(alpha = 0.5f) else BorderDivider,
                            RoundedCornerShape(24.dp)
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isPriority) AdminMaroon else SecondarySurface)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_star),
                                        contentDescription = null,
                                        tint = if (isPriority) OnPrimaryText else SecondaryText,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isPriority) "★ Boss ưu tiên mua sắm" else "• Boss phụ",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPriority) OnPrimaryText else SecondaryText
                                    )
                                }
                            }

                            // Delete button
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(DangerBg)
                                    .clickable {
                                        if (pet.ma_Thong_Tin_Thu_Cung.isNotBlank()) {
                                            FirebaseFirestore.getInstance()
                                                .collection("Thong_Tin_Thu_Cung")
                                                .document(pet.ma_Thong_Tin_Thu_Cung)
                                                .delete()
                                                .addOnSuccessListener {
                                                    Toast.makeText(context, "Đã xóa hồ sơ ${pet.ten_thu_cung}", Toast.LENGTH_SHORT).show()
                                                }
                                                .addOnFailureListener { e ->
                                                    Toast.makeText(context, "Lỗi xóa: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                                }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_cart_add),
                                    contentDescription = "Delete",
                                    tint = DangerText,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(64.dp)) {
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
                                        contentDescription = null,
                                        tint = PrimaryCTA,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = pet.ten_thu_cung.ifBlank { "Boss cưng" },
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryText
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(SecondarySurface)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = pet.gioi_tinh_thu_cung, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SecondaryText)
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = pet.loai_thu_cung.ifBlank { "Thú cưng thuần chủng" },
                                    fontSize = 12.sp,
                                    color = MutedText
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(SecondarySurface).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                        Text(text = "📅 ${pet.tuoi_thu_cung}", fontSize = 10.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                                    }
                                    Box(modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(SecondarySurface).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                        Text(text = "⚖️ ${pet.can_nang_thu_cung} kg", fontSize = 10.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onNavigateToPetDetail() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = if (isPriority) AdminMaroon else SecondarySurface)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_eye),
                                        contentDescription = null,
                                        tint = if (isPriority) OnPrimaryText else SecondaryText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Xem chi tiết hồ sơ",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPriority) OnPrimaryText else SecondaryText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Pet Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                .clip(RoundedCornerShape(24.dp))
                .background(CardSurface)
                .border(2.dp, PrimaryCTA.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .clickable { onNavigateToAddPet() }
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(SecondarySoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryCTA
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Thêm hồ sơ Boss cưng mới",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Không giới hạn số lượng Boss. Thêm bé để nhận thêm đặc quyền sinh nhật & gợi ý hạt chuẩn size!",
                    fontSize = 11.sp,
                    color = MutedText,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "♡ Được yêu thương và phục vụ bởi Avocado PetShop",
            fontSize = 12.sp,
            color = MutedText,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}
