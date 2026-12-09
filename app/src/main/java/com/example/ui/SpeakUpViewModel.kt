package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiSpeakingCoachRepository
import com.example.audio.AudioRecorderPlayerManager
import com.example.audio.PronunciationEvaluator
import com.example.audio.SpeechRecognizerManager
import com.example.audio.TtsManager
import com.example.data.CurriculumRepository
import com.example.data.SpeakUpRepository
import com.example.data.local.AppDatabase
import com.example.data.local.MimicProgressEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SpeakingRecordingEntity
import com.example.data.local.StudentPreferencesRepository
import com.example.data.model.AiCoachFeedback
import com.example.data.model.ExpressionCategory
import com.example.data.model.PronunciationCheckResult
import com.example.data.model.StudentProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val TAG = "SpeakUpViewModel"

sealed interface AiCoachUiState {
    data object Idle : AiCoachUiState
    data object Loading : AiCoachUiState
    data class Success(val recordingId: Long, val feedback: AiCoachFeedback) : AiCoachUiState
    data class Error(val message: String) : AiCoachUiState
}

enum class ExpressionFilter(val label: String) {
    ALL("Semua"),
    SAVED("Favorit"),
    OPINION("Opini"),
    ARGUMENTS("Argumen"),
    AGREE_DISAGREE("Setuju/Sopan"),
    CONCLUDING("Kesimpulan")
}

class SpeakUpViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val prefsRepo = StudentPreferencesRepository(application)
    private val repository = SpeakUpRepository(database.speakUpDao(), prefsRepo)
    private val aiCoachRepo = AiSpeakingCoachRepository()

    val ttsManager = TtsManager(application)
    val speechManager = SpeechRecognizerManager(application)
    val audioManager = AudioRecorderPlayerManager(application)

    // Persistent Flows
    val studentProfile: StateFlow<StudentProfile> = repository.studentProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudentProfile())

    val bookmarkedIds: StateFlow<Set<String>> = repository.bookmarkedIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val mimicProgress: StateFlow<Map<String, MimicProgressEntity>> = repository.mimicProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val quizAttempts: StateFlow<List<QuizAttemptEntity>> = repository.quizAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recordings: StateFlow<List<SpeakingRecordingEntity>> = repository.recordings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Feature 1: Expressions State
    private val _expressionFilter = MutableStateFlow(ExpressionFilter.ALL)
    val expressionFilter: StateFlow<ExpressionFilter> = _expressionFilter.asStateFlow()

    private val _useUkAccent = MutableStateFlow(false)
    val useUkAccent: StateFlow<Boolean> = _useUkAccent.asStateFlow()

    private val _speechRate = MutableStateFlow(1.0f)
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    fun setExpressionFilter(filter: ExpressionFilter) {
        _expressionFilter.value = filter
    }

    fun toggleAccent() {
        _useUkAccent.value = !_useUkAccent.value
    }

    fun toggleSpeechRate() {
        _speechRate.value = if (_speechRate.value > 0.85f) 0.75f else 1.0f
    }

    fun toggleBookmark(expressionId: String) {
        val current = expressionId in bookmarkedIds.value
        viewModelScope.launch {
            repository.toggleBookmark(expressionId, current)
        }
    }

    fun speakText(text: String, utteranceId: String) {
        ttsManager.speakSingle(
            text = text,
            utteranceId = utteranceId,
            useUkAccent = _useUkAccent.value,
            rate = _speechRate.value
        )
    }

    fun stopSpeaking() {
        ttsManager.stop()
    }

    // Feature 2: Watch & Mimic State
    private val _selectedMimicTopicIndex = MutableStateFlow(0)
    val selectedMimicTopicIndex: StateFlow<Int> = _selectedMimicTopicIndex.asStateFlow()

    private val _showIndonesianTranslation = MutableStateFlow(true)
    val showIndonesianTranslation: StateFlow<Boolean> = _showIndonesianTranslation.asStateFlow()

    private val _practicingSentenceIndex = MutableStateFlow(0)
    val practicingSentenceIndex: StateFlow<Int> = _practicingSentenceIndex.asStateFlow()

    private val _pronunciationResult = MutableStateFlow<PronunciationCheckResult?>(null)
    val pronunciationResult: StateFlow<PronunciationCheckResult?> = _pronunciationResult.asStateFlow()

    fun selectMimicTopic(index: Int) {
        ttsManager.stop()
        _selectedMimicTopicIndex.value = index.coerceIn(0, CurriculumRepository.mimicTopics.lastIndex)
        _practicingSentenceIndex.value = 0
        _pronunciationResult.value = null
    }

    fun toggleTranslationVisibility() {
        _showIndonesianTranslation.value = !_showIndonesianTranslation.value
    }

    fun playFullMimicMonologue() {
        val topic = CurriculumRepository.mimicTopics[_selectedMimicTopicIndex.value]
        ttsManager.speakSequence(
            sentences = topic.sentences.map { it.english },
            useUkAccent = _useUkAccent.value,
            rate = _speechRate.value
        )
    }

    fun selectMimicSentenceForPractice(index: Int) {
        _practicingSentenceIndex.value = index
        _pronunciationResult.value = null
    }

    fun evaluateMimicPronunciation(spokenText: String) {
        val topic = CurriculumRepository.mimicTopics[_selectedMimicTopicIndex.value]
        val sentence = topic.sentences.getOrNull(_practicingSentenceIndex.value) ?: return
        val result = PronunciationEvaluator.evaluate(sentence.english, spokenText)
        _pronunciationResult.value = result
        viewModelScope.launch {
            repository.recordMimicAttempt(topic.id, result.accuracyPercent)
        }
    }

    // Feature 3: Quiz State
    private val _quizIndex = MutableStateFlow(0)
    val quizIndex: StateFlow<Int> = _quizIndex.asStateFlow()

    private val _selectedOption = MutableStateFlow<Int?>(null)
    val selectedOption: StateFlow<Int?> = _selectedOption.asStateFlow()

    private val _isAnswerSubmitted = MutableStateFlow(false)
    val isAnswerSubmitted: StateFlow<Boolean> = _isAnswerSubmitted.asStateFlow()

    private val _quizCorrectCount = MutableStateFlow(0)
    val quizCorrectCount: StateFlow<Int> = _quizCorrectCount.asStateFlow()

    private val _isQuizFinished = MutableStateFlow(false)
    val isQuizFinished: StateFlow<Boolean> = _isQuizFinished.asStateFlow()

    private val _timerEnabled = MutableStateFlow(false)
    val timerEnabled: StateFlow<Boolean> = _timerEnabled.asStateFlow()

    private val _secondsRemaining = MutableStateFlow(20)
    val secondsRemaining: StateFlow<Int> = _secondsRemaining.asStateFlow()

    private var quizTimerJob: Job? = null

    fun toggleQuizTimer(enabled: Boolean) {
        _timerEnabled.value = enabled
        if (enabled && !_isAnswerSubmitted.value && !_isQuizFinished.value) {
            startQuestionTimer()
        } else {
            quizTimerJob?.cancel()
        }
    }

    private fun startQuestionTimer() {
        quizTimerJob?.cancel()
        _secondsRemaining.value = 20
        if (!_timerEnabled.value) return
        quizTimerJob = viewModelScope.launch {
            while (_secondsRemaining.value > 0 && !_isAnswerSubmitted.value) {
                delay(1000L)
                _secondsRemaining.value -= 1
            }
            if (_secondsRemaining.value == 0 && !_isAnswerSubmitted.value) {
                submitQuizAnswer()
            }
        }
    }

    fun selectQuizOption(index: Int) {
        if (!_isAnswerSubmitted.value) {
            _selectedOption.value = index
        }
    }

    fun submitQuizAnswer() {
        if (_isAnswerSubmitted.value) return
        quizTimerJob?.cancel()
        val questions = CurriculumRepository.quizQuestions
        val current = questions[_quizIndex.value]
        val chosen = _selectedOption.value
        if (chosen != null && chosen == current.correctIndex) {
            _quizCorrectCount.value += 1
        }
        _isAnswerSubmitted.value = true
    }

    fun nextQuizQuestion() {
        val total = CurriculumRepository.quizQuestions.size
        if (_quizIndex.value < total - 1) {
            _quizIndex.value += 1
            _selectedOption.value = null
            _isAnswerSubmitted.value = false
            if (_timerEnabled.value) startQuestionTimer()
        } else {
            quizTimerJob?.cancel()
            _isQuizFinished.value = true
            val score = ((_quizCorrectCount.value.toFloat() / total.toFloat()) * 100f).roundToInt()
            viewModelScope.launch {
                repository.saveQuizAttempt(score, _quizCorrectCount.value, total)
            }
        }
    }

    fun restartQuiz() {
        quizTimerJob?.cancel()
        ttsManager.stop()
        _quizIndex.value = 0
        _selectedOption.value = null
        _isAnswerSubmitted.value = false
        _quizCorrectCount.value = 0
        _isQuizFinished.value = false
        if (_timerEnabled.value) startQuestionTimer()
    }

    // Feature 4: SpeakUp Studio & AI Coach
    private val _selectedPromptIndex = MutableStateFlow(0)
    val selectedPromptIndex: StateFlow<Int> = _selectedPromptIndex.asStateFlow()

    private val _draftOutlineNote = MutableStateFlow("")
    val draftOutlineNote: StateFlow<String> = _draftOutlineNote.asStateFlow()

    private val _speechTranscriptDraft = MutableStateFlow("")
    val speechTranscriptDraft: StateFlow<String> = _speechTranscriptDraft.asStateFlow()

    private val _lastSavedRecordingId = MutableStateFlow<Long?>(null)
    val lastSavedRecordingId: StateFlow<Long?> = _lastSavedRecordingId.asStateFlow()

    private val _aiCoachState = MutableStateFlow<AiCoachUiState>(AiCoachUiState.Idle)
    val aiCoachState: StateFlow<AiCoachUiState> = _aiCoachState.asStateFlow()

    fun selectSpeakUpPrompt(index: Int) {
        _selectedPromptIndex.value = index.coerceIn(0, CurriculumRepository.speakUpPrompts.lastIndex)
    }

    fun updateDraftOutlineNote(text: String) {
        _draftOutlineNote.value = text
    }

    fun updateSpeechTranscriptDraft(text: String) {
        _speechTranscriptDraft.value = text
    }

    fun appendDictatedTranscript(text: String) {
        val existing = _speechTranscriptDraft.value.trim()
        _speechTranscriptDraft.value = if (existing.isEmpty()) text else "$existing $text"
    }

    fun stopAndSaveRecording() {
        val result = audioManager.stopRecording() ?: return
        val (filePath, durationSec) = result
        val prompt = CurriculumRepository.speakUpPrompts[_selectedPromptIndex.value]
        val transcript = _speechTranscriptDraft.value.trim()
        val words = transcript.split(Regex("\\s+")).count { it.isNotEmpty() }
        val wpm = ((words.toFloat() / durationSec.coerceAtLeast(5).toFloat()) * 60f).roundToInt()

        viewModelScope.launch {
            val id = repository.saveSpeakingRecording(
                SpeakingRecordingEntity(
                    topicId = prompt.id,
                    topicTitle = prompt.title,
                    filePath = filePath,
                    durationSeconds = durationSec,
                    transcript = transcript,
                    wpm = wpm
                )
            )
            _lastSavedRecordingId.value = id
        }
    }

    fun requestAiCoachEvaluation(
        recording: SpeakingRecordingEntity,
        overrideTranscript: String? = null
    ) {
        val transcriptToAnalyze = (overrideTranscript ?: recording.transcript).trim()
        if (transcriptToAnalyze.length < 10) {
            _aiCoachState.value = AiCoachUiState.Error(
                "Transkrip ucapan masih terlalu singkat. Rekam dengan Speech-to-Text atau ketik minimal 1–2 kalimat argumen untuk dianalisis AI Coach."
            )
            return
        }

        viewModelScope.launch {
            _aiCoachState.value = AiCoachUiState.Loading
            try {
                val feedback = aiCoachRepo.evaluateSpeech(
                    topicTitle = recording.topicTitle,
                    transcript = transcriptToAnalyze,
                    durationSeconds = recording.durationSeconds
                )
                repository.attachAiFeedback(
                    recordingId = recording.id,
                    aiScore = feedback.overallScore,
                    summary = "${feedback.structureFeedback}\n\n${feedback.pronunciationAndDelivery}",
                    expressions = feedback.detectedExpressions.joinToString(" | "),
                    tips = feedback.improvementTips.joinToString("\n• ", prefix = "• "),
                    transcript = transcriptToAnalyze,
                    wpm = feedback.wpm
                )
                _aiCoachState.value = AiCoachUiState.Success(recording.id, feedback)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Speaking Coach failed", e)
                _aiCoachState.value = AiCoachUiState.Error(
                    e.localizedMessage ?: "Gagal menghubungi AI Speaking Coach. Periksa koneksi internet dan coba lagi."
                )
            }
        }
    }

    fun resetAiCoachState() {
        _aiCoachState.value = AiCoachUiState.Idle
    }

    fun deleteRecording(recording: SpeakingRecordingEntity) {
        if (audioManager.playingFilePath.value == recording.filePath) {
            audioManager.stopPlayback()
        }
        viewModelScope.launch {
            repository.deleteRecording(recording)
        }
    }

    // Feature 5 & Profile: Student Identity & Reflection
    fun updateProfileIdentity(name: String, className: String) {
        viewModelScope.launch {
            repository.updateProfileIdentity(name, className)
        }
    }

    fun updateConfidenceBefore(rating: Int) {
        viewModelScope.launch {
            repository.updateConfidenceBefore(rating)
        }
    }

    fun updateConfidenceAfter(rating: Int) {
        viewModelScope.launch {
            repository.updateConfidenceAfter(rating)
        }
    }

    fun toggleReflectionItem(id: String) {
        viewModelScope.launch {
            repository.toggleReflectionItem(id)
        }
    }

    fun updateReflectionNote(note: String) {
        viewModelScope.launch {
            repository.updateReflectionNote(note)
        }
    }

    fun buildTeacherProgressReport(): String {
        val profile = studentProfile.value
        val bookmarks = bookmarkedIds.value.size
        val mimicMap = mimicProgress.value
        val mimicAvg = if (mimicMap.isEmpty()) 0 else mimicMap.values.map { it.bestAccuracy }.average().roundToInt()
        val bestQuiz = quizAttempts.value.maxOfOrNull { it.score } ?: 0
        val recCount = recordings.value.size
        val avgAiScore = recordings.value.mapNotNull { it.aiScore }.let { scores ->
            if (scores.isEmpty()) "-" else "${scores.average().roundToInt()}/100"
        }
        return """
            === LAPORAN PROGRES SPEAKUP SMA ===
            Nama Siswa   : ${profile.name}
            Kelas        : ${profile.className}
            Materi       : Analytical Exposition Text (Fase F)
            Guru Pengampu: Muh. Ikhsan Nur

            [Ringkasan Aktivitas]
            • Ungkapan Favorit Disimpan : $bookmarks / ${CurriculumRepository.usefulExpressions.size}
            • Topik Watch & Mimic       : ${mimicMap.size} / ${CurriculumRepository.mimicTopics.size} (Rata-rata Akurasi: $mimicAvg%)
            • Skor Kuis Tertinggi       : $bestQuiz / 100 (${quizAttempts.value.size} percobaan)
            • Rekaman SpeakUp Challenge : $recCount rekaman (Rata-rata Skor AI Coach: $avgAiScore)
            • Kepercayaan Diri (1-5)    : Sebelum = ${profile.confidenceBefore}, Sesudah = ${profile.confidenceAfter}
            • Checklist Refleksi        : ${profile.checkedReflections.size} / ${CurriculumRepository.reflectionChecklistItems.size} tercapai

            Catatan Refleksi Siswa:
            ${profile.reflectionNote.ifBlank { "(Belum ada catatan tambahan)" }}
        """.trimIndent()
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
        speechManager.destroy()
        audioManager.release()
    }
}
