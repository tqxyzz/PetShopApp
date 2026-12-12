package com.example.petshop.feature.ai

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
    val ma_tai_khoan: String = "",
    val sender: String = "bot", // "user" or "bot"
    val text: String = "",
    val timestamp: String = "",
    val timeMillis: Long = 0L,
    val type: String = "text"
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
    val listState = rememberLazyListState()

    val currentUser = FirebaseAuth.getInstance().currentUser
    val userId = currentUser?.uid ?: "guest_user"

    fun sendMessage(textToSend: String) {
        if (textToSend.isBlank()) return
        isSending = true
        val db = FirebaseFirestore.getInstance()
        val msgId = db.collection("support_chats").document().id
        val nowMillis = System.currentTimeMillis()
        val timeStr = SimpleDateFormat("HH:mm • dd/MM", Locale.getDefault()).format(Date(nowMillis))

        val userMsg = SupportMessage(
            id = msgId,
            ma_tai_khoan = userId,
            sender = "user",
            text = textToSend.trim(),
            timestamp = timeStr,
            timeMillis = nowMillis
        )

        db.collection("support_chats").document(msgId).set(userMsg)
            .addOnSuccessListener {
                chatInput = ""
                isSending = false
                // Simulate expert auto-reply after 1.5s
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    val replyId = db.collection("support_chats").document().id
                    val replyMillis = System.currentTimeMillis()
                    val replyTimeStr = SimpleDateFormat("HH:mm • dd/MM", Locale.getDefault()).format(Date(replyMillis))
                    val botReply = SupportMessage(
                        id = replyId,
                        ma_tai_khoan = userId,
                        sender = "bot",
                        text = "Cảm ơn Sen đã gửi câu hỏi: \"$textToSend\". Chuyên viên Minh Anh đã ghi nhận và sẽ phản hồi chi tiết ngay cho bạn nhé!",
                        timestamp = replyTimeStr,
                        timeMillis = replyMillis
                    )
                    db.collection("support_chats").document(replyId).set(botReply)
                }, 1500)
            }
            .addOnFailureListener { e ->
                isSending = false
                Toast.makeText(context, "Lỗi gửi tin nhắn lên Firebase: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
    }

    LaunchedEffect(userId) {
        val db = FirebaseFirestore.getInstance()
        val chatRef = db.collection("support_chats")
            .whereEqualTo("ma_tai_khoan", userId)

        chatRef.addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            if (snapshot != null) {
                val list = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(SupportMessage::class.java)
                }.sortedBy { it.timeMillis }

                if (list.isEmpty()) {
                    val welcomeId = db.collection("support_chats").document().id
                    val welcomeMsg = SupportMessage(
                        id = welcomeId,
                        ma_tai_khoan = userId,
                        sender = "bot",
                        text = "Chào Sen! Chuyên viên Minh Anh đã sẵn sàng hỗ trợ tư vấn dinh dưỡng và đơn hàng cho bé Miu. Sen cần giúp gì ạ?",
                        timestamp = SimpleDateFormat("HH:mm • dd/MM", Locale.getDefault()).format(Date()),
                        timeMillis = System.currentTimeMillis()
                    )
                    db.collection("support_chats").document(welcomeId).set(welcomeMsg).addOnSuccessListener {
                        if (initialQuery.isNotBlank()) {
                            sendMessage(initialQuery)
                        }
                    }
                } else {
                    messageList = list
                    if (initialQuery.isNotBlank() && list.none { it.text == initialQuery }) {
                        sendMessage(initialQuery)
                    }
                }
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Có gói nhỏ dùng thử?", "Cách đổi trả hàng?", "Giao hỏa tốc...").forEach { chip ->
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

                // Input Bar with working send button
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
                            text = "➤",
                            fontSize = 15.sp,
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Minh Anh",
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
                                        text = "Chuyên viên",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SecondarySoftText
                                    )
                                }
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

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(CardSurface)
                        .border(1.dp, BorderDivider, CircleShape)
                        .clickable { onNavigateToCart() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_shopping_bag),
                        contentDescription = "Cart",
                        tint = PrimaryText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Chat Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(messageList) { msg ->
                    val isUser = msg.sender == "user"
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                    ) {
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
