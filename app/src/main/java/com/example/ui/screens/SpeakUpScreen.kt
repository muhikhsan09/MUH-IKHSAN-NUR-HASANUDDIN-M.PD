package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.CurriculumRepository
import com.example.data.local.SpeakingRecordingEntity
import com.example.ui.AiCoachUiState
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.RoseError
import com.example.ui.theme.SkySecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpeakUpScreen(
    selectedPromptIndex: Int,
    draftNote: String,
    transcriptDraft: String,
    isRecording: Boolean,
    isPaused: Boolean,
    elapsedSeconds: Int,
    waveformLevels: List<Float>,
    recorderError: String?,
    isDictating: Boolean,
    dictationError: String?,
    recordings: List<SpeakingRecordingEntity>,
    playingFilePath: String?,
    playbackProgress: Float,
    aiCoachState: AiCoachUiState,
    onSelectPrompt: (Int) -> Unit,
    onDraftNoteChange: (String) -> Unit,
    onTranscriptDraftChange: (String) -> Unit,
    onStartRecording: () -> Unit,
    onPauseOrResumeRecording: () -> Unit,
    onStopAndSaveRecording: () -> Unit,
    onStartDictation: () -> Unit,
    onStopDictation: () -> Unit,
    onTogglePlayback: (String) -> Unit,
    onShareRecording: (String, String) -> Unit,
    onDeleteRecording: (SpeakingRecordingEntity) -> Unit,
    onAnalyzeWithAiCoach: (SpeakingRecordingEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prompts = CurriculumRepository.speakUpPrompts
    val currentPrompt = prompts[selectedPromptIndex]
    var outlineExpanded by remember { mutableStateOf(true) }
    var micPermissionError by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<String?>(null) }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micPermissionError = false
            when (pendingAction) {
                "record" -> onStartRecording()
                "dictate" -> onStartDictation()
            }
        } else {
            micPermissionError = true
        }
        pendingAction = null
    }

    fun requestMicAndRun(action: String, block: () -> Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            micPermissionError = false
            block()
        } else {
            pendingAction = action
            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Prompt Topic Selector
        item {
            Text(
                text = "Pilih Tantangan Berbicara",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(prompts) { idx, item ->
                    FilterChip(
                        selected = idx == selectedPromptIndex,
                        onClick = { onSelectPrompt(idx) },
                        label = { Text("Topik ${idx + 1}: ${item.title.take(22)}...") },
                        modifier = Modifier.testTag("speakup_prompt_chip_$idx")
                    )
                }
            }
        }

        // Guided Outline Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentPrompt.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = currentPrompt.indonesianTopic,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { outlineExpanded = !outlineExpanded }) {
                            Icon(
                                imageVector = if (outlineExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "Tampilkan panduan kerangka"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = SkySecondary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Prompt: \"${currentPrompt.promptQuestion}\"",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    AnimatedVisibility(visible = outlineExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlineRow("Thesis", currentPrompt.thesisGuide)
                            OutlineRow("Argumen 1", currentPrompt.argument1Guide)
                            OutlineRow("Argumen 2", currentPrompt.argument2Guide)
                            OutlineRow("Conclusion", currentPrompt.conclusionGuide)

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Saran Ungkapan:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                currentPrompt.suggestedExpressions.forEach { expr ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = expr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = draftNote,
                                onValueChange = onDraftNoteChange,
                                label = { Text("Draf Poin Singkat (Opsional sebelum rekam)") },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("speakup_draft_input")
                            )
                        }
                    }
                }
            }
        }

        // Studio Recorder & Waveform Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = if (isRecording && !isPaused) RoseError else IndigoPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Studio Rekaman Suara",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Surface(
                            color = if (isRecording) RoseError.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            val mins = elapsedSeconds / 60
                            val secs = elapsedSeconds % 60
                            Text(
                                text = String.format("%02d:%02d / 02:00", mins, secs),
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = JetBrainsMonoFamily,
                                color = if (isRecording) RoseError else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Waveform Visualizer Canvas
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                    ) {
                        val activeColor = if (isRecording && !isPaused) RoseError else SkySecondary
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            val count = waveformLevels.size.coerceAtLeast(1)
                            val gap = 4.dp.toPx()
                            val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(2f)
                            waveformLevels.forEachIndexed { idx, level ->
                                val barHeight = (size.height * level).coerceAtLeast(6f)
                                val x = idx * (barWidth + gap)
                                val y = (size.height - barHeight) / 2f
                                drawRoundRect(
                                    color = activeColor,
                                    topLeft = Offset(x, y),
                                    size = Size(barWidth, barHeight),
                                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                                )
                            }
                        }
                    }

                    // Recording Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isRecording) {
                            Button(
                                onClick = { requestMicAndRun("record", onStartRecording) },
                                enabled = !isDictating,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("speakup_start_record_btn")
                            ) {
                                Icon(imageVector = Icons.Rounded.Mic, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Mulai Rekam (.m4a)")
                            }
                        } else {
                            OutlinedButton(
                                onClick = onPauseOrResumeRecording,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("speakup_pause_record_btn")
                            ) {
                                Icon(
                                    imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isPaused) "Lanjut" else "Jeda")
                            }
                            Button(
                                onClick = onStopAndSaveRecording,
                                colors = ButtonDefaults.buttonColors(containerColor = RoseError),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("speakup_stop_record_btn")
                            ) {
                                Icon(imageVector = Icons.Rounded.Stop, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Stop & Simpan")
                            }
                        }
                    }

                    if (micPermissionError) {
                        Text(
                            text = "Izin mikrofon diperlukan untuk merekam suara atau dikte ucapan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (!recorderError.isNullOrBlank()) {
                        Text(
                            text = recorderError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    // Transcript capture for AI Speaking Coach
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Transkrip untuk AI Speaking Coach",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        FilledTonalButton(
                            onClick = {
                                if (isDictating) {
                                    onStopDictation()
                                } else {
                                    requestMicAndRun("dictate", onStartDictation)
                                }
                            },
                            enabled = !isRecording,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("speakup_dictate_btn")
                        ) {
                            Icon(
                                imageVector = if (isDictating) Icons.Rounded.Stop else Icons.Rounded.RecordVoiceOver,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isDictating) "Stop Dikte" else "Dikte STT")
                        }
                    }

                    if (!dictationError.isNullOrBlank()) {
                        Text(
                            text = dictationError,
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberAccent
                        )
                    }

                    OutlinedTextField(
                        value = transcriptDraft,
                        onValueChange = onTranscriptDraftChange,
                        placeholder = {
                            Text("Gunakan tombol 'Dikte STT' atau ketik teks argumen Bahasa Inggris yang kamu ucapkan agar AI Coach dapat menganalisis WPM, struktur & ungkapan...")
                        },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("speakup_transcript_input")
                    )
                }
            }
        }

        // AI Speaking Coach Result Panel
        if (aiCoachState !is AiCoachUiState.Idle) {
            item {
                AiCoachResultCard(aiCoachState = aiCoachState)
            }
        }

        // Saved Recordings Gallery
        item {
            Text(
                text = "Galeri Rekaman Saya (${recordings.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (recordings.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Belum ada rekaman tersimpan",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Rekam argumen lisanmu (1–2 menit), lalu putar ulang, bagikan ke Classroom/WhatsApp, atau analisis dengan AI Coach.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(recordings, key = { it.id }) { recording ->
                val isPlayingThis = playingFilePath == recording.filePath
                RecordingGalleryCard(
                    recording = recording,
                    isPlaying = isPlayingThis,
                    playbackProgress = if (isPlayingThis) playbackProgress else 0f,
                    onTogglePlayback = { onTogglePlayback(recording.filePath) },
                    onShare = { onShareRecording(recording.filePath, recording.topicTitle) },
                    onDelete = { onDeleteRecording(recording) },
                    onAnalyzeAi = { onAnalyzeWithAiCoach(recording) }
                )
            }
        }
    }
}

