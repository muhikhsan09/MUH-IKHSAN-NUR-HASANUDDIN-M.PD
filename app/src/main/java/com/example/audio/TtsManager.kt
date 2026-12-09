package com.example.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class TtsManager(context: Context) {

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _activeUtteranceId = MutableStateFlow<String?>(null)
    val activeUtteranceId: StateFlow<String?> = _activeUtteranceId.asStateFlow()

    private val _activeSentenceIndex = MutableStateFlow(-1)
    val activeSentenceIndex: StateFlow<Int> = _activeSentenceIndex.asStateFlow()

    private var tts: TextToSpeech? = null
    private var sequenceTotal = 0

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                _isReady.value = true
                setupListener()
            } else {
                _isReady.value = false
            }
        }
    }

    private fun setupListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
                _activeUtteranceId.value = utteranceId
                if (utteranceId != null && utteranceId.startsWith("seq_")) {
                    val idx = utteranceId.removePrefix("seq_").toIntOrNull() ?: -1
                    _activeSentenceIndex.value = idx
                }
            }

            override fun onDone(utteranceId: String?) {
                if (utteranceId != null && utteranceId.startsWith("seq_")) {
                    val idx = utteranceId.removePrefix("seq_").toIntOrNull() ?: -1
                    if (idx >= sequenceTotal - 1) {
                        _isSpeaking.value = false
                        _activeUtteranceId.value = null
                        _activeSentenceIndex.value = -1
                    }
                } else {
                    _isSpeaking.value = false
                    _activeUtteranceId.value = null
                    _activeSentenceIndex.value = -1
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
                _activeUtteranceId.value = null
                _activeSentenceIndex.value = -1
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                _isSpeaking.value = false
                _activeUtteranceId.value = null
                _activeSentenceIndex.value = -1
            }
        })
    }

    fun speakSingle(
        text: String,
        utteranceId: String,
        useUkAccent: Boolean = false,
        rate: Float = 1.0f
    ) {
        val engine = tts ?: return
        if (!_isReady.value) return
        sequenceTotal = 0
        _activeSentenceIndex.value = -1
        engine.language = if (useUkAccent) Locale.UK else Locale.US
        engine.setSpeechRate(rate)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, Bundle(), utteranceId)
    }

    fun speakSequence(
        sentences: List<String>,
        useUkAccent: Boolean = false,
        rate: Float = 1.0f
    ) {
        val engine = tts ?: return
        if (!_isReady.value || sentences.isEmpty()) return
        engine.stop()
        engine.language = if (useUkAccent) Locale.UK else Locale.US
        engine.setSpeechRate(rate)
        sequenceTotal = sentences.size
        sentences.forEachIndexed { index, sentence ->
            val mode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            engine.speak(sentence, mode, Bundle(), "seq_$index")
        }
    }

    fun stop() {
        tts?.stop()
        sequenceTotal = 0
        _isSpeaking.value = false
        _activeUtteranceId.value = null
        _activeSentenceIndex.value = -1
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
