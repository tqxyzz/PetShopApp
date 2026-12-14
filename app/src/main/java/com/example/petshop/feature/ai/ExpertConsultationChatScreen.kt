package com.example.petshop.feature.ai

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.petshop.R
import com.example.petshop.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SupportMessage(
    val id: String = "",
    val sender: String = "bot", // "user" or "bot"
    val text: String = "",
    val timestamp: String = "",
    val timeMillis: Long = 0L,
    val type: String = "text" // "text", "product_card", "combo_card", "policy_card"
)

@Composable
fun ExpertConsultationChatScreen(
    onBack: () -> Unit,
    initialQuery: String = "",
    onNavigateToCart: () -> Unit = {},
    onNavigateToReturns: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var chatInput by remember { mutableStateOf("") }
    var messageList by remember { mutableStateOf<List<SupportMessage>>(emptyList()) }
    var isSending by remember { mutableStateOf(false) }

    val currentUser = FirebaseAuth.getInstance().currentUser
    val userId = currentUser?.uid ?: "guest_user"
    val userEmail = currentUser?.email ?: "guest@petshop.com"
    val userName = currentUser?.displayName ?: "Khách hàng Avocado"

    fun sendMessage(textToSend: String) {
        if (textToSend.isBlank()) return
        isSending = true
        val db = FirebaseFirestore.getInstance()
        val docRef = db.collection("support_chats").document(userId)

        val nowMillis = System.currentTimeMillis()
        val timeStr = SimpleDateFormat("HH:mm • dd/MM", Locale.getDefault()).format(Date(nowMillis))
        val msgId = "msg_$nowMillis"

        val newUserMsg = mapOf(
            "id" to msgId,
            "sender" to "user",
            "text" to textToSend.trim(),
            "timestamp" to timeStr,
            "timeMillis" to nowMillis,
            "type" to "text"
        )

        docRef.get().addOnSuccessListener { documentSnapshot ->
            val existingMessages = if (documentSnapshot.exists()) {
                @Suppress("UNCHECKED_CAST")
                (documentSnapshot.get("messages") as? List<Map<String, Any>>) ?: emptyList()
            } else {
                emptyList()
            }

            val updatedList = existingMessages + newUserMsg

            val conversationData = mapOf(
                "id" to userId,
                "ma_tai_khoan" to userId,
                "customerName" to userName,
                "customerEmail" to userEmail,
                "messages" to updatedList,
                "lastUpdated" to nowMillis,
                "status" to "waiting_reply"
            )

            docRef.set(conversationData)
                .addOnSuccessListener {
                    chatInput = ""
                    isSending = false

                    // Simulate expert auto-reply after 1.5s
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        val replyMillis = System.currentTimeMillis()
                        val replyTimeStr = SimpleDateFormat("HH:mm • dd/MM", Locale.getDefault()).format(Date(replyMillis))
                        val replyId = "msg_$replyMillis"

                        val newBotMsg = mapOf(
                            "id" to replyId,
                            "sender" to "bot",
                            "text" to "Cảm ơn Sen đã gửi câu hỏi: \"$textToSend\". Chuyên viên Minh Anh đã tiếp nhận và sẽ hỗ trợ chi tiết ngay cho bé yêu nhé!",
                            "timestamp" to replyTimeStr,
                            "timeMillis" to replyMillis,
                            "type" to "text"
                        )

                        docRef.get().addOnSuccessListener { currentDoc ->
                            val currentMsgs = if (currentDoc.exists()) {
                                @Suppress("UNCHECKED_CAST")
                                (currentDoc.get("messages") as? List<Map<String, Any>>) ?: emptyList()
                            } else {
                                emptyList()
                            }
                            val finalMsgs = currentMsgs + newBotMsg
                            docRef.update(
                                mapOf(
                                    "messages" to finalMsgs,
                                    "lastUpdated" to replyMillis,
                                    "status" to "active"
                                )
                            )
                        }
                    }, 1500)
                }
                .addOnFailureListener { e ->
                    isSending = false
                    Toast.makeText(context, "Lỗi gửi tin nhắn: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    LaunchedEffect(userId) {
        val db = FirebaseFirestore.getInstance()
        val docRef = db.collection("support_chats").document(userId)

        docRef.addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            if (snapshot != null && snapshot.exists()) {
                @Suppress("UNCHECKED_CAST")
                val rawMessages = (snapshot.get("messages") as? List<Map<String, Any>>) ?: emptyList()
                val list = rawMessages.map { map ->
                    SupportMessage(
                        id = map["id"]?.toString() ?: "",
                        sender = map["sender"]?.toString() ?: "bot",
                        text = map["text"]?.toString() ?: "",
                        timestamp = map["timestamp"]?.toString() ?: "",
                        timeMillis = (map["timeMillis"] as? Number)?.toLong() ?: 0L,
                        type = map["type"]?.toString() ?: "text"
                    )
                }.sortedBy { it.timeMillis }

                messageList = list

                if (list.isEmpty()) {
                    seedInitialMessages(docRef, userId, userName, userEmail, initialQuery)
                } else {
                    if (initialQuery.isNotBlank() && list.none { it.text == initialQuery }) {
                        sendMessage(initialQuery)
                    }
                }
            } else {
                seedInitialMessages(docRef, userId, userName, userEmail, initialQuery)
            }
        }
    }

    Scaffold(
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSurface)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                // Quick Question Chips Row
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(listOf("Có gói nhỏ dùng thử?", "Cách đổi trả hàng?", "Giao hỏa tốc 2H", "Tư vấn hạt cho mèo")) { chip ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(SecondarySurface)
                                .border(1.dp, BorderDivider, RoundedCornerShape(16.dp))
                                .clickable {
                                    chatInput = chip
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = chip,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = SecondaryText
                            )
                        }
                    }
                }

                // Input Bar matching the screenshot design
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(SecondarySurface)
                        .border(1.dp, BorderDivider, RoundedCornerShape(26.dp))
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CardSurface)
                            .clickable { Toast.makeText(context, "Đính kèm ảnh thành công", Toast.LENGTH_SHORT).show() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_camera),
                            contentDescription = "Attach",
                            tint = PrimaryCTA,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (chatInput.isEmpty()) {
                            Text(
                                text = "Nhập câu hỏi tư vấn cho bé...",
                                fontSize = 13.sp,
                                color = PlaceholderText
                            )
                        }
                        BasicTextField(
                            value = chatInput,
                            onValueChange = { chatInput = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = PrimaryText
                            ),
                            cursorBrush = SolidColor(PrimaryText),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(PrimaryCTA)
                            .clickable(enabled = !isSending && chatInput.isNotBlank()) {
                                sendMessage(chatInput)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "➔",
                            fontSize = 16.sp,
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
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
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

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.size(42.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(PrimaryCTA),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_person),
                                    contentDescription = null,
                                    tint = OnPrimaryText,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF22C55E))
                                    .border(2.dp, CardSurface, CircleShape)
                            )
                        }

                        Column {
                            Text(
                                text = "Chuyên viên Avocado PetShop",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SecondarySoft)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Chuyên viên",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SecondarySoftText
                                    )
                                }
                                Text(
                                    text = "Trực tuyến • Phản hồi trong 1 phút",
                                    fontSize = 11.sp,
                                    color = SuccessText,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }


            }

            // Chat Messages & Rich Cards List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                // Date separator
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(SecondarySurface)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Hôm nay, 14:20",
                                fontSize = 11.sp,
                                color = MutedText,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                items(messageList) { msg ->
                    val isUser = msg.sender == "user"
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                    ) {
                        if (!isUser && msg.text.contains("Hạt Royal Canin")) {
                            // Render Rich Product Card 1 matching screenshot
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.92f)
                                    .shadow(2.dp, RoundedCornerShape(20.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(CardSurface)
                                    .border(1.dp, BorderDivider, RoundedCornerShape(20.dp))
                                    .padding(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(SecondarySoft)
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(text = "Khuyên dùng", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SecondarySoftText)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(SuccessText))
                                            Text(text = "Còn hàng", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SuccessText)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(SecondarySurface),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_paw),
                                                contentDescription = null,
                                                tint = PrimaryCTA,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Hạt Royal Canin Mother & Babycat 2kg",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PrimaryText,
                                                lineHeight = 18.sp
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Hạt siêu nhỏ dễ ngâm mềm, tăng đề kháng",
                                                fontSize = 11.sp,
                                                color = MutedText
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(text = "315.000đ", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = DangerText)
                                            Text(text = "350.000đ", fontSize = 11.sp, color = MutedText, textDecoration = TextDecoration.LineThrough)
                                        }

                                        Button(
                                            onClick = { Toast.makeText(context, "Đã thêm Royal Canin vào giỏ", Toast.LENGTH_SHORT).show() },
                                            modifier = Modifier.height(38.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                                            contentPadding = PaddingValues(horizontal = 14.dp)
                                        ) {
                                            Text(text = "🛒 Thêm vào giỏ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OnPrimaryText)
                                        }
                                    }
                                }
                            }
                        } else if (!isUser && msg.text.contains("Súp thưởng Ciao Churu")) {
                            // Render Rich Product Card 2 matching screenshot
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.92f)
                                    .shadow(2.dp, RoundedCornerShape(20.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(CardSurface)
                                    .border(1.dp, BorderDivider, RoundedCornerShape(20.dp))
                                    .padding(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(SecondarySoft)
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(text = "Tặng 2 thanh", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SecondarySoftText)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(SuccessText))
                                            Text(text = "Còn hàng", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SuccessText)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(SecondarySurface),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_paw),
                                                contentDescription = null,
                                                tint = PrimaryCTA,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Súp thưởng Ciao Churu Hộp 40 thanh",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PrimaryText,
                                                lineHeight = 18.sp
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Bổ sung nước, hỗ trợ tiêu hóa & gắn kết",
                                                fontSize = 11.sp,
                                                color = MutedText
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "260.000đ", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = DangerText)

                                        Button(
                                            onClick = { Toast.makeText(context, "Đã thêm Ciao Churu vào giỏ", Toast.LENGTH_SHORT).show() },
                                            modifier = Modifier.height(38.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                                            contentPadding = PaddingValues(horizontal = 14.dp)
                                        ) {
                                            Text(text = "🛒 Thêm vào giỏ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OnPrimaryText)
                                        }
                                    }
                                }
                            }
                        } else if (!isUser && msg.text.contains("Combo")) {
                            // Render Combo Card matching screenshot
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.92f)
                                    .shadow(2.dp, RoundedCornerShape(20.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(CardSurface)
                                    .border(1.dp, BorderDivider, RoundedCornerShape(20.dp))
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = "Combo Tiết Kiệm Mèo Con", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(text = "Giảm thêm 30.000đ khi chọn cả 2 món", fontSize = 11.sp, color = SecondaryText)
                                    }
                                    Button(
                                        onClick = { Toast.makeText(context, "Đã áp dụng Combo", Toast.LENGTH_SHORT).show() },
                                        modifier = Modifier.height(36.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDivider)
                                    ) {
                                        Text(text = "Chọn Combo", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                                    }
                                }
                            }
                        } else if (!isUser && msg.text.contains("đổi trả")) {
                            // Render Return Policy Card matching screenshot
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.92f)
                                    .shadow(2.dp, RoundedCornerShape(20.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(CardSurface)
                                    .border(1.dp, BorderDivider, RoundedCornerShape(20.dp))
                                    .padding(16.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "📦 Hướng dẫn đổi trả & Hỗ trợ", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(SecondarySoft)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = "7 ngày", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SecondarySoftText)
                                        }
                                    }

                                    Text(
                                        text = "• Đổi trả miễn phí trong 7 ngày: Áp dụng cho sản phẩm còn nguyên tem mác, chưa khui bao bì hoặc lỗi từ nhà sản xuất.\n• Kiểm tra hàng khi nhận: Giao hỏa tốc 2 giờ nội thành, Sen kiểm tra đúng loại hạt và hạn sử dụng trước khi thanh toán.\n• Tư vấn chọn lại sản phẩm phù hợp: Hỗ trợ đổi sang gói nhỏ dùng thử hoặc dòng hạt/pate khác hợp khẩu vị hơn.",
                                        fontSize = 11.sp,
                                        color = SecondaryText,
                                        lineHeight = 16.sp
                                    )

                                    Button(
                                        onClick = { onNavigateToReturns() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(40.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDivider)
                                    ) {
                                        Text(text = "✉ Yêu cầu đổi trả đơn hàng", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                                    }
                                }
                            }
                        } else {
                            // Standard message bubble
                            Text(
                                text = msg.timestamp,
                                fontSize = 10.sp,
                                color = MutedText,
                                modifier = Modifier.padding(bottom = 4.dp, start = 4.dp, end = 4.dp)
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .shadow(if (isUser) 0.dp else 2.dp, RoundedCornerShape(20.dp), ambientColor = BorderDivider, spotColor = BorderDivider)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isUser) PrimaryCTA else CardSurface)
                                    .border(
                                        if (isUser) 0.dp else 1.dp,
                                        if (isUser) Color.Transparent else BorderDivider,
                                        RoundedCornerShape(20.dp)
                                    )
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    fontSize = 14.sp,
                                    color = if (isUser) OnPrimaryText else PrimaryText,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun seedInitialMessages(
    docRef: com.google.firebase.firestore.DocumentReference,
    userId: String,
    userName: String,
    userEmail: String,
    initialQuery: String
) {
    val welcomeMillis = System.currentTimeMillis()
    val timeStr = SimpleDateFormat("HH:mm • dd/MM", Locale.getDefault()).format(Date(welcomeMillis))

    val msg1 = mapOf(
        "id" to "msg_1",
        "sender" to "bot",
        "text" to "Chào Sen! Minh Anh đã xem hồ sơ của bé Miu (4 tháng, 2.1kg). Hôm nay Sen muốn tìm hạt dinh dưỡng hay cần tư vấn thêm về khẩu phần ăn cho bé ạ?",
        "timestamp" to timeStr,
        "timeMillis" to welcomeMillis - 10000,
        "type" to "text"
    )

    val msg2 = mapOf(
        "id" to "msg_2",
        "sender" to "user",
        "text" to "Mình muốn tìm loại hạt mềm dễ tiêu hóa cho Miu, kèm thêm ít súp thưởng để tập cho bé ăn ngoan hơn nhé.",
        "timestamp" to timeStr,
        "timeMillis" to welcomeMillis - 8000,
        "type" to "text"
    )

    val msg3 = mapOf(
        "id" to "msg_3",
        "sender" to "bot",
        "text" to "Với bé Miu 4 tháng tuổi, hệ tiêu hóa còn nhạy cảm nên Sen ưu tiên 2 sản phẩm chuyên biệt này nhé. Hạt dễ ngâm mềm và súp thưởng rất kích thích vị giác:\n\nHạt Royal Canin Mother & Babycat 2kg\n\nSúp thưởng Ciao Churu Hộp 40 thanh\n\nCombo Tiết Kiệm Mèo Con",
        "timestamp" to timeStr,
        "timeMillis" to welcomeMillis - 6000,
        "type" to "text"
    )

    val msg4 = mapOf(
        "id" to "msg_4",
        "sender" to "user",
        "text" to "Nếu mình đặt nhầm size túi hạt hoặc muốn đổi sang dòng khác thì shop có hỗ trợ đổi trả như thế nào ạ?",
        "timestamp" to timeStr,
        "timeMillis" to welcomeMillis - 4000,
        "type" to "text"
    )

    val msg5 = mapOf(
        "id" to "msg_5",
        "sender" to "bot",
        "text" to "Dạ có ạ! Avocado PetShop hỗ trợ đổi trả rất linh hoạt để Sen yên tâm chọn đúng sản phẩm phù hợp cho bé:\n\n📦 Hướng dẫn đổi trả & Hỗ trợ",
        "timestamp" to timeStr,
        "timeMillis" to welcomeMillis - 2000,
        "type" to "text"
    )

    val initialList = listOf(msg1, msg2, msg3, msg4, msg5)

    docRef.set(
        mapOf(
            "id" to userId,
            "ma_tai_khoan" to userId,
            "customerName" to userName,
            "customerEmail" to userEmail,
            "messages" to initialList,
            "lastUpdated" to welcomeMillis,
            "status" to "active"
        )
    ).addOnSuccessListener {
        if (initialQuery.isNotBlank()) {
            // Send query
        }
    }
}
