package com.example.data.model

enum class ExpressionCategory(val label: String, val indonesianLabel: String) {
    OPINION("Stating an Opinion", "Menyampaikan Pendapat"),
    ARGUMENTS("Presenting Arguments", "Menyajikan Argumen"),
    AGREE_DISAGREE("Agreeing & Disagreeing", "Setuju & Tidak Setuju Sopan"),
    CONCLUDING("Concluding / Reiteration", "Kesimpulan & Penegasan")
}

data class ExpositionStructurePart(
    val id: String,
    val title: String,
    val indonesianTitle: String,
    val description: String,
    val example: String,
    val badgeColorKey: String
)

data class UsefulExpression(
    val id: String,
    val category: ExpressionCategory,
    val phrase: String,
    val exampleSentence: String,
    val indonesianMeaning: String,
    val pronunciationTip: String
)

data class MimicSentence(
    val id: String,
    val english: String,
    val indonesian: String
)

data class MimicTopic(
    val id: String,
    val number: Int,
    val title: String,
    val indonesianTitle: String,
    val durationLabel: String,
    val focusTag: String,
    val sentences: List<MimicSentence>
)

enum class QuizQuestionType {
    TEXT_MCQ,
    AUDIO_MCQ
}

data class QuizQuestion(
    val id: String,
    val type: QuizQuestionType,
    val categoryLabel: String,
    val prompt: String,
    val audioText: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class SpeakUpPrompt(
    val id: String,
    val title: String,
    val indonesianTopic: String,
    val promptQuestion: String,
    val thesisGuide: String,
    val argument1Guide: String,
    val argument2Guide: String,
    val conclusionGuide: String,
    val suggestedExpressions: List<String>
)

data class PronunciationWordResult(
    val word: String,
    val isMatched: Boolean
)

data class PronunciationCheckResult(
    val accuracyPercent: Int,
    val recognizedText: String,
    val wordResults: List<PronunciationWordResult>,
    val feedbackMessage: String
)

data class SpeakingRubricCriterion(
    val id: String,
    val title: String,
    val weightLabel: String,
    val level4: String,
    val level3: String,
    val level2: String,
    val level1: String
)

data class AiCoachFeedback(
    val overallScore: Int,
    val wpm: Int,
    val fluencyStatus: String,
    val structureFeedback: String,
    val detectedExpressions: List<String>,
    val pronunciationAndDelivery: String,
    val improvementTips: List<String>,
    val encouragement: String
)

data class StudentProfile(
    val name: String = "Siswa Kelas XI",
    val className: String = "XI Merdeka 1",
    val confidenceBefore: Int = 3,
    val confidenceAfter: Int = 4,
    val checkedReflections: Set<String> = emptySet(),
    val reflectionNote: String = ""
)
