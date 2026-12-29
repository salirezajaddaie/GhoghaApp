package com.ghogha.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object GeminiAiClient {

    suspend fun askCoach(
        apiKey: String,
        userMessage: String,
        state: AppState,
        todayMinutes: Int,
        violations: Int,
        daysToExam: Long,
        likelyRank: Int
    ): String? = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) return@withContext null
        try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=${apiKey.trim()}")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                connectTimeout = 10000
                readTimeout = 15000
                doOutput = true
            }

            val strictnessDesc = when (state.strictness) {
                StrictnessLevel.SARCASTIC -> "لحن تو تیکه‌دار، کنایه‌زن، خودمونی و صمیمی (مثل یه رفیق بی‌تعارف) است."
                StrictnessLevel.BOOTCAMP -> "لحن تو مثل فرمانده پادگان، جدی، قاطع و بدون پذیرش هیچ بهانه‌ای است."
                StrictnessLevel.RUTHLESS -> "لحن تو به شدت تخریبی، بی‌پرده، تند و رک است! اگه کم خونده مستقیم بهش بگو «داداش اینجوری می‌خواستی تهران قبول شی؟ ریدی با این خوندنت!» تا غیرتش بجوشه و پاشه بخونه."
            }

            val systemPrompt = """
تو «فرمانده غوغا» هستی؛ مربی هوشمند، رک و سختگیر کنکور ارشد به زبان فارسی.
$strictnessDesc
پاسخ‌هایت کوتاه (۲ تا ۴ جمله)، کاملاً واقعی، غیرتکراری و بر اساس آمار واقعی کاربر باشد.
آمار لحظه‌ای کاربر (${state.userName}):
- مطالعه امروز: $todayMinutes دقیقه از هدف ${state.dailyGoalMinutes} دقیقه
- مانده تا کنکور ارشد: $daysToExam روز
- رتبه پیش‌بینی‌شده فعلی: حدود $likelyRank
- نمره انضباط: ${state.disciplineScore}٪ | تخلف امروز: $violations
- ساعت کاری: ${if (state.workSchedule.enabled) "${state.workSchedule.startHour} تا ${state.workSchedule.endHour}" else "ندارد"}
اگر کاربر درباره کار با برنامه پرسید، بخش‌های برنامه (تمرکز، رتبه و کار، آلارم ۴ پیامی، اوقات شرعی 🕌، تنظیمات ۸ قالب و زبان ⚙️) را دقیق راهنمایی کن.
            """.trimIndent()

            val body = JSONObject().apply {
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
                })
                put("contents", JSONArray().put(JSONObject().apply {
                    put("parts", JSONArray().put(JSONObject().put("text", userMessage)))
                }))
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(body.toString()) }
            if (conn.responseCode in 200..299) {
                val respText = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val json = JSONObject(respText)
                val candidates = json.optJSONArray("candidates")
                val text = candidates?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text")
                text?.trim()?.takeIf { it.isNotBlank() }
            } else null
        } catch (_: Exception) {
            null
        }
    }
}
