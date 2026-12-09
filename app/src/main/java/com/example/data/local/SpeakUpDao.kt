package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SpeakUpDao {
    @Query("SELECT * FROM bookmarked_expressions")
    fun observeBookmarks(): Flow<List<BookmarkedExpressionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(entity: BookmarkedExpressionEntity)

    @Query("DELETE FROM bookmarked_expressions WHERE expressionId = :expressionId")
    suspend fun deleteBookmark(expressionId: String)

    @Query("SELECT * FROM mimic_progress")
    fun observeMimicProgress(): Flow<List<MimicProgressEntity>>

    @Query("SELECT * FROM mimic_progress WHERE topicId = :topicId LIMIT 1")
    suspend fun getMimicProgress(topicId: String): MimicProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMimicProgress(entity: MimicProgressEntity)

    @Query("SELECT * FROM quiz_attempts ORDER BY createdAt DESC")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(entity: QuizAttemptEntity)

    @Query("SELECT * FROM speaking_recordings ORDER BY createdAt DESC")
    fun observeRecordings(): Flow<List<SpeakingRecordingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecording(entity: SpeakingRecordingEntity): Long

    @Query(
        "UPDATE speaking_recordings SET aiScore = :aiScore, aiFeedbackSummary = :summary, " +
            "aiDetectedExpressions = :expressions, aiTips = :tips, transcript = :transcript, wpm = :wpm WHERE id = :id"
    )
    suspend fun updateRecordingAiFeedback(
        id: Long,
        aiScore: Int,
        summary: String,
        expressions: String,
        tips: String,
        transcript: String,
        wpm: Int
    )

    @Query("DELETE FROM speaking_recordings WHERE id = :id")
    suspend fun deleteRecordingById(id: Long)
}
