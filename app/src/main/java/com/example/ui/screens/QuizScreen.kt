package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumRepository
import com.example.data.local.QuizAttemptEntity
import com.example.data.model.QuizQuestionType
import com.example.data.model.StudentProfile
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnRoseContainer
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseError
import com.example.ui.theme.SkySecondary
import kotlin.math.roundToInt

@Composable
fun QuizScreen(
    quizIndex: Int,
    selectedOption: Int?,
    isAnswerSubmitted: Boolean,
    correctCount: Int,
    isQuizFinished: Boolean,
    timerEnabled: Boolean,
    secondsRemaining: Int,
    studentProfile: StudentProfile,
    quizAttempts: List<QuizAttemptEntity>,
    onToggleTimer: (Boolean) -> Unit,
    onSelectOption: (Int) -> Unit,
    onSubmitAnswer: () -> Unit,
    onNextQuestion: () -> Unit,
    onRestartQuiz: () -> Unit,
    onPlayAudioPrompt: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val questions = CurriculumRepository.quizQuestions
    val total = questions.size

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (isQuizFinished) {
            val finalScore = ((correctCount.toFloat() / total.toFloat()) * 100f).roundToInt()
            val passedCertificate = finalScore >= 75

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(
                                    if (passedCertificate) AmberAccent.copy(alpha = 0.2f)
                                    else SkySecondary.copy(alpha = 0.16f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = if (passedCertificate) AmberAccent else SkySecondary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Text(
                            text = if (passedCertificate) "Selamat! Kuis Tuntas!" else "Terus Berlatih!",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Skor Akhir: $finalScore / 100 ($correctCount dari $total benar)",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (passedCertificate) {
                                "Kamu memenuhi standar kelulusan (>= 75) dan berhak mendapatkan Sertifikat Mini Digital!"
                            } else {
                                "Raihlah skor minimal 75 untuk membuka Sertifikat Mini Digital SpeakUp SMA."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = onRestartQuiz,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_restart_button")
                        ) {
                            Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ulangi Kuis (10 Soal)")
                        }
                    }
                }
            }

            if (passedCertificate) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(IndigoDark, IndigoPrimary)
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = AmberAccent.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(50.dp)
                                ) {
                                    Text(
                                        text = "SERTIFIKAT MINI DIGITAL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFDE68A),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                                Text(
                                    text = "SpeakUp SMA Achievement",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "Diberikan kepada:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "${studentProfile.name} (${studentProfile.className})",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color(0xFFFDE68A),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Atas ketuntasan Kuis Kosakata & Pelafalan Analytical Exposition Text dengan skor $finalScore/100.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Guru Pengampu: Muh. Ikhsan Nur",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedButton(
                                    onClick = {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(
                                                Intent.EXTRA_TEXT,
                                                "SERTIFIKAT MINI SPEAKUP SMA\nNama: ${studentProfile.name} (${studentProfile.className})\nMateri: Analytical Exposition Text\nSkor Kuis: $finalScore/100\nPengembang/Guru: Muh. Ikhsan Nur"
                                            )
                                        }
                                        context.startActivity(
                                            Intent.createChooser(shareIntent, "Bagikan Sertifikat")
                                        )
                                    },
                                    border = BorderStroke(1.dp, Color(0xFFFDE68A))
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = null,
                                        tint = Color(0xFFFDE68A),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Bagikan Sertifikat", color = Color(0xFFFDE68A))
                                }
                            }
                        }
                    }
                }
            }

            if (quizAttempts.isNotEmpty()) {
                item {
                    Text(
                        text = "Riwayat Percobaan Kuis (${quizAttempts.size})",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    quizAttempts.take(5).forEachIndexed { idx, attempt ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Percobaan #${quizAttempts.size - idx}", style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "${attempt.score}/100 (${attempt.correctCount}/${attempt.totalQuestions})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val currentQ = questions[quizIndex]

            // Header Progress + Optional Timer Toggle
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Soal ${quizIndex + 1} / $total",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = JetBrainsMonoFamily,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = if (timerEnabled && secondsRemaining <= 5) RoseError else SkySecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (timerEnabled) "${secondsRemaining}d" else "Timer",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = JetBrainsMonoFamily
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Switch(
                                    checked = timerEnabled,
                                    onCheckedChange = onToggleTimer,
                                    modifier = Modifier.testTag("quiz_timer_switch")
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (quizIndex + 1).toFloat() / total.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = SkySecondary
                        )
                    }
                }
            }

            // Question Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (currentQ.type == QuizQuestionType.AUDIO_MCQ) {
                                    "Audio Listening • ${currentQ.categoryLabel}"
                                } else {
                                    currentQ.categoryLabel
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = currentQ.prompt,
                            style = MaterialTheme.typography.titleMedium
                        )

                        if (currentQ.type == QuizQuestionType.AUDIO_MCQ && currentQ.audioText != null) {
                            FilledTonalButton(
                                onClick = {
                                    onPlayAudioPrompt(currentQ.audioText, "quiz_${currentQ.id}")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_play_audio_btn")
                            ) {
                                Icon(imageVector = Icons.Rounded.VolumeUp, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Putar Audio Soal")
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            currentQ.options.forEachIndexed { idx, optionText ->
                                val isSelected = selectedOption == idx
                                val isCorrectOption = idx == currentQ.correctIndex
                                val bgColor = when {
                                    isAnswerSubmitted && isCorrectOption -> EmeraldContainer
                                    isAnswerSubmitted && isSelected && !isCorrectOption -> RoseContainer
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                }
                                val border = when {
                                    isAnswerSubmitted && isCorrectOption -> BorderStroke(2.dp, EmeraldSuccess)
                                    isAnswerSubmitted && isSelected && !isCorrectOption -> BorderStroke(2.dp, RoseError)
                                    isSelected -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                    else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                }

                                Surface(
                                    color = bgColor,
                                    border = border,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(enabled = !isAnswerSubmitted) {
                                            onSelectOption(idx)
                                        }
                                        .testTag("quiz_option_${idx}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${'A' + idx}.",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = optionText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        if (isAnswerSubmitted) {
                            val isUserRight = selectedOption == currentQ.correctIndex
                            Surface(
                                color = if (isUserRight) EmeraldContainer else RoseContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = if (isUserRight) Icons.Rounded.CheckCircle else Icons.Rounded.Error,
                                        contentDescription = null,
                                        tint = if (isUserRight) OnEmeraldContainer else OnRoseContainer
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = if (isUserRight) "Benar! (+10 Poin)" else "Kurang Tepat",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (isUserRight) OnEmeraldContainer else OnRoseContainer
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = currentQ.explanation,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isUserRight) OnEmeraldContainer else OnRoseContainer
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            if (!isAnswerSubmitted) {
                                Button(
                                    onClick = onSubmitAnswer,
                                    enabled = selectedOption != null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quiz_submit_btn")
                                ) {
                                    Text("Periksa Jawaban")
                                }
                            } else {
                                Button(
                                    onClick = onNextQuestion,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quiz_next_btn")
                                ) {
                                    Text(if (quizIndex < total - 1) "Soal Berikutnya" else "Lihat Hasil & Sertifikat")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
