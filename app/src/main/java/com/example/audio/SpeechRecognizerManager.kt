package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SpeechRecognizerManager(private val context: Context) {

    val isAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(context)

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _partialText = MutableStateFlow("")
    val partialText: StateFlow<String> = _partialText.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var recognizer: SpeechRecognizer? = null
    private var resultCallback: ((String) -> Unit)? = null

    fun startListening(onFinalResult: (String) -> Unit) {
        _errorMessage.value = null
        _partialText.value = ""
        resultCallback = onFinalResult

        if (!isAvailable) {
            _errorMessage.value =
                "Layanan Speech Recognition tidak tersedia di perangkat ini. Gunakan input teks manual di bawah sebagai cadangan."
            return
        }

        try {
            recognizer?.destroy()
            val sr = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer = sr
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _isListening.value = true
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    _isListening.value = false
                }

                override fun onError(error: Int) {
                    _isListening.value = false
                    _errorMessage.value = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH ->
                            "Suara belum terdengar jelas. Coba ulangi lebih dekat ke mikrofon atau gunakan input manual."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                            "Tidak ada suara terdeteksi. Ketuk tombol mikrofon untuk mencoba lagi."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                            "Izin mikrofon belum diberikan."
                        SpeechRecognizer.ERROR_NETWORK,
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                            "Koneksi internet dibutuhkan oleh layanan suara perangkat, atau gunakan input manual."
                        else ->
                            "Pengenalan suara belum merespons (kode $error). Kamu tetap bisa memakai input teks cadangan."
                    }
                }

                override fun onResults(results: Bundle?) {
                    _isListening.value = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull().orEmpty()
                    if (best.isNotBlank()) {
                        _partialText.value = best
                        resultCallback?.invoke(best)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val partial = matches?.firstOrNull().orEmpty()
                    if (partial.isNotBlank()) {
                        _partialText.value = partial
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            sr.startListening(intent)
        } catch (e: Exception) {
            _isListening.value = false
            _errorMessage.value =
                "Gagal memulai mikrofon pengenal suara: ${e.localizedMessage ?: "Error"}. Gunakan input manual."
        }
    }

    fun stopListening() {
        _isListening.value = false
        try {
            recognizer?.stopListening()
        } catch (_: Exception) {
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun destroy() {
        try {
            recognizer?.destroy()
        } catch (_: Exception) {
        }
        recognizer = null
    }
}
