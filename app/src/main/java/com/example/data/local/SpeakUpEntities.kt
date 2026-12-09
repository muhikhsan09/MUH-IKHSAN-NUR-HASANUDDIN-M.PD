package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarked_expressions")
data class BookmarkedExpressionEntity(
    @PrimaryKey val expressionId: String,
    val bookmarkedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mimic_progress")
data class MimicProgressEntity(
    @PrimaryKey val topicId: String,
    val bestAccuracy: Int,
    val attempts: Int,
    val lastPracticedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val score: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "speaking_recordings")
data class SpeakingRecordingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val topicId: String,
    val topicTitle: String,
    val filePath: String,
    val durationSeconds: Int,
    val transcript: String,
    val wpm: Int,
    val aiScore: Int? = null,
    val aiFeedbackSummary: String? = null,
    val aiDetectedExpressions: String? = null,
    val aiTips: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
