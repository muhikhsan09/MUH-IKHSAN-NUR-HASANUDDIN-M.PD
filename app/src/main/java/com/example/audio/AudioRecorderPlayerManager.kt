package com.example.audio

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

class AudioRecorderPlayerManager(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Main + Job())

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var timerJob: Job? = null
    private var playbackJob: Job? = null

    private var currentOutputFile: File? = null

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0)
    val elapsedSeconds: StateFlow<Int> = _elapsedSeconds.asStateFlow()

    private val _waveformLevels = MutableStateFlow(List(28) { 0.12f })
    val waveformLevels: StateFlow<List<Float>> = _waveformLevels.asStateFlow()

    private val _playingFilePath = MutableStateFlow<String?>(null)
    val playingFilePath: StateFlow<String?> = _playingFilePath.asStateFlow()

    private val _playbackProgress = MutableStateFlow(0f)
    val playbackProgress: StateFlow<Float> = _playbackProgress.asStateFlow()

    private val _recorderError = MutableStateFlow<String?>(null)
    val recorderError: StateFlow<String?> = _recorderError.asStateFlow()

    fun startRecording(): Boolean {
        stopPlayback()
        _recorderError.value = null
        return try {
            val recordingsDir = File(context.filesDir, "recordings").apply { mkdirs() }
            val outputFile = File(recordingsDir, "speakup_${System.currentTimeMillis()}.m4a")
            currentOutputFile = outputFile

            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioEncodingBitRate(96_000)
            mr.setAudioSamplingRate(44_100)
            mr.setOutputFile(outputFile.absolutePath)
            mr.prepare()
            mr.start()

            recorder = mr
            _isRecording.value = true
            _isPaused.value = false
            _elapsedSeconds.value = 0
            startTimers()
            true
        } catch (e: Exception) {
            _recorderError.value =
                "Mikrofon tidak dapat memulai rekaman (${e.localizedMessage ?: "Audio error"})."
            releaseRecorder()
            false
        }
    }

    fun pauseOrResume() {
        val mr = recorder ?: return
        if (!_isRecording.value) return
        try {
            if (_isPaused.value) {
                mr.resume()
                _isPaused.value = false
            } else {
                mr.pause()
                _isPaused.value = true
            }
        } catch (e: Exception) {
            _recorderError.value = "Gagal menjeda rekaman: ${e.localizedMessage}"
        }
    }

    fun stopRecording(): Pair<String, Int>? {
        timerJob?.cancel()
        val duration = _elapsedSeconds.value.coerceAtLeast(1)
        val filePath = currentOutputFile?.absolutePath
        try {
            recorder?.stop()
        } catch (_: Exception) {
        } finally {
            releaseRecorder()
        }
        _isRecording.value = false
        _isPaused.value = false
        _waveformLevels.value = List(28) { 0.12f }
        return if (filePath != null && File(filePath).exists()) {
            filePath to duration
        } else {
            null
        }
    }

    private fun startTimers() {
        timerJob?.cancel()
        timerJob = scope.launch {
            var tickCount = 0
            while (isActive && _isRecording.value) {
                delay(100L)
                if (!_isPaused.value) {
                    tickCount++
                    if (tickCount % 10 == 0) {
                        _elapsedSeconds.value += 1
                    }
                    val amp = try {
                        recorder?.maxAmplitude ?: 0
                    } catch (_: Exception) {
                        0
                    }
                    val normalized = (amp / 18000f).coerceIn(0.10f, 1.0f)
                    val current = _waveformLevels.value.drop(1) + normalized
                    _waveformLevels.value = current
                }
            }
        }
    }

    private fun releaseRecorder() {
        try {
            recorder?.reset()
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
    }

    fun togglePlayback(filePath: String) {
        if (_playingFilePath.value == filePath) {
            stopPlayback()
            return
        }
        stopPlayback()
        val file = File(filePath)
        if (!file.exists()) {
            _recorderError.value = "File rekaman tidak ditemukan."
            return
        }
        try {
            val mp = MediaPlayer().apply {
                setDataSource(filePath)
                prepare()
                start()
            }
            player = mp
            _playingFilePath.value = filePath
            mp.setOnCompletionListener {
                stopPlayback()
            }
            playbackJob = scope.launch {
                while (isActive && _playingFilePath.value == filePath) {
                    val p = player ?: break
                    val dur = p.duration.coerceAtLeast(1)
                    _playbackProgress.value = (p.currentPosition.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                    delay(120L)
                }
            }
        } catch (e: Exception) {
            _recorderError.value = "Gagal memutar audio: ${e.localizedMessage}"
            stopPlayback()
        }
    }

    fun stopPlayback() {
        playbackJob?.cancel()
        try {
            player?.stop()
            player?.release()
        } catch (_: Exception) {
        }
        player = null
        _playingFilePath.value = null
        _playbackProgress.value = 0f
    }

    fun shareRecording(filePath: String, topicTitle: String) {
        val file = File(filePath)
        if (!file.exists()) {
            _recorderError.value = "File audio belum tersedia untuk dibagikan."
            return
        }
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "audio/mp4"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Rekaman Speaking SMA - $topicTitle")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Berikut rekaman argumen lisan Analytical Exposition saya tentang: $topicTitle (SpeakUp SMA)."
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Kirim Rekaman ke Google Classroom / WhatsApp")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            _recorderError.value = "Gagal membuka menu berbagi: ${e.localizedMessage}"
        }
    }

    fun clearError() {
        _recorderError.value = null
    }

    fun release() {
        timerJob?.cancel()
        releaseRecorder()
        stopPlayback()
    }
}
