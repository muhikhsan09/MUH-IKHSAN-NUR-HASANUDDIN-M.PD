package com.example.audio

import com.example.data.model.PronunciationCheckResult
import com.example.data.model.PronunciationWordResult
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object PronunciationEvaluator {

    fun evaluate(targetText: String, spokenText: String): PronunciationCheckResult {
        val cleanTargetWords = tokenize(targetText)
        val cleanSpokenWords = tokenize(spokenText)

        if (cleanTargetWords.isEmpty()) {
            return PronunciationCheckResult(
                accuracyPercent = 0,
                recognizedText = spokenText,
                wordResults = emptyList(),
                feedbackMessage = "Teks target kosong."
            )
        }

        if (cleanSpokenWords.isEmpty()) {
            return PronunciationCheckResult(
                accuracyPercent = 0,
                recognizedText = spokenText,
                wordResults = cleanTargetWords.map { PronunciationWordResult(it, false) },
                feedbackMessage = "Belum ada kata yang terdeteksi. Coba ucapkan kembali dengan artikulasi jelas."
            )
        }

        val results = mutableListOf<PronunciationWordResult>()
        val remainingSpoken = cleanSpokenWords.toMutableList()
        var matchedCount = 0

        for (targetWord in cleanTargetWords) {
            val exactIndex = remainingSpoken.indexOfFirst { it.equals(targetWord, ignoreCase = true) }
            if (exactIndex >= 0) {
                matchedCount++
                remainingSpoken.removeAt(exactIndex)
                results.add(PronunciationWordResult(word = targetWord, isMatched = true))
            } else {
                val nearIndex = remainingSpoken.indexOfFirst { spokenWord ->
                    similarity(targetWord.lowercase(), spokenWord.lowercase()) >= 0.76f
                }
                if (nearIndex >= 0) {
                    matchedCount++
                    remainingSpoken.removeAt(nearIndex)
                    results.add(PronunciationWordResult(word = targetWord, isMatched = true))
                } else {
                    results.add(PronunciationWordResult(word = targetWord, isMatched = false))
                }
            }
        }

        val accuracy = ((matchedCount.toFloat() / cleanTargetWords.size.toFloat()) * 100f)
            .roundToInt()
            .coerceIn(0, 100)

        val feedback = when {
            accuracy >= 90 -> "Luar biasa! Pelafalan dan kejelasan artikulasimu sangat akurat ($accuracy%)."
            accuracy >= 75 -> "Bagus! Sebagian besar kata sudah tepat. Perhatikan kata bertanda merah untuk latihan ulang."
            accuracy >= 50 -> "Cukup baik! Dengarkan audio contoh dengan kecepatan 0.75x lalu tirukan perlahan."
            else -> "Terus berlatih! Fokus pada pelafalan kata demi kata yang ditandai merah."
        }

        return PronunciationCheckResult(
            accuracyPercent = accuracy,
            recognizedText = spokenText,
            wordResults = results,
            feedbackMessage = feedback
        )
    }

    private fun tokenize(text: String): List<String> {
        return text
            .replace(Regex("[^a-zA-Z0-9'\\s-]"), " ")
            .split(Regex("\\s+"))
            .map { it.trim('\'', '-', ' ') }
            .filter { it.isNotEmpty() }
    }

    private fun similarity(a: String, b: String): Float {
        if (a == b) return 1f
        val maxLen = max(a.length, b.length)
        if (maxLen == 0) return 1f
        val dist = levenshtein(a, b)
        return 1f - (dist.toFloat() / maxLen.toFloat())
    }

    private fun levenshtein(lhs: String, rhs: String): Int {
        val dp = Array(lhs.length + 1) { IntArray(rhs.length + 1) }
        for (i in 0..lhs.length) dp[i][0] = i
        for (j in 0..rhs.length) dp[0][j] = j
        for (i in 1..lhs.length) {
            for (j in 1..rhs.length) {
                val cost = if (lhs[i - 1] == rhs[j - 1]) 0 else 1
                dp[i][j] = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[lhs.length][rhs.length]
    }
}
