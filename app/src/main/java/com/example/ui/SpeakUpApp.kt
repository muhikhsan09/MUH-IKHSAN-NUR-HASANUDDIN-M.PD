package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.screens.ExpressionsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MimicScreen
import com.example.ui.screens.ProfileInfoSheet
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ReflectScreen
import com.example.ui.screens.SpeakUpScreen

private data class SpeakUpDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val primaryDestinations = listOf(
    SpeakUpDestination("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    SpeakUpDestination("expressions", "Expressions", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    SpeakUpDestination("mimic", "Mimic", Icons.Rounded.RecordVoiceOver, Icons.Outlined.RecordVoiceOver),
    SpeakUpDestination("quiz", "Quiz", Icons.Rounded.Quiz, Icons.Outlined.Quiz),
    SpeakUpDestination("speakup", "SpeakUp", Icons.Rounded.Mic, Icons.Outlined.Mic)
)

private val reflectDestination = SpeakUpDestination(
    route = "reflect",
    label = "Reflect",
    selectedIcon = Icons.Rounded.SelfImprovement,
    unselectedIcon = Icons.Outlined.SelfImprovement
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeakUpApp(viewModel: SpeakUpViewModel = viewModel()) {
    var currentRoute by remember { mutableStateOf("home") }
    var showProfileSheet by remember { mutableStateOf(false) }

    // Ensure hardware back returns to Home from secondary tabs
    BackHandler(enabled = currentRoute != "home") {
        currentRoute = "home"
    }

    val studentProfile by viewModel.studentProfile.collectAsStateWithLifecycle()
    val bookmarkedIds by viewModel.bookmarkedIds.collectAsStateWithLifecycle()
    val mimicProgress by viewModel.mimicProgress.collectAsStateWithLifecycle()
    val quizAttempts by viewModel.quizAttempts.collectAsStateWithLifecycle()
    val recordings by viewModel.recordings.collectAsStateWithLifecycle()

    val expressionFilter by viewModel.expressionFilter.collectAsStateWithLifecycle()
    val useUkAccent by viewModel.useUkAccent.collectAsStateWithLifecycle()
    val speechRate by viewModel.speechRate.collectAsStateWithLifecycle()
    val isTtsSpeaking by viewModel.ttsManager.isSpeaking.collectAsStateWithLifecycle()
    val activeUtteranceId by viewModel.ttsManager.activeUtteranceId.collectAsStateWithLifecycle()
    val activeSentenceIndex by viewModel.ttsManager.activeSentenceIndex.collectAsStateWithLifecycle()

    val selectedMimicTopicIndex by viewModel.selectedMimicTopicIndex.collectAsStateWithLifecycle()
    val showTranslation by viewModel.showIndonesianTranslation.collectAsStateWithLifecycle()
    val practicingSentenceIndex by viewModel.practicingSentenceIndex.collectAsStateWithLifecycle()
    val pronunciationResult by viewModel.pronunciationResult.collectAsStateWithLifecycle()

    val isListening by viewModel.speechManager.isListening.collectAsStateWithLifecycle()
    val partialSpeechText by viewModel.speechManager.partialText.collectAsStateWithLifecycle()
    val speechError by viewModel.speechManager.errorMessage.collectAsStateWithLifecycle()

    val quizIndex by viewModel.quizIndex.collectAsStateWithLifecycle()
    val selectedOption by viewModel.selectedOption.collectAsStateWithLifecycle()
    val isAnswerSubmitted by viewModel.isAnswerSubmitted.collectAsStateWithLifecycle()
    val quizCorrectCount by viewModel.quizCorrectCount.collectAsStateWithLifecycle()
    val isQuizFinished by viewModel.isQuizFinished.collectAsStateWithLifecycle()
    val timerEnabled by viewModel.timerEnabled.collectAsStateWithLifecycle()
    val secondsRemaining by viewModel.secondsRemaining.collectAsStateWithLifecycle()

    val selectedPromptIndex by viewModel.selectedPromptIndex.collectAsStateWithLifecycle()
    val draftNote by viewModel.draftOutlineNote.collectAsStateWithLifecycle()
    val transcriptDraft by viewModel.speechTranscriptDraft.collectAsStateWithLifecycle()
    val isRecording by viewModel.audioManager.isRecording.collectAsStateWithLifecycle()
    val isPaused by viewModel.audioManager.isPaused.collectAsStateWithLifecycle()
    val elapsedSeconds by viewModel.audioManager.elapsedSeconds.collectAsStateWithLifecycle()
    val waveformLevels by viewModel.audioManager.waveformLevels.collectAsStateWithLifecycle()
    val recorderError by viewModel.audioManager.recorderError.collectAsStateWithLifecycle()
    val playingFilePath by viewModel.audioManager.playingFilePath.collectAsStateWithLifecycle()
    val playbackProgress by viewModel.audioManager.playbackProgress.collectAsStateWithLifecycle()
    val aiCoachState by viewModel.aiCoachState.collectAsStateWithLifecycle()

    val currentTitle = when (currentRoute) {
        "home" -> "SpeakUp SMA"
        "expressions" -> "Expression Bank"
        "mimic" -> "Watch & Mimic"
        "quiz" -> "Vocab & Pronunciation Quiz"
        "speakup" -> "SpeakUp Studio"
        "reflect" -> "Reflection Corner"
        else -> "SpeakUp SMA"
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(modifier = Modifier.weight(0.2f))
                    (primaryDestinations + reflectDestination).forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentRoute = dest.route },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = { Text(dest.label) }
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = currentTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        actions = {
                            if (!useRail) {
                                IconButton(
                                    onClick = { currentRoute = "reflect" },
                                    modifier = Modifier.testTag("topbar_reflect_button")
                                ) {
                                    Icon(
                                        imageVector = if (currentRoute == "reflect") {
                                            Icons.Rounded.SelfImprovement
                                        } else {
                                            Icons.Outlined.SelfImprovement
                                        },
                                        contentDescription = stringResource(R.string.cd_reflect_corner),
                                        tint = if (currentRoute == "reflect") {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showProfileSheet = true },
                                modifier = Modifier.testTag("topbar_profile_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = stringResource(R.string.cd_profile_info),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            primaryDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentRoute = dest.route },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) },
                                    modifier = Modifier.testTag("bottom_nav_${dest.route}")
                                )
                            }
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.background
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp)
                    ) {
                        when (currentRoute) {
                            "home" -> HomeScreen(
                                studentProfile = studentProfile,
                                bookmarkedCount = bookmarkedIds.size,
                                mimicProgress = mimicProgress,
                                quizAttempts = quizAttempts,
                                recordings = recordings,
                                onNavigateToTab = { currentRoute = it },
                                onOpenProfileSheet = { showProfileSheet = true }
                            )

                            "expressions" -> ExpressionsScreen(
                                selectedFilter = expressionFilter,
                                bookmarkedIds = bookmarkedIds,
                                useUkAccent = useUkAccent,
                                speechRate = speechRate,
                                isSpeaking = isTtsSpeaking,
                                activeUtteranceId = activeUtteranceId,
                                onFilterChange = viewModel::setExpressionFilter,
                                onToggleAccent = viewModel::toggleAccent,
                                onToggleRate = viewModel::toggleSpeechRate,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onSpeak = viewModel::speakText,
                                onStopSpeaking = viewModel::stopSpeaking
                            )

                            "mimic" -> MimicScreen(
                                selectedTopicIndex = selectedMimicTopicIndex,
                                mimicProgress = mimicProgress,
                                showTranslation = showTranslation,
                                speechRate = speechRate,
                                useUkAccent = useUkAccent,
                                isTtsSpeaking = isTtsSpeaking,
                                activeSentenceIndex = activeSentenceIndex,
                                practicingSentenceIndex = practicingSentenceIndex,
                                isListening = isListening,
                                partialSpeechText = partialSpeechText,
                                speechError = speechError,
                                isSpeechRecognizerAvailable = viewModel.speechManager.isAvailable,
                                pronunciationResult = pronunciationResult,
                                onSelectTopic = viewModel::selectMimicTopic,
                                onToggleTranslation = viewModel::toggleTranslationVisibility,
                                onToggleRate = viewModel::toggleSpeechRate,
                                onToggleAccent = viewModel::toggleAccent,
                                onPlayFullMonologue = viewModel::playFullMimicMonologue,
                                onStopTts = viewModel::stopSpeaking,
                                onSpeakSingleSentence = viewModel::speakText,
                                onSelectSentenceForPractice = viewModel::selectMimicSentenceForPractice,
                                onStartVoiceCheck = {
                                    viewModel.speechManager.startListening { spoken ->
                                        viewModel.evaluateMimicPronunciation(spoken)
                                    }
                                },
                                onStopVoiceCheck = { viewModel.speechManager.stopListening() },
                                onManualEvaluate = viewModel::evaluateMimicPronunciation
                            )

                            "quiz" -> QuizScreen(
                                quizIndex = quizIndex,
                                selectedOption = selectedOption,
                                isAnswerSubmitted = isAnswerSubmitted,
                                correctCount = quizCorrectCount,
                                isQuizFinished = isQuizFinished,
                                timerEnabled = timerEnabled,
                                secondsRemaining = secondsRemaining,
                                studentProfile = studentProfile,
                                quizAttempts = quizAttempts,
                                onToggleTimer = viewModel::toggleQuizTimer,
                                onSelectOption = viewModel::selectQuizOption,
                                onSubmitAnswer = viewModel::submitQuizAnswer,
                                onNextQuestion = viewModel::nextQuizQuestion,
                                onRestartQuiz = viewModel::restartQuiz,
                                onPlayAudioPrompt = viewModel::speakText
                            )

                            "speakup" -> SpeakUpScreen(
                                selectedPromptIndex = selectedPromptIndex,
                                draftNote = draftNote,
                                transcriptDraft = transcriptDraft,
                                isRecording = isRecording,
                                isPaused = isPaused,
                                elapsedSeconds = elapsedSeconds,
                                waveformLevels = waveformLevels,
                                recorderError = recorderError,
                                isDictating = isListening,
                                dictationError = speechError,
                                recordings = recordings,
                                playingFilePath = playingFilePath,
                                playbackProgress = playbackProgress,
                                aiCoachState = aiCoachState,
                                onSelectPrompt = viewModel::selectSpeakUpPrompt,
                                onDraftNoteChange = viewModel::updateDraftOutlineNote,
                                onTranscriptDraftChange = viewModel::updateSpeechTranscriptDraft,
                                onStartRecording = { viewModel.audioManager.startRecording() },
                                onPauseOrResumeRecording = { viewModel.audioManager.pauseOrResume() },
                                onStopAndSaveRecording = viewModel::stopAndSaveRecording,
                                onStartDictation = {
                                    viewModel.speechManager.startListening { dictated ->
                                        viewModel.appendDictatedTranscript(dictated)
                                    }
                                },
                                onStopDictation = { viewModel.speechManager.stopListening() },
                                onTogglePlayback = { viewModel.audioManager.togglePlayback(it) },
                                onShareRecording = { path, title ->
                                    viewModel.audioManager.shareRecording(path, title)
                                },
                                onDeleteRecording = viewModel::deleteRecording,
                                onAnalyzeWithAiCoach = { rec ->
                                    val overrideText = if (rec.transcript.isBlank() && transcriptDraft.isNotBlank()) {
                                        transcriptDraft
                                    } else {
                                        null
                                    }
                                    viewModel.requestAiCoachEvaluation(rec, overrideText)
                                }
                            )

                            "reflect" -> ReflectScreen(
                                studentProfile = studentProfile,
                                teacherReportText = viewModel.buildTeacherProgressReport(),
                                onConfidenceBeforeChange = viewModel::updateConfidenceBefore,
                                onConfidenceAfterChange = viewModel::updateConfidenceAfter,
                                onToggleChecklistItem = viewModel::toggleReflectionItem,
                                onReflectionNoteChange = viewModel::updateReflectionNote
                            )
                        }
                    }
                }
            }
        }
    }

    if (showProfileSheet) {
        ProfileInfoSheet(
            profile = studentProfile,
            onSaveProfile = viewModel::updateProfileIdentity,
            onDismiss = { showProfileSheet = false }
        )
    }
}
