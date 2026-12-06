package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "student_profiles")
data class StudentProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val email: String,
    val role: String, // Student, Developer, Creator, Business
    val preferredLanguage: String = "EN",
    val isActive: Boolean = true,
    val xpPoints: Int = 120,
    val streakDays: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "course_progress")
data class CourseProgressEntity(
    @PrimaryKey val courseId: String,
    val completedLessonIds: String = "",
    val quizScore: Int = -1,
    val certificateEarned: Boolean = false,
    val certificateCode: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "innovation_experiments")
data class ExperimentEntity(
    @PrimaryKey val id: String,
    val titleEn: String,
    val titleTe: String,
    val summaryEn: String,
    val summaryTe: String,
    val category: String, // Project Idea, Experiment, Research, Resource
    val difficulty: String, // Beginner, Intermediate, Advanced
    val status: String, // Exploring, Prototyping, Completed
    val bookmarked: Boolean = false,
    val isUserCreated: Boolean = false,
    val techStack: String = "Python · TensorFlow",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_interactions")
data class AiInteractionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val channel: String, // CHAT, TOOL_TEXT, TOOL_CODE, TOOL_IMAGE, TOOL_STUDY, TOOL_CONTENT
    val role: String, // USER, ASSISTANT
    val language: String, // EN, TE
    val prompt: String,
    val content: String,
    val isSamplePreview: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)
