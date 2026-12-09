package com.example.data

import com.example.data.local.BookmarkedExpressionEntity
import com.example.data.local.MimicProgressEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SpeakUpDao
import com.example.data.local.SpeakingRecordingEntity
import com.example.data.local.StudentPreferencesRepository
import com.example.data.model.StudentProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

class SpeakUpRepository(
    private val dao: SpeakUpDao,
    private val prefsRepo: StudentPreferencesRepository
) {
    val studentProfile: Flow<StudentProfile> = prefsRepo.studentProfile

    val bookmarkedIds: Flow<Set<String>> = dao.observeBookmarks().map { list ->
        list.map { it.expressionId }.toSet()
    }

    val mimicProgress: Flow<Map<String, MimicProgressEntity>> = dao.observeMimicProgress().map { list ->
        list.associateBy { it.topicId }
    }

    val quizAttempts: Flow<List<QuizAttemptEntity>> = dao.observeQuizAttempts()

    val recordings: Flow<List<SpeakingRecordingEntity>> = dao.observeRecordings()

    suspend fun toggleBookmark(expressionId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            dao.deleteBookmark(expressionId)
        } else {
            dao.insertBookmark(BookmarkedExpressionEntity(expressionId = expressionId))
        }
    }

    suspend fun recordMimicAttempt(topicId: String, accuracyPercent: Int) {
        val existing = dao.getMimicProgress(topicId)
        val best = maxOf(existing?.bestAccuracy ?: 0, accuracyPercent)
        val attempts = (existing?.attempts ?: 0) + 1
        dao.upsertMimicProgress(
            MimicProgressEntity(
                topicId = topicId,
                bestAccuracy = best,
                attempts = attempts,
                lastPracticedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveQuizAttempt(score: Int, correctCount: Int, totalQuestions: Int) {
        dao.insertQuizAttempt(
            QuizAttemptEntity(
                score = score,
                correctCount = correctCount,
                totalQuestions = totalQuestions
            )
        )
    }

    suspend fun saveSpeakingRecording(entity: SpeakingRecordingEntity): Long {
        return dao.insertRecording(entity)
    }

    suspend fun attachAiFeedback(
        recordingId: Long,
        aiScore: Int,
        summary: String,
        expressions: String,
        tips: String,
        transcript: String,
        wpm: Int
    ) {
        dao.updateRecordingAiFeedback(
            id = recordingId,
            aiScore = aiScore,
            summary = summary,
            expressions = expressions,
            tips = tips,
            transcript = transcript,
            wpm = wpm
        )
    }

    suspend fun deleteRecording(recording: SpeakingRecordingEntity) {
        runCatching {
            val file = File(recording.filePath)
            if (file.exists()) file.delete()
        }
        dao.deleteRecordingById(recording.id)
    }

    suspend fun updateProfileIdentity(name: String, className: String) {
        prefsRepo.updateProfileIdentity(name, className)
    }

    suspend fun updateConfidenceBefore(rating: Int) {
        prefsRepo.updateConfidenceBefore(rating)
    }

    suspend fun updateConfidenceAfter(rating: Int) {
        prefsRepo.updateConfidenceAfter(rating)
    }

    suspend fun toggleReflectionItem(itemId: String) {
        prefsRepo.toggleReflectionItem(itemId)
    }

    suspend fun updateReflectionNote(note: String) {
        prefsRepo.updateReflectionNote(note)
    }
}
