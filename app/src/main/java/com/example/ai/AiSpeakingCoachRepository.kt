package com.example.ai

import android.util.Log
import com.example.data.model.AiCoachFeedback
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.roundToInt

private const val TAG = "AiSpeakingCoach"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class AiSpeakingCoachRepository {

    private val coachSchema = Schema.obj(
        properties = mapOf(
            "overallScore" to Schema.integer(description = "Overall speaking score from 0 to 100"),
            "fluencyStatus" to Schema.string(description = "Brief Indonesian label for pace/fluency such as Ideal, Agak Cepat, atau Perlu Lebih Lancar"),
            "structureFeedback" to Schema.string(description = "Evaluation in Indonesian of Thesis, Arguments, and Reiteration structure"),
            "detectedExpressions" to Schema.array(
                items = Schema.string(),
                description = "List of English Analytical Exposition phrases detected in the student speech"
            ),
            "pronunciationAndDelivery" to Schema.string(description = "Constructive Indonesian feedback on clarity, tone, and connectives"),
            "improvementTips" to Schema.array(
                items = Schema.string(),
                description = "Exactly 3 concrete, encouraging improvement tips in Indonesian"
            ),
            "encouragement" to Schema.string(description = "Short warm motivational closing sentence in Indonesian")
        )
    )

    private fun coachConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = coachSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val systemPrompt = content {
        text(
            "You are a supportive, expert Indonesian high school (SMA Kelas XI / Fase F) English Speaking Coach. " +
                "Evaluate the student's spoken Analytical Exposition transcript accurately, fairly, and encouragingly in Indonesian (keeping English quotes/phrases in English). " +
                "Always check for Thesis, Arguments with connectives (First of all, Furthermore, etc.), and Reiteration/Conclusion."
        )
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = coachConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = coachConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun evaluateSpeech(
        topicTitle: String,
        transcript: String,
        durationSeconds: Int
    ): AiCoachFeedback {
        val wordCount = transcript.trim().split(Regex("\\s+")).count { it.isNotEmpty() }
        val effectiveSeconds = durationSeconds.coerceAtLeast(5)
        val calculatedWpm = ((wordCount.toFloat() / effectiveSeconds.toFloat()) * 60f).roundToInt()

        val promptText = """
            Analisis hasil latihan speaking Analytical Exposition siswa SMA Kelas XI berikut:
            - Topik: "$topicTitle"
            - Durasi bicara: $durationSeconds detik
            - Jumlah kata: $wordCount kata (~$calculatedWpm WPM)
            - Transkrip ucapan siswa:
            "$transcript"

            Berikan evaluasi terstruktur:
            1. overallScore (0-100) berdasarkan kelengkapan struktur (Thesis, Arguments, Reiteration), penggunaan ungkapan opini/konektor, dan koherensi argumen.
            2. fluencyStatus berdasarkan WPM (ideal pelajar SMA: 95-140 WPM) dan kelancaran kalimat.
            3. structureFeedback dalam Bahasa Indonesia yang jelas.
            4. detectedExpressions: daftar ungkapan Analytical Exposition yang muncul di transkrip (kosongkan list jika belum ada).
            5. pronunciationAndDelivery: catatan penyampaian dan diksi akademik.
            6. improvementTips: 3 saran perbaikan konkret yang mudah diterapkan siswa.
            7. encouragement: 1 kalimat penyemangat.
        """.trimIndent()

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptText).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI Coach mengembalikan respons kosong.")
        }

        val json = JSONObject(jsonString)
        val detectedArr = json.optJSONArray("detectedExpressions")
        val detected = buildList {
            if (detectedArr != null) {
                for (i in 0 until detectedArr.length()) {
                    add(detectedArr.getString(i))
                }
            }
        }
        val tipsArr = json.optJSONArray("improvementTips")
        val tips = buildList {
            if (tipsArr != null) {
                for (i in 0 until tipsArr.length()) {
                    add(tipsArr.getString(i))
                }
            }
        }

        return AiCoachFeedback(
            overallScore = json.optInt("overallScore", 75).coerceIn(0, 100),
            wpm = calculatedWpm,
            fluencyStatus = json.optString("fluencyStatus", "Cukup Lancar"),
            structureFeedback = json.optString("structureFeedback", ""),
            detectedExpressions = detected,
            pronunciationAndDelivery = json.optString("pronunciationAndDelivery", ""),
            improvementTips = tips,
            encouragement = json.optString("encouragement", "Terus berlatih!")
        )
    }
}
