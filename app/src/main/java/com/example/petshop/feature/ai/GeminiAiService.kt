package com.example.petshop.feature.ai

import android.util.Log
import com.example.petshop.BuildConfig
import com.example.petshop.data.model.ChatMessage
import com.example.petshop.data.model.Product
import com.example.petshop.data.model.RecommendedProduct
import com.example.petshop.data.model.sampleProducts
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object GeminiAiService {

    private const val LOG_TAG = "GeminiAI"
    private var cachedProducts: List<Product> = emptyList()
    private var cachedModelName: String? = null

    /**
     * Tải danh sách sản phẩm cửa hàng từ Firestore
     */
    suspend fun fetchStoreProducts(): List<Product> = withContext(Dispatchers.IO) {
        if (cachedProducts.isNotEmpty()) {
            return@withContext cachedProducts
        }

        try {
            val db = FirebaseFirestore.getInstance()
            val snapshot = db.collection("products").get().result
            val list = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(Product::class.java)?.copy(id = doc.id)
            } ?: emptyList()

            if (list.isNotEmpty()) {
                cachedProducts = list
                return@withContext list
            }
        } catch (e: Exception) {
            Log.e(LOG_TAG, "Lỗi đọc danh sách sản phẩm từ Firestore", e)
        }

        cachedProducts = sampleProducts
        return@withContext sampleProducts
    }

    /**
     * Gửi tin nhắn đến Gemini API (Thử model chính -> tự động thử các model văn bản khả dụng -> Local Fallback)
     */
    suspend fun sendMessage(userQuery: String): ChatMessage = withContext(Dispatchers.IO) {
        val currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val products = fetchStoreProducts()
        val apiKey = BuildConfig.GEMINI_API_KEY.trim().removeSurrounding("\"").trim()

        if (apiKey.isBlank()) {
            Log.w(LOG_TAG, "GEMINI_API_KEY rỗng trong local.properties")
            return@withContext generateLocalFallbackResponse(
                userQuery,
                products,
                currentTime,
                "API Key rỗng trong local.properties"
            )
        }

        val systemContext = buildSystemContext(products)
        val fullPrompt = "$systemContext\n\nNgười dùng hỏi: $userQuery"

        val errorLogs = mutableListOf<String>()

        // 1. Thử cachedModelName nếu đã từng gọi thành công trước đó, mặc định dùng gemini-3.8-flash
        val primaryModel = cachedModelName ?: "gemini-3.8-flash"
        var activeModel = primaryModel

        var result = executeGeminiRequest(activeModel, apiKey, fullPrompt)

        if (result.isFailure) {
            val err = result.exceptionOrNull()?.message ?: "Lỗi HTTP"
            errorLogs.add("$activeModel: $err")
            Log.w(LOG_TAG, "Model $activeModel thất bại: $err")

            if (cachedModelName != null) {
                cachedModelName = null // Xóa cache nếu model lưu tạm bị lỗi
            }
        }

        // 2. Nếu model chính thất bại, gọi List Models API để tự động phát hiện danh sách model chat văn bản hợp lệ
        if (result.isFailure) {
            Log.w(LOG_TAG, "Đang tự động dò tìm các model văn bản khả dụng qua List Models API...")
            val candidateModels = discoverAvailableModel(apiKey)

            for (cand in candidateModels) {
                if (cand == primaryModel) continue // Bỏ qua model đã thử bị lỗi

                Log.i(LOG_TAG, "Đang thử model dự phòng: $cand...")
                activeModel = cand
                val candResult = executeGeminiRequest(cand, apiKey, fullPrompt)

                if (candResult.isSuccess) {
                    result = candResult
                    cachedModelName = cand // CHỈ GÁN CACHE KHI GỌI THÀNH CÔNG HTTP 200
                    Log.i(LOG_TAG, "Model $cand phản hồi thành công (HTTP 200)! Đã lưu cache.")
                    break
                } else {
                    val candErr = candResult.exceptionOrNull()?.message ?: "Lỗi HTTP"
                    errorLogs.add("$cand: $candErr")
                    Log.w(LOG_TAG, "Model dự phòng $cand thất bại: $candErr")
                }
            }
        } else {
            cachedModelName = activeModel // Gán cache khi primaryModel thành công
        }

        if (result.isSuccess) {
            val replyText = result.getOrNull().orEmpty()
            if (replyText.isNotBlank()) {
                val recommendations = matchRecommendedProducts("$userQuery $replyText", products)
                return@withContext ChatMessage(
                    id = "msg_${System.currentTimeMillis()}",
                    sender = "bot",
                    text = replyText,
                    timestamp = currentTime,
                    recommendedProducts = recommendations.ifEmpty { null },
                    footerNote = "< Gợi ý tự động từ Gemini AI ($activeModel)",
                    isFromGemini = true
                )
            }
        }

        val finalDiag = errorLogs.joinToString(" | ").ifBlank { result.exceptionOrNull()?.message ?: "Lỗi kết nối Gemini API" }
        Log.e(LOG_TAG, "Tất cả model Gemini API đều thất bại: $finalDiag")

        return@withContext generateLocalFallbackResponse(userQuery, products, currentTime, finalDiag)
    }

    private fun executeGeminiRequest(
        modelName: String,
        apiKey: String,
        fullPrompt: String
    ): Result<String> {
        val cleanModel = modelName.removePrefix("models/")
        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$cleanModel:generateContent?key=$apiKey"

        try {
            val jsonPayload = JSONObject().apply {
                val contents = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        put("role", "user")
                        val parts = JSONArray().apply {
                            put(JSONObject().apply { put("text", fullPrompt) })
                        }
                        put("parts", parts)
                    }
                    put(contentObj)
                }
                put("contents", contents)
            }

            val url = URL(endpoint)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connectTimeout = 30000 // Tăng thời gian chờ kết nối lên 30 giây
                readTimeout = 60000    // Tăng thời gian chờ đọc phản hồi lên 60 giây
                doOutput = true
            }

            OutputStreamWriter(conn.outputStream, "UTF-8").use { os ->
                os.write(jsonPayload.toString())
                os.flush()
            }

            val responseCode = conn.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val responseString = BufferedReader(InputStreamReader(conn.inputStream, "UTF-8")).use {
                    it.readText()
                }
                val replyText = parseGeminiResponse(responseString)
                if (replyText.isNotBlank()) {
                    return Result.success(replyText)
                }
            } else {
                val rawErrorBody = try {
                    conn.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
                } catch (ex: Exception) {
                    ""
                }

                var parsedMessage = rawErrorBody
                try {
                    if (rawErrorBody.isNotBlank()) {
                        val errJson = JSONObject(rawErrorBody).optJSONObject("error")
                        val msg = errJson?.optString("message")
                        if (!msg.isNullOrBlank()) {
                            parsedMessage = msg
                        }
                    }
                } catch (ex: Exception) {
                    // Keep rawErrorBody
                }

                val errLog = "HTTP $responseCode [$cleanModel]: $parsedMessage"
                Log.e(LOG_TAG, errLog)
                return Result.failure(Exception("HTTP $responseCode ($cleanModel): $parsedMessage"))
            }
        } catch (e: Exception) {
            Log.e(LOG_TAG, "Lỗi kết nối Gemini API [$cleanModel]: ${e.localizedMessage}", e)
            return Result.failure(e)
        }
        return Result.failure(Exception("Phản hồi rỗng từ $cleanModel"))
    }

    private fun discoverAvailableModel(apiKey: String): List<String> {
        val resultList = mutableListOf<String>()
        try {
            val listUrl = "https://generativelanguage.googleapis.com/v1beta/models?key=$apiKey"
            val conn = (URL(listUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15000
                readTimeout = 30000
            }

            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_OK) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val modelsArray = json.optJSONArray("models")
                if (modelsArray != null) {
                    // Danh sách từ khóa bị loại trừ hoàn toàn (không phải model chat văn bản)
                    val excludedKeywords = listOf(
                        "tts", "audio", "image", "imagen", "veo", "embedding",
                        "aqa", "live", "native", "vision", "robotics", "computer"
                    )

                    for (i in 0 until modelsArray.length()) {
                        val mObj = modelsArray.optJSONObject(i) ?: continue
                        val rawName = mObj.optString("name", "")
                        val methods = mObj.optJSONArray("supportedGenerationMethods")

                        var supportsGenerate = false
                        if (methods != null) {
                            for (j in 0 until methods.length()) {
                                if (methods.optString(j) == "generateContent") {
                                    supportsGenerate = true
                                    break
                                }
                            }
                        }

                        if (supportsGenerate && rawName.isNotBlank()) {
                            val cleanName = rawName.removePrefix("models/")
                            val lowerCleanName = cleanName.lowercase(Locale.getDefault())

                            var isExcluded = false
                            for (kw in excludedKeywords) {
                                if (lowerCleanName.contains(kw)) {
                                    isExcluded = true
                                    break
                                }
                            }

                            if (!isExcluded) {
                                resultList.add(cleanName)
                            }
                        }
                    }
                }
            } else {
                val errBody = try {
                    conn.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
                } catch (e: Exception) {
                    ""
                }
                Log.e(LOG_TAG, "List Models API trả về mã HTTP $code: $errBody")
            }
        } catch (e: Exception) {
            Log.e(LOG_TAG, "Lỗi gọi List Models API: ${e.localizedMessage}", e)
        }

        // Ưu tiên các model có chữ "flash"
        return resultList.sortedWith(Comparator { m1, m2 ->
            val m1Flash = m1.contains("flash", ignoreCase = true)
            val m2Flash = m2.contains("flash", ignoreCase = true)
            if (m1Flash && !m2Flash) -1
            else if (!m1Flash && m2Flash) 1
            else m1.compareTo(m2)
        })
    }

    private fun buildSystemContext(products: List<Product>): String {
        val sb = StringBuilder()
        sb.append("Bạn là Avocado PetBot - Trợ lý AI tư vấn dinh dưỡng và đồ dùng thú cưng thân thiện của Avocado PetShop.\n")
        sb.append("Dưới đây là danh sách các sản phẩm đang có sẵn tại cửa hàng:\n")

        products.take(10).forEachIndexed { index, p ->
            sb.append("${index + 1}. [${p.title}] - Thương hiệu: ${p.brand} | Giá: ${p.currentPrice}")
            p.oldPrice?.let { sb.append(" (Giá cũ: $it)") }
            p.discountPercent?.let { sb.append(" (Giảm $it)") }
            sb.append(" | Loại thú cưng: ${if (p.petType == "dog") "Chó" else "Mèo"}")
            p.badge?.let { sb.append(" | Đặc điểm: $it") }
            sb.append("\n")
        }

        sb.append("\nYêu cầu:\n")
        sb.append("- Trả lời thân thiện bằng tiếng Việt thuần túy, xưng 'mình' và gọi 'bạn' hoặc 'Sen'.\n")
        sb.append("- Trả lời tư vấn ngắn gọn, hữu ích và súc tích (khoảng 2 đến 4 câu).\n")
        sb.append("- TUYỆT ĐỐI KHÔNG dùng định dạng Markdown như dấu sao (** hoặc *), không dùng danh sách gạch đầu dòng.\n")
        sb.append("- Ưu tiên tiến cử đúng các sản phẩm có trong danh sách cửa hàng ở trên nếu phù hợp với nhu cầu của người dùng.\n")

        return sb.toString()
    }

    private fun parseGeminiResponse(jsonString: String): String {
        try {
            val jsonObject = JSONObject(jsonString)
            val candidates = jsonObject.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val candidate = candidates.getJSONObject(0)
                val content = candidate.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                if (parts != null && parts.length() > 0) {
                    val rawText = parts.getJSONObject(0).optString("text", "")
                    return cleanMarkdownFormatting(rawText)
                }
            }
        } catch (e: Exception) {
            Log.e(LOG_TAG, "Lỗi parse JSON phản hồi từ Gemini", e)
        }
        return ""
    }

    private fun cleanMarkdownFormatting(text: String): String {
        return text.replace("**", "")
            .replace("*", "")
            .replace("### ", "")
            .replace("## ", "")
            .replace("# ", "")
            .trim()
    }

    private fun generateLocalFallbackResponse(
        query: String,
        products: List<Product>,
        timestamp: String,
        diagnosticCode: String
    ): ChatMessage {
        val lowerQuery = query.lowercase(Locale.getDefault())

        val (responseText, matchedProds) = when {
            lowerQuery.contains("hạt") || lowerQuery.contains("lông") || lowerQuery.contains("đạm") || lowerQuery.contains("mượt") -> {
                "Dạ ở giai đoạn này bé đang cần nguồn hạt giàu Omega-3, Omega-6 và tỷ lệ đạm dễ tiêu hóa (>36%) giúp phát triển khung xương và hỗ trợ mượt lông. Dưới đây là các dòng hạt phù hợp nhất kèm ưu đãi của cửa hàng:" to
                        products.filter { it.title.contains("Hạt", ignoreCase = true) || it.brand.contains("ROYAL", ignoreCase = true) || it.brand.contains("ORIEN", ignoreCase = true) }
            }
            lowerQuery.contains("cát") || lowerQuery.contains("bụi") || lowerQuery.contains("vệ sinh") -> {
                "Cửa hàng hiện có các dòng cát đậu nành Tofu hữu cơ vón nhanh, cực kỳ ít bụi, thơm dịu và an toàn xả trực tiếp vào bồn cầu cho bé cưng:" to
                        products.filter { it.title.contains("Cát", ignoreCase = true) || it.brand.contains("CATURE", ignoreCase = true) }
            }
            lowerQuery.contains("súp") || lowerQuery.contains("churu") || lowerQuery.contains("pate") || lowerQuery.contains("thưởng") -> {
                "Các dòng súp thưởng và pate thơm ngon giúp kích thích vị giác cực tốt cho các bé kén ăn. Bạn tham khảo ngay nhé:" to
                        products.filter { it.title.contains("Súp", ignoreCase = true) || it.title.contains("Pate", ignoreCase = true) || it.brand.contains("CIAO", ignoreCase = true) }
            }
            lowerQuery.contains("so sánh") -> {
                "Dưới đây là thông tin so sánh chi tiết các dòng hạt dinh dưỡng bán chạy nhất tại Avocado PetShop về tỷ lệ đạm và mức giá ưu đãi:" to
                        products.take(2)
            }
            else -> {
                "Dạ Avocado PetBot xin chào bạn! Cửa hàng đang có rất nhiều dòng thức ăn, đồ chơi và phụ kiện cao cấp cho bé cưng. Dưới đây là các sản phẩm được yêu thích nhất:" to
                        products.take(2)
            }
        }

        val recommended = (if (matchedProds.isNotEmpty()) matchedProds else products.take(2)).take(2).map { p ->
            RecommendedProduct(
                id = p.id,
                badge = p.discountPercent ?: p.badge,
                brandTag = if (p.brand.isNotEmpty()) "🛡 ${p.brand}" else "🏠 Chính hãng",
                title = p.title,
                subtitle = "Sản phẩm chất lượng cao dành cho ${if (p.petType == "dog") "chó" else "mèo"}",
                price = p.currentPrice,
                oldPrice = p.oldPrice,
                discount = p.discountPercent
            )
        }

        return ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            sender = "bot",
            text = responseText,
            timestamp = timestamp,
            recommendedProducts = recommended,
            footerNote = "< Tự động phản hồi dự phòng cửa hàng\n(Mã chẩn đoán: $diagnosticCode)",
            isFromGemini = false
        )
    }

    private fun matchRecommendedProducts(
        textContext: String,
        products: List<Product>
    ): List<RecommendedProduct> {
        val lowerText = textContext.lowercase(Locale.getDefault())

        val matched = products.filter { p ->
            lowerText.contains(p.title.lowercase(Locale.getDefault())) ||
                    lowerText.contains(p.brand.lowercase(Locale.getDefault())) ||
                    (p.title.contains("Hạt", true) && lowerText.contains("hạt")) ||
                    (p.title.contains("Cát", true) && lowerText.contains("cát")) ||
                    (p.title.contains("Súp", true) && lowerText.contains("súp"))
        }.take(2)

        val finalList = if (matched.isNotEmpty()) matched else products.take(2)

        return finalList.map { p ->
            RecommendedProduct(
                id = p.id,
                badge = p.discountPercent ?: p.badge,
                brandTag = if (p.brand.isNotEmpty()) "🛡 ${p.brand}" else "🏠 Chính hãng",
                title = p.title,
                subtitle = "Sản phẩm tốt dành cho ${if (p.petType == "dog") "chó" else "mèo"}",
                price = p.currentPrice,
                oldPrice = p.oldPrice,
                discount = p.discountPercent
            )
        }
    }
}
