package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.CurriculumRepository
import com.example.data.local.MimicProgressEntity
import com.example.data.model.PronunciationCheckResult
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnRoseContainer
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.SkySecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MimicScreen(
    selectedTopicIndex: Int,
    mimicProgress: Map<String, MimicProgressEntity>,
    showTranslation: Boolean,
    speechRate: Float,
    useUkAccent: Boolean,
    isTtsSpeaking: Boolean,
    activeSentenceIndex: Int,
    practicingSentenceIndex: Int,
    isListening: Boolean,
    partialSpeechText: String,
    speechError: String?,
    isSpeechRecognizerAvailable: Boolean,
    pronunciationResult: PronunciationCheckResult?,
    onSelectTopic: (Int) -> Unit,
    onToggleTranslation: () -> Unit,
    onToggleRate: () -> Unit,
    onToggleAccent: () -> Unit,
    onPlayFullMonologue: () -> Unit,
    onStopTts: () -> Unit,
    onSpeakSingleSentence: (String, String) -> Unit,
    onSelectSentenceForPractice: (Int) -> Unit,
    onStartVoiceCheck: () -> Unit,
    onStopVoiceCheck: () -> Unit,
    onManualEvaluate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val topics = CurriculumRepository.mimicTopics
    val topic = topics[selectedTopicIndex]
    val practiceSentence = topic.sentences.getOrNull(practicingSentenceIndex) ?: topic.sentences.first()

    var manualTranscriptInput by remember(topic.id, practicingSentenceIndex) { mutableStateOf("") }
    var permissionDeniedNote by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNote = false
            onStartVoiceCheck()
        } else {
            permissionDeniedNote = true
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Topic Switcher Cards
        item {
            Text(
                text = "Pilih Studi Kasus Isu Aktual",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(topics) { idx, item ->
                    val selected = idx == selectedTopicIndex
                    val bestAcc = mimicProgress[item.id]?.bestAccuracy
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectTopic(idx) },
                        label = {
                            val badge = if (bestAcc != null) " • $bestAcc%" else ""
                            Text("Topik ${item.number}: ${item.focusTag}$badge")
                        },
                        modifier = Modifier.testTag("mimic_topic_chip_${item.number}")
                    )
                }
            }
        }

        // Topic Header & Monologue Audio Player
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = SkySecondary.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${topic.focusTag} • ${topic.durationLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SkySecondary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Terjemahan",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = showTranslation,
                                onCheckedChange = { onToggleTranslation() },
                                modifier = Modifier.testTag("mimic_translation_switch")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = topic.indonesianTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                if (isTtsSpeaking && activeSentenceIndex >= 0) {
                                    onStopTts()
                                } else {
                                    onPlayFullMonologue()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mimic_play_monologue")
                        ) {
                            Icon(
                                imageVector = if (isTtsSpeaking && activeSentenceIndex >= 0) {
                                    Icons.Rounded.Stop
                                } else {
                                    Icons.Rounded.PlayArrow
                                },
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (isTtsSpeaking && activeSentenceIndex >= 0) "Stop Audio" else "Putar Monolog"
                            )
                        }
                        OutlinedButton(onClick = onToggleRate) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (speechRate > 0.85f) "1.0x" else "0.75x")
                        }
                        OutlinedButton(onClick = onToggleAccent) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (useUkAccent) "UK" else "US")
                        }
                    }
                }
            }
        }

        // Sentence Transcript with live highlight
        item {
            Text(
                text = "Transkrip Kalimat (Ketuk kalimat untuk latihan pelafalan)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                topic.sentences.forEachIndexed { index, sentence ->
                    val isCurrentlySpoken = isTtsSpeaking && activeSentenceIndex == index
                    val isSelectedForPractice = practicingSentenceIndex == index
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                isCurrentlySpoken -> SkySecondary.copy(alpha = 0.14f)
                                isSelectedForPractice -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                else -> MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = when {
                            isCurrentlySpoken -> BorderStroke(2.dp, SkySecondary)
                            isSelectedForPractice -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                            else -> null
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectSentenceForPractice(index) }
                            .testTag("mimic_sentence_${index}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Kalimat ${index + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCurrentlySpoken) SkySecondary else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = sentence.english,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isCurrentlySpoken) FontWeight.SemiBold else FontWeight.Normal
                                )
                                if (showTranslation) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = sentence.indonesian,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onSpeakSingleSentence(sentence.english, sentence.id) }
                            ) {
                                Icon(
                                    imageVector = if (isCurrentlySpoken) Icons.Rounded.GraphicEq else Icons.Rounded.VolumeUp,
                                    contentDescription = stringResource(R.string.cd_play_tts),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Pronunciation Checker Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Live Pronunciation Checker",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Kalimat Target #${practicingSentenceIndex + 1}:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "\"${practiceSentence.english}\"",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (isListening) {
                                    onStopVoiceCheck()
                                } else {
                                    val hasPermission = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPermission) {
                                        onStartVoiceCheck()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mimic_mic_button")
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = stringResource(R.string.cd_mic_practice)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isListening) "Mendengarkan... (Stop)" else "Uji Pelafalan (Mikrofon)")
                        }
                    }

                    if (permissionDeniedNote) {
                        Text(
                            text = "Izin mikrofon ditolak. Aktifkan izin mikrofon di Pengaturan atau gunakan input teks cadangan di bawah.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (partialSpeechText.isNotBlank() && isListening) {
                        Text(
                            text = "Terdeteksi: \"$partialSpeechText\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = SkySecondary
                        )
                    }

                    if (!speechError.isNullOrBlank()) {
                        Surface(
                            color = AmberAccent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = speechError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // Fallback manual/simulation input if SpeechRecognizer unavailable or on emulator
                    if (!isSpeechRecognizerAvailable || !speechError.isNullOrBlank() || manualTranscriptInput.isNotEmpty()) {
                        Text(
                            text = "Mode Cadangan (Jika mikrofon emulator tidak aktif):",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = manualTranscriptInput,
                            onValueChange = { manualTranscriptInput = it },
                            placeholder = { Text("Ketik hasil ucapanmu untuk cek akurasi...") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mimic_manual_input")
                        )
                        OutlinedButton(
                            onClick = {
                                if (manualTranscriptInput.isNotBlank()) {
                                    onManualEvaluate(manualTranscriptInput)
                                }
                            },
                            modifier = Modifier.testTag("mimic_manual_eval_btn")
                        ) {
                            Text("Cek")
                        }
                    }

                    // Evaluation Results
                    if (pronunciationResult != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(14.dp),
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = if (pronunciationResult.accuracyPercent >= 75) EmeraldSuccess else AmberAccent
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Skor Akurasi Pelafalan",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }
                                    Surface(
                                        color = if (pronunciationResult.accuracyPercent >= 75) EmeraldContainer else RoseContainer,
                                        shape = RoundedCornerShape(50.dp)
                                    ) {
                                        Text(
                                            text = "${pronunciationResult.accuracyPercent}%",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = if (pronunciationResult.accuracyPercent >= 75) OnEmeraldContainer else OnRoseContainer,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "Ucapanmu: \"${pronunciationResult.recognizedText}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    pronunciationResult.wordResults.forEach { wr ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (wr.isMatched) EmeraldContainer else RoseContainer)
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = wr.word,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (wr.isMatched) OnEmeraldContainer else OnRoseContainer,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = pronunciationResult.feedbackMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
