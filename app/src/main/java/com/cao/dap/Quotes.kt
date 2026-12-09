package com.cao.dap

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class Quote(val text: String, val author: String)

/**
 * Câu nói lấy từ ZenQuotes (https://zenquotes.io), mỗi lần 50 câu ngẫu nhiên.
 * Lưu cache để không có mạng vẫn có câu chạy, và chỉ gọi lại sau 30 phút cho khỏi bị giới hạn.
 */
object QuoteRepo {
    private const val URL_BATCH = "https://zenquotes.io/api/quotes"
    private const val MIN_INTERVAL_MS = 30 * 60 * 1000L

    // Dự phòng khi chưa từng tải được: hai câu có xuất xứ rõ ràng.
    private val fallback = listOf(
        Quote("Without music, life would be a mistake.", "Friedrich Nietzsche"),
        Quote("Music expresses that which cannot be put into words and that which cannot remain silent.", "Victor Hugo"),
    )

    fun cached(context: Context): List<Quote> {
        val raw = prefs(context).getString("data", null) ?: return fallback
        return parse(raw).ifEmpty { fallback }
    }

    /** Tải lô mới nếu cache đã cũ. Trả về null nếu không cần tải hoặc tải lỗi. */
    suspend fun refreshIfStale(context: Context): List<Quote>? = withContext(Dispatchers.IO) {
        val p = prefs(context)
        val last = p.getLong("time", 0L)
        if (System.currentTimeMillis() - last < MIN_INTERVAL_MS) return@withContext null
        try {
            val conn = (URL(URL_BATCH).openConnection() as HttpURLConnection).apply {
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("User-Agent", "Caopify")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()
            val list = parse(body)
            if (list.isEmpty()) return@withContext null
            p.edit().putString("data", body).putLong("time", System.currentTimeMillis()).apply()
            list
        } catch (e: Exception) {
            null
        }
    }

    private fun parse(raw: String): List<Quote> = try {
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { i ->
            val o: JSONObject = arr.getJSONObject(i)
            val q = o.optString("q").trim()
            val a = o.optString("a").trim()
            // Bỏ các dòng thông báo giới hạn của API
            if (q.isEmpty() || a.isEmpty() || a.equals("zenquotes.io", ignoreCase = true)) null else Quote(q, a)
        }
    } catch (e: Exception) {
        emptyList()
    }

    private fun prefs(context: Context) = context.getSharedPreferences("quotes", Context.MODE_PRIVATE)
}
