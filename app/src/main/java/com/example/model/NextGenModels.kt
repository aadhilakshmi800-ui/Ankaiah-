package com.example.model

enum class AppLanguage(val code: String, val displayLabel: String) {
    EN("EN", "English"),
    TE("TE", "తెలుగు")
}

data class BiText(
    val en: String,
    val te: String
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.EN -> en
        AppLanguage.TE -> te
    }
}

enum class NextGenTab(
    val label: BiText
) {
    HUB(BiText("Hub", "హబ్")),
    AI_STUDIO(BiText("AI Studio", "AI స్టూడియో")),
    ACADEMY(BiText("Academy", "అకాడమీ")),
    LAB(BiText("Lab", "ల్యాబ్")),
    DASHBOARD(BiText("Dashboard", "డాష్‌బోర్డ్"))
}

enum class AiToolType(
    val channel: String,
    val title: BiText,
    val subtitle: BiText,
    val hint: BiText
) {
    TEXT_GENERATOR(
        channel = "TOOL_TEXT",
        title = BiText("AI Text Generator", "AI టెక్స్ట్ జనరేటర్"),
        subtitle = BiText("Articles, summaries & structured copy", "వ్యాసాలు, సారాంశాలు & కంటెంట్"),
        hint = BiText("e.g., Write an intro on Quantum AI...", "ఉదా: క్వాంటం AI గురించి పరిచయం రాయండి...")
    ),
    CODE_ASSISTANT(
        channel = "TOOL_CODE",
        title = BiText("AI Code Assistant", "AI కోడ్ అసిస్టెంట్"),
        subtitle = BiText("Python, Kotlin & ML pipeline snippets", "పైథాన్, కోట్లిన్ & ML కోడ్ సహాయం"),
        hint = BiText("e.g., Build a PyTorch neural layer...", "ఉదా: పైథాన్‌లో న్యూరల్ నెట్‌వర్క్ కోడ్ రాయండి...")
    ),
    IMAGE_GENERATOR(
        channel = "TOOL_IMAGE",
        title = BiText("AI Image Prompt Studio", "AI ఇమేజ్ ప్రాంప్ట్ స్టూడియో"),
        subtitle = BiText("Visual concept specs & style blueprints", "దృశ్య రూపకల్పన & స్టైల్ బ్లూప్రింట్స్"),
        hint = BiText("e.g., 3D cyberpunk AI robotics lab...", "ఉదా: 3D ఫ్యూచరిస్టిక్ AI రోబోటిక్స్ ల్యాబ్...")
    ),
    STUDY_ASSISTANT(
        channel = "TOOL_STUDY",
        title = BiText("AI Study Assistant", "AI స్టడీ అసిస్టెంట్"),
        subtitle = BiText("Simple explanations, flashcards & revision", "సులభమైన వివరణలు & రివిజన్ నోట్స్"),
        hint = BiText("e.g., Explain Backpropagation simply...", "ఉదా: బ్యాక్‌ప్రొపగేషన్‌ను సులభంగా వివరించండి...")
    ),
    CONTENT_CREATOR(
        channel = "TOOL_CONTENT",
        title = BiText("AI Content Creator", "AI కంటెంట్ క్రియేటర్"),
        subtitle = BiText("Tech scripts, posts & pitch decks", "టెక్ స్క్రిప్ట్‌లు, పోస్ట్‌లు & పిచ్‌లు"),
        hint = BiText("e.g., LinkedIn post on Agentic AI...", "ఉదా: AI ఏజెంట్లపై ఒక పోస్ట్ తయారు చేయండి...")
    )
}

enum class CourseLevel(val label: BiText) {
    BEGINNER(BiText("Beginner", "ప్రారంభం")),
    INTERMEDIATE(BiText("Intermediate", "మధ్యస్థం")),
    ADVANCED(BiText("Advanced", "అధునాతనం"))
}

data class LessonItem(
    val id: String,
    val title: BiText,
    val durationMinutes: Int,
    val summary: BiText,
    val codeSnippet: String? = null
)

data class QuizQuestion(
    val id: String,
    val prompt: BiText,
    val options: List<BiText>,
    val correctIndex: Int
)

data class CourseItem(
    val id: String,
    val title: BiText,
    val category: BiText,
    val level: CourseLevel,
    val description: BiText,
    val lessons: List<LessonItem>,
    val quiz: List<QuizQuestion>
)

data class DevGuideItem(
    val id: String,
    val title: BiText,
    val tag: String,
    val summary: BiText,
    val codeExample: String
)

data class AiModelSpec(
    val name: String,
    val family: String,
    val latencyTier: BiText,
    val bestFor: BiText,
    val contextWindow: String
)
