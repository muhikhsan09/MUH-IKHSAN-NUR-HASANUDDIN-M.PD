package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurriculumRepository
import com.example.data.local.MimicProgressEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SpeakingRecordingEntity
import com.example.data.model.StudentProfile
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SkySecondary
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    studentProfile: StudentProfile,
    bookmarkedCount: Int,
    mimicProgress: Map<String, MimicProgressEntity>,
    quizAttempts: List<QuizAttemptEntity>,
    recordings: List<SpeakingRecordingEntity>,
    onNavigateToTab: (String) -> Unit,
    onOpenProfileSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalExpressions = CurriculumRepository.usefulExpressions.size
    val totalMimicTopics = CurriculumRepository.mimicTopics.size
    val mimicAvgAccuracy = if (mimicProgress.isEmpty()) 0 else {
        mimicProgress.values.map { it.bestAccuracy }.average().roundToInt()
    }
    val bestQuizScore = quizAttempts.maxOfOrNull { it.score } ?: 0
    val completedMilestones = listOf(
        bookmarkedCount > 0,
        mimicProgress.isNotEmpty(),
        quizAttempts.isNotEmpty(),
        recordings.isNotEmpty(),
        studentProfile.checkedReflections.isNotEmpty()
    ).count { it }
    val overallProgress = completedMilestones / 5f

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner with generated artwork
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_speaking_1796802945246),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        IndigoDark.copy(alpha = 0.55f),
                                        IndigoPrimary.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = AmberAccent.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50.dp)
                            ) {
                                Text(
                                    text = "SMA KELAS XI • FASE F",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFDE68A),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .clickable(onClick = onOpenProfileSheet)
                                    .testTag("home_edit_profile_chip")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = studentProfile.className,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Column {
                            Text(
                                text = "Halo, ${studentProfile.name}!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Latihan Speaking Analytical Exposition: sampaikan opini & argumen secara runtut dan percaya diri.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { overallProgress },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = AmberAccent,
                                    trackColor = Color.White.copy(alpha = 0.25f)
                                )
                                Text(
                                    text = "${(overallProgress * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = Color(0xFFFDE68A),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Student Progress Metrics (2x2 Grid)
        item {
            Text(
                text = "Progres Belajarmu",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricStatCard(
                        icon = Icons.Rounded.BookmarkAdded,
                        iconTint = IndigoPrimary,
                        value = "$bookmarkedCount/$totalExpressions",
                        label = "Ungkapan Favorit",
                        modifier = Modifier.weight(1f)
                    )
                    MetricStatCard(
                        icon = Icons.Rounded.GraphicEq,
                        iconTint = SkySecondary,
                        value = if (mimicProgress.isEmpty()) "-" else "$mimicAvgAccuracy%",
                        label = "Akurasi Mimic (${mimicProgress.size}/$totalMimicTopics)",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricStatCard(
                        icon = Icons.Rounded.Quiz,
                        iconTint = AmberAccent,
                        value = if (quizAttempts.isEmpty()) "-" else "$bestQuizScore",
                        label = "Skor Kuis Terbaik",
                        modifier = Modifier.weight(1f)
                    )
                    MetricStatCard(
                        icon = Icons.Rounded.Mic,
                        iconTint = EmeraldSuccess,
                        value = "${recordings.size}",
                        label = "Rekaman SpeakUp",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Learning Modules
        item {
            Text(
                text = "Alur Latihan Terarah",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LearningActionCard(
                    stepBadge = "1",
                    title = "Expression Bank & Struktur",
                    subtitle = "Pelajari Thesis, Arguments, Reiteration + 20 kartu ungkapan dengan audio US/UK.",
                    icon = Icons.Rounded.MenuBook,
                    accentColor = IndigoPrimary,
                    testTag = "home_card_expressions",
                    onClick = { onNavigateToTab("expressions") }
                )
                LearningActionCard(
                    stepBadge = "2",
                    title = "Watch & Mimic (Shadowing)",
                    subtitle = "Tirukan 3 monolog isu remaja SMA & uji pelafalanmu langsung via mikrofon.",
                    icon = Icons.Rounded.RecordVoiceOver,
                    accentColor = SkySecondary,
                    testTag = "home_card_mimic",
                    onClick = { onNavigateToTab("mimic") }
                )
                LearningActionCard(
                    stepBadge = "3",
                    title = "Vocab & Pronunciation Quiz",
                    subtitle = "10 soal interaktif (teks & audio listening) berhadiah sertifikat mini digital.",
                    icon = Icons.Rounded.Quiz,
                    accentColor = AmberAccent,
                    testTag = "home_card_quiz",
                    onClick = { onNavigateToTab("quiz") }
                )
                LearningActionCard(
                    stepBadge = "4",
                    title = "SpeakUp Studio + AI Coach",
                    subtitle = "Susun kerangka argumen, rekam suara .m4a, dan dapatkan umpan balik Gemini AI.",
                    icon = Icons.Rounded.AutoAwesome,
                    accentColor = EmeraldSuccess,
                    testTag = "home_card_speakup",
                    onClick = { onNavigateToTab("speakup") }
                )
                LearningActionCard(
                    stepBadge = "5",
                    title = "Reflection Corner & Laporan Guru",
                    subtitle = "Ukur kepercayaan diri, lihat rubrik penilaian SMA, dan salin laporan ke Guru.",
                    icon = Icons.Rounded.SelfImprovement,
                    accentColor = Color(0xFF7C3AED),
                    testTag = "home_card_reflect",
                    onClick = { onNavigateToTab("reflect") }
                )
            }
        }

        // Curriculum & Developer Info Card
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tujuan Pembelajaran (Fase F)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Peserta didik mampu menyampaikan pendapat dan argumen lisan secara runtut dengan pelafalan (pronunciation) dan intonasi yang tepat terkait isu aktual.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Pengembang: Muh. Ikhsan Nur • Program 10.000 Karya Digital Guru 2026 (Dinas Pendidikan Provinsi Sulawesi Selatan)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricStatCard(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = JetBrainsMonoFamily,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LearningActionCard(
    stepBadge: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = accentColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "Tahap $stepBadge",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
