package com.example.petshop.feature.profile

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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.petshop.R
import com.example.petshop.data.model.PetModel
import com.example.petshop.ui.components.HomeTab
import com.example.petshop.ui.components.PetShopBottomNavBar
import com.example.petshop.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun CaNhanScreen(
    onNavigateToEditProfile: () -> Unit,
    onNavigateToAddressBook: () -> Unit,
    onNavigateToChangePassword: () -> Unit,
    onNavigateToPetDetail: () -> Unit,
    onNavigateToPetList: () -> Unit,
    onNavigateToMembership: () -> Unit,
    onNavigateToPetPoints: () -> Unit,
    onNavigateToHelpCenter: () -> Unit,
    onNavigateToNotificationSettings: () -> Unit,
    onNavigateToLanguageAppearance: () -> Unit,
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToPaymentMethods: () -> Unit = {},
    onNavigateToHome: () -> Unit,
    onNavigateToCategory: () -> Unit,
    onNavigateToAssistant: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToLogin: () -> Unit = {},
    onNavigateToRegister: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf<HomeTab>(HomeTab.Profile) }
    var currentUser by remember { mutableStateOf(FirebaseAuth.getInstance().currentUser) }
    var userName by remember { mutableStateOf("") }
    var userEmail by remember { mutableStateOf("") }
    var userPhone by remember { mutableStateOf("") }
    var userPets by remember { mutableStateOf<List<PetModel>>(emptyList()) }

    LaunchedEffect(currentUser) {
        val uid = currentUser?.uid ?: ""
        if (currentUser != null) {
            userEmail = currentUser?.email ?: ""
            userName = currentUser?.displayName ?: "Thành viên Avocado"
            if (uid.isNotBlank()) {
                FirebaseFirestore.getInstance().collection("accounts").document(uid).get()
                    .addOnSuccessListener { doc ->
                        if (doc.exists()) {
                            val name = doc.getString("ten_tai_khoan")
                            val phone = doc.getString("so_dien_thoai")
                            val email = doc.getString("email")
                            if (!name.isNullOrBlank()) userName = name
                            if (!phone.isNullOrBlank()) userPhone = phone
                            if (!email.isNullOrBlank()) userEmail = email
                        }
                    }
            }
        }

        if (uid.isNotBlank()) {
            FirebaseFirestore.getInstance().collection("Thong_Tin_Thu_Cung")
                .whereEqualTo("ma_tai_khoan", uid)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
                        userPets = snapshot.documents.mapNotNull { doc ->
                            doc.toObject(PetModel::class.java)
                        }
                    }
                }
        }
    }

    val isGuest = currentUser == null

    Scaffold(
        bottomBar = {
            PetShopBottomNavBar(
                selectedTab = selectedTab,
                onTabSelected = { tab ->
                    selectedTab = tab
                    when (tab) {
                        is HomeTab.Home -> onNavigateToHome()
                        is HomeTab.Category -> onNavigateToCategory()
                        is HomeTab.Assistant -> onNavigateToAssistant()
                        else -> {}
                    }
                }
            )
        },
        containerColor = GlobalBackground
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Top Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SecondarySoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_paw),
                            contentDescription = null,
                            tint = PrimaryCTA,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Cá Nhân",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                        Text(
                            text = "Avocado PetShop",
                            fontSize = 11.sp,
                            color = MutedText
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(CardSurface)
                            .border(1.dp, BorderDivider, CircleShape)
                            .clickable { onNavigateToNotifications() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_bell),
                            contentDescription = "Notifications",
                            tint = PrimaryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(CardSurface)
                            .border(1.dp, BorderDivider, CircleShape)
                            .clickable {
                                if (isGuest) onNavigateToLogin() else onNavigateToEditProfile()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_person),
                            contentDescription = "Profile",
                            tint = PrimaryCTA,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 2. User Info Card (Dynamic: Guest Mode vs Authenticated Mode)
            if (isGuest) {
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
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(modifier = Modifier.size(72.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(SecondarySurface)
                                    .border(2.dp, PrimaryCTA, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_person),
                                    contentDescription = null,
                                    tint = PrimaryCTA,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(CardSurface)
                                    .border(1.dp, BorderDivider, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_lock),
                                    contentDescription = null,
                                    tint = MutedText,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Chào mừng bạn đến với Avocado!",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Text(
                                text = "Đăng nhập hoặc tạo tài khoản để trải nghiệm đầy đủ dịch vụ chăm sóc thú cưng.",
                                fontSize = 12.sp,
                                color = MutedText,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                lineHeight = 16.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onNavigateToLogin() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                            ) {
                                Text(
                                    text = "→ Đăng nhập",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnPrimaryText
                                )
                            }

                            Button(
                                onClick = { onNavigateToRegister() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderDivider)
                            ) {
                                Text(
                                    text = "+ Đăng ký",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SecondaryText
                                )
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                        .clip(RoundedCornerShape(24.dp))
                        .background(CardSurface)
                        .border(1.dp, BorderDivider, RoundedCornerShape(24.dp))
                        .clickable { onNavigateToMembership() }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(72.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(SecondarySurface)
                                    .border(2.dp, PrimaryCTA, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_person),
                                    contentDescription = null,
                                    tint = PrimaryCTA,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(PrimaryCTA)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "VIP",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnPrimaryText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = userName.ifBlank { "Thành viên Avocado" },
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SecondarySoft)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_paw),
                                        contentDescription = null,
                                        tint = SecondarySoftText,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Sen Chu Đáo",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SecondarySoftText
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "📞 ${if (userPhone.isNotBlank()) userPhone else "Chưa cập nhật SĐT"}",
                                fontSize = 12.sp,
                                color = SecondaryText
                            )
                            Text(
                                text = "✉️ ${if (userEmail.isNotBlank()) userEmail else "Chưa cập nhật email"}",
                                fontSize = 12.sp,
                                color = MutedText
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(SecondarySurface)
                                .clickable { onNavigateToEditProfile() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_camera),
                                contentDescription = "Edit",
                                tint = PrimaryCTA,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // 3. Đặc quyền hội viên
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderDivider, RoundedCornerShape(24.dp))
                    .clickable { onNavigateToMembership() }
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_star),
                            contentDescription = null,
                            tint = PrimaryCTA,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Đặc quyền hội viên",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SecondarySoft)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (isGuest) "Miễn phí tham gia" else "Hạng Vàng",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SecondarySoftText
                        )
                    }
                }

                val perks = listOf(
                    Triple("Tích lũy Pet Points", "Đổi quà phụ kiện & voucher giảm tới 30% giá trị đơn hàng.", R.drawable.ic_piggy),
                    Triple("Nhận Voucher ưu đãi", "Nhận ngay mã giảm giá chào mừng & quà sinh nhật riêng của Boss.", R.drawable.ic_ticket),
                    Triple("Lưu sản phẩm yêu thích", "Theo dõi hạt, cát vệ sinh và thông báo khi có Flash Sale sốc.", R.drawable.ic_heart)
                )

                perks.forEach { (title, desc, iconRes) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SecondarySurface)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(CardSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = iconRes),
                                contentDescription = null,
                                tint = PrimaryCTA,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = desc,
                                fontSize = 11.sp,
                                color = MutedText,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }

            // 4. My Orders Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderDivider, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_shopping_bag),
                            contentDescription = null,
                            tint = PrimaryCTA,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Đơn hàng của tôi",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                    }

                    Text(
                        text = "Xem tất cả >",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryCTA,
                        modifier = Modifier.clickable {
                            if (isGuest) onNavigateToLogin()
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    val orderStatuses = listOf(
                        Triple("Chờ duyệt", R.drawable.ic_ticket, if (isGuest) null else "1"),
                        Triple("Chuẩn bị", R.drawable.ic_store, if (isGuest) null else "2"),
                        Triple("Đang giao", R.drawable.ic_truck, if (isGuest) null else "1"),
                        Triple("Đánh giá", R.drawable.ic_star, if (isGuest) null else "4"),
                        Triple("Trả hàng", R.drawable.ic_cart_add, null)
                    )

                    orderStatuses.forEach { (title, iconRes, badge) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                if (isGuest) onNavigateToLogin()
                            }
                        ) {
                            Box(modifier = Modifier.size(42.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(SecondarySurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = iconRes),
                                        contentDescription = title,
                                        tint = PrimaryCTA,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                if (badge != null) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(DangerText),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = badge,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = OnPrimaryText
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                color = SecondaryText
                            )
                        }
                    }
                }

                if (isGuest) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SecondarySurface)
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ℹ️ Đăng nhập để theo dõi và cập nhật tiến trình đơn hàng của bạn.",
                            fontSize = 11.sp,
                            color = SecondaryText,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // 5. My Pets Section ("Boss cưng của tôi") - Dynamic based on Firestore userPets
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderDivider, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_paw),
                            contentDescription = null,
                            tint = PrimaryCTA,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Boss cưng của tôi",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SecondarySoft)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${userPets.size} bé",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SecondarySoftText
                            )
                        }
                    }

                    Text(
                        text = "Quản lý >",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryCTA,
                        modifier = Modifier.clickable {
                            if (isGuest) onNavigateToLogin() else onNavigateToPetList()
                        }
                    )
                }

                if (userPets.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(SecondarySurface)
                            .border(1.dp, BorderDivider, RoundedCornerShape(16.dp))
                            .clickable {
                                if (isGuest) onNavigateToLogin() else onNavigateToPetList()
                            }
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_paw),
                                contentDescription = null,
                                tint = MutedText,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Chưa có hồ sơ Boss cưng nào",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText
                            )
                            Text(
                                text = "Thêm ngay hồ sơ bé cưng để nhận gợi ý khẩu phần & ưu đãi sinh nhật!",
                                fontSize = 11.sp,
                                color = MutedText,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    userPets.forEach { pet ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(SecondarySurface)
                                .border(1.dp, BorderDivider, RoundedCornerShape(16.dp))
                                .clickable {
                                    if (isGuest) onNavigateToLogin() else onNavigateToPetDetail()
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(CardSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_paw),
                                    contentDescription = null,
                                    tint = PrimaryCTA,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = pet.ten_thu_cung.ifBlank { "Boss cưng" },
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryText
                                    )
                                    Text(
                                        text = pet.loai_thu_cung,
                                        fontSize = 12.sp,
                                        color = MutedText
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${pet.tuoi_thu_cung} • ${pet.can_nang_thu_cung} kg",
                                    fontSize = 12.sp,
                                    color = SecondaryText
                                )
                            }
                            Text(
                                text = "›",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MutedText
                            )
                        }
                    }
                }

                // Add New Pet Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SecondarySurface)
                        .border(1.dp, BorderDivider, RoundedCornerShape(16.dp))
                        .clickable {
                            if (isGuest) onNavigateToLogin() else onNavigateToPetList()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_paw),
                            contentDescription = null,
                            tint = PrimaryCTA,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "+ Thêm hồ sơ Boss cưng mới",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryCTA
                        )
                    }
                }
            }

            // 6. Settings & Utilities Section ("Cài đặt & Tiện ích")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .shadow(4.dp, RoundedCornerShape(24.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderDivider, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Cài đặt & Tiện ích",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                val settingsItems = listOf(
                    Triple("Sổ địa chỉ nhận hàng", if (isGuest) "Yêu cầu đăng nhập" else "Địa chỉ nhận hàng (Nhà riêng & Cơ quan)", R.drawable.ic_truck),
                    Triple("Đổi mật khẩu & Bảo mật", if (isGuest) "Yêu cầu đăng nhập" else "Bảo mật vân tay & Mã PIN thanh toán", R.drawable.ic_lock),
                    Triple("Phương thức thanh toán", if (isGuest) "Yêu cầu đăng nhập" else "Ví MoMo, VietQR, Thẻ Visa", R.drawable.ic_wallet),
                    Triple("Thông báo & Ngôn ngữ", "Tiếng Việt • Bật chuông báo khuyến mãi", R.drawable.ic_bell),
                    Triple("Trung tâm trợ giúp", "Hotline 1900 8888 & Chat tư vấn viên", R.drawable.ic_headset)
                )

                settingsItems.forEachIndexed { index, (title, subtitle, iconRes) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                if (isGuest && (index == 0 || index == 1 || index == 2)) {
                                    onNavigateToLogin()
                                    return@clickable
                                }
                                if (index == 0) {
                                    onNavigateToAddressBook()
                                } else if (index == 1) {
                                    onNavigateToChangePassword()
                                } else if (index == 2) {
                                    onNavigateToPaymentMethods()
                                } else if (index == 3) {
                                    onNavigateToLanguageAppearance()
                                } else if (index == 4) {
                                    onNavigateToHelpCenter()
                                }
                            }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SecondarySurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = iconRes),
                                contentDescription = title,
                                tint = PrimaryCTA,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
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
                                color = if (isGuest && (index == 0 || index == 1 || index == 2)) DangerText else MutedText,
                                fontWeight = if (isGuest && (index == 0 || index == 1 || index == 2)) FontWeight.Bold else FontWeight.Normal
                            )
                        }

                        Text(
                            text = "›",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MutedText
                        )
                    }
                }
            }

            // 7. Logout Button (Only show when authenticated)
            if (!isGuest) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(52.dp)
                        .shadow(2.dp, RoundedCornerShape(16.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardSurface)
                        .border(1.dp, BorderDivider, RoundedCornerShape(16.dp))
                        .clickable {
                            FirebaseAuth.getInstance().signOut()
                            currentUser = null
                            onLogout()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_truck),
                            contentDescription = "Logout",
                            tint = DangerText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Đăng xuất tài khoản",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DangerText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Footer version
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🐾 Avocado PetCare Platform 🐾",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MutedText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Phiên bản Avocado PetShop v2.4.0 (2025) • Dành riêng cho thú cưng",
                    fontSize = 10.sp,
                    color = MutedText,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}