@Composable
private fun OutlineRow(label: String, guide: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier.width(86.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = guide,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiCoachResultCard(aiCoachState: AiCoachUiState) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        ),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = AmberAccent
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AI Speaking Coach (Gemini)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            when (aiCoachState) {
                AiCoachUiState.Idle -> Unit
                AiCoachUiState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                        Text(
                            text = "Menganalisis struktur Analytical Exposition, ungkapan, dan kelancaran...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                is AiCoachUiState.Error -> {
                    Surface(
                        color = RoseError.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiCoachState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                is AiCoachUiState.Success -> {
                    val fb = aiCoachState.feedback
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = EmeraldContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Skor Coach", style = MaterialTheme.typography.labelSmall, color = OnEmeraldContainer)
                                Text(
                                    "${fb.overallScore}/100",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = OnEmeraldContainer
                                )
                            }
                        }
                        Surface(
                            color = SkySecondary.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Kelancaran (${fb.wpm} WPM)", style = MaterialTheme.typography.labelSmall, color = IndigoPrimary)
                                Text(
                                    fb.fluencyStatus,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IndigoPrimary
                                )
                            }
                        }
                    }

                    if (fb.detectedExpressions.isNotEmpty()) {
                        Text(
                            text = "Ungkapan Terdeteksi:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            fb.detectedExpressions.forEach { expr ->
                                Surface(
                                    color = EmeraldContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = expr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnEmeraldContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Evaluasi Struktur & Penyampaian:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${fb.structureFeedback}\n${fb.pronunciationAndDelivery}",
                        style = MaterialTheme.typography.bodySmall
                    )

                    if (fb.improvementTips.isNotEmpty()) {
                        Text(
                            text = "Saran Perbaikan:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        fb.improvementTips.forEach { tip ->
                            Text(
                                text = "• $tip",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Text(
                        text = fb.encouragement,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun RecordingGalleryCard(
    recording: SpeakingRecordingEntity,
    isPlaying: Boolean,
    playbackProgress: Float,
    onTogglePlayback: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onAnalyzeAi: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recording.topicTitle,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Durasi: ${recording.durationSeconds}d • ${recording.wpm} WPM" +
                            (recording.aiScore?.let { " • Skor AI: $it/100" } ?: ""),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Hapus rekaman",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (isPlaying) {
                LinearProgressIndicator(
                    progress = { playbackProgress },
                    modifier = Modifier.fillMaxWidth(),
                    color = SkySecondary
                )
            }

            if (recording.transcript.isNotBlank()) {
                Text(
                    text = "\"${recording.transcript}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!recording.aiFeedbackSummary.isNullOrBlank()) {
                Surface(
                    color = EmeraldSuccess.copy(alpha = 0.09f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Catatan AI Coach (Skor ${recording.aiScore ?: "-"}/100):",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldSuccess
                        )
                        Text(
                            text = recording.aiFeedbackSummary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onTogglePlayback,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isPlaying) "Stop" else "Putar")
                }

                OutlinedButton(
                    onClick = onShare,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Kirim")
                }

                FilledTonalButton(
                    onClick = onAnalyzeAi,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("AI Coach")
                }
            }
        }
    }
}
