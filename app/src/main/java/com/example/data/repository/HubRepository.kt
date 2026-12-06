package com.example.data.repository

import com.example.data.catalog.NextGenCatalog
import com.example.data.local.AiInteractionDao
import com.example.data.local.AiInteractionEntity
import com.example.data.local.CourseProgressDao
import com.example.data.local.CourseProgressEntity
import com.example.data.local.ExperimentDao
import com.example.data.local.ExperimentEntity
import com.example.data.local.StudentProfileDao
import com.example.data.local.StudentProfileEntity
import com.example.model.AiToolType
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class HubRepository(
    private val studentProfileDao: StudentProfileDao,
    private val courseProgressDao: CourseProgressDao,
    private val experimentDao: ExperimentDao,
    private val aiInteractionDao: AiInteractionDao,
    val aiRepository: AiRepository
) {
    val activeProfile: Flow<StudentProfileEntity?> = studentProfileDao.observeActiveProfile()
    val allProfiles: Flow<List<StudentProfileEntity>> = studentProfileDao.observeAllProfiles()
    val courseProgress: Flow<List<CourseProgressEntity>> = courseProgressDao.observeAllProgress()
    val experiments: Flow<List<ExperimentEntity>> = experimentDao.observeExperiments()
    val recentToolOutputs: Flow<List<AiInteractionEntity>> = aiInteractionDao.observeRecentToolOutputs()

    fun observeChatMessages(): Flow<List<AiInteractionEntity>> =
        aiInteractionDao.observeChannel("CHAT")

    suspend fun ensureSeeded() {
        if (experimentDao.count() == 0) {
            experimentDao.insertAll(NextGenCatalog.seedExperiments())
        }
        if (studentProfileDao.getActiveProfileOnce() == null) {
            studentProfileDao.upsertProfile(
                StudentProfileEntity(
                    fullName = "Aarav Reddy",
                    email = "aarav@nextgenai.dev",
                    role = "Student",
                    preferredLanguage = "EN",
                    isActive = true,
                    xpPoints = 240,
                    streakDays = 4
                )
            )
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        ensureSeeded()
        studentProfileDao.updateActiveLanguage(language.code)
    }

    suspend fun registerOrSignInStudent(
        fullName: String,
        email: String,
        role: String,
        language: AppLanguage
    ): Result<Unit> {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim()
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Name must be at least 2 characters."))
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        val existing = studentProfileDao.findByEmail(cleanEmail)
        studentProfileDao.deactivateAll()
        if (existing != null) {
            studentProfileDao.upsertProfile(
                existing.copy(
                    fullName = cleanName,
                    role = role,
                    preferredLanguage = language.code,
                    isActive = true
                )
            )
        } else {
            studentProfileDao.upsertProfile(
                StudentProfileEntity(
                    fullName = cleanName,
                    email = cleanEmail,
                    role = role,
                    preferredLanguage = language.code,
                    isActive = true,
                    xpPoints = 150,
                    streakDays = 1
                )
            )
        }
        return Result.success(Unit)
    }

    suspend fun switchProfile(profileId: Int) {
        studentProfileDao.deactivateAll()
        studentProfileDao.activateProfile(profileId)
    }

    suspend fun toggleLessonCompletion(courseId: String, lessonId: String) {
        val existing = courseProgressDao.getProgressOnce(courseId)
            ?: CourseProgressEntity(courseId = courseId)
        val currentSet = existing.completedLessonIds
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toMutableSet()

        val added = if (currentSet.contains(lessonId)) {
            currentSet.remove(lessonId)
            false
        } else {
            currentSet.add(lessonId)
            true
        }

        courseProgressDao.upsertProgress(
            existing.copy(
                completedLessonIds = currentSet.joinToString(","),
                updatedAt = System.currentTimeMillis()
            )
        )
        if (added) {
            studentProfileDao.addXpToActive(35)
        }
    }

    suspend fun submitQuizScore(courseId: String, scorePercent: Int) {
        val existing = courseProgressDao.getProgressOnce(courseId)
            ?: CourseProgressEntity(courseId = courseId)
        val passed = scorePercent >= 70
        val earnedCert = existing.certificateEarned || passed
        val certCode = if (earnedCert && existing.certificateCode.isBlank()) {
            "NGAI-${courseId.take(4).uppercase()}-${UUID.randomUUID().toString().take(6).uppercase()}"
        } else {
            existing.certificateCode
        }
        courseProgressDao.upsertProgress(
            existing.copy(
                quizScore = maxOf(existing.quizScore, scorePercent),
                certificateEarned = earnedCert,
                certificateCode = certCode,
                updatedAt = System.currentTimeMillis()
            )
        )
        if (passed) {
            studentProfileDao.addXpToActive(100)
        } else {
            studentProfileDao.addXpToActive(20)
        }
    }

    suspend fun toggleExperimentBookmark(id: String, current: Boolean) {
        experimentDao.setBookmarked(id, !current)
    }

    suspend fun cycleExperimentStatus(id: String, currentStatus: String) {
        val next = when (currentStatus) {
            "Exploring" -> "Prototyping"
            "Prototyping" -> "Completed"
            else -> "Exploring"
        }
        experimentDao.setStatus(id, next)
    }

    suspend fun addCustomExperiment(
        title: String,
        summary: String,
        category: String,
        difficulty: String,
        techStack: String
    ): Result<Unit> {
        val cleanTitle = title.trim()
        val cleanSummary = summary.trim()
        if (cleanTitle.length < 3 || cleanSummary.length < 5) {
            return Result.failure(IllegalArgumentException("Provide a title and brief description."))
        }
        val entity = ExperimentEntity(
            id = "user_${UUID.randomUUID().toString().take(8)}",
            titleEn = cleanTitle,
            titleTe = cleanTitle,
            summaryEn = cleanSummary,
            summaryTe = cleanSummary,
            category = category,
            difficulty = difficulty,
            status = "Exploring",
            bookmarked = true,
            isUserCreated = true,
            techStack = techStack.ifBlank { "Python · NextGen AI" }
        )
        experimentDao.upsert(entity)
        studentProfileDao.addXpToActive(50)
        return Result.success(Unit)
    }

    suspend fun deleteCustomExperiment(id: String) {
        experimentDao.deleteUserExperiment(id)
    }

    suspend fun sendAssistantMessage(prompt: String, language: AppLanguage): AiResponse {
        val clean = prompt.trim()
        if (clean.isEmpty()) return AiResponse.Error("Prompt cannot be empty")
        aiInteractionDao.insert(
            AiInteractionEntity(
                channel = "CHAT",
                role = "USER",
                language = language.code,
                prompt = clean,
                content = clean,
                isSamplePreview = false
            )
        )
        val result = aiRepository.sendChatMessage(clean, language)
        if (result is AiResponse.Success) {
            aiInteractionDao.insert(
                AiInteractionEntity(
                    channel = "CHAT",
                    role = "ASSISTANT",
                    language = language.code,
                    prompt = clean,
                    content = result.content,
                    isSamplePreview = result.isSamplePreview
                )
            )
            studentProfileDao.addXpToActive(10)
        }
        return result
    }

    suspend fun clearChatHistory() {
        aiInteractionDao.clearChannel("CHAT")
    }

    suspend fun runAiTool(tool: AiToolType, prompt: String, language: AppLanguage): AiResponse {
        val result = aiRepository.runTool(tool, prompt, language)
        if (result is AiResponse.Success) {
            aiInteractionDao.insert(
                AiInteractionEntity(
                    channel = tool.channel,
                    role = "ASSISTANT",
                    language = language.code,
                    prompt = prompt.trim(),
                    content = result.content,
                    isSamplePreview = result.isSamplePreview
                )
            )
            studentProfileDao.addXpToActive(15)
        }
        return result
    }
}
