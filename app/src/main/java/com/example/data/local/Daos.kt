package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentProfileDao {
    @Query("SELECT * FROM student_profiles ORDER BY createdAt DESC")
    fun observeAllProfiles(): Flow<List<StudentProfileEntity>>

    @Query("SELECT * FROM student_profiles WHERE isActive = 1 LIMIT 1")
    fun observeActiveProfile(): Flow<StudentProfileEntity?>

    @Query("SELECT * FROM student_profiles WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveProfileOnce(): StudentProfileEntity?

    @Query("SELECT * FROM student_profiles WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findByEmail(email: String): StudentProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: StudentProfileEntity): Long

    @Query("UPDATE student_profiles SET isActive = 0")
    suspend fun deactivateAll()

    @Query("UPDATE student_profiles SET isActive = 1 WHERE id = :profileId")
    suspend fun activateProfile(profileId: Int)

    @Query("UPDATE student_profiles SET preferredLanguage = :langCode WHERE isActive = 1")
    suspend fun updateActiveLanguage(langCode: String)

    @Query("UPDATE student_profiles SET xpPoints = xpPoints + :delta WHERE isActive = 1")
    suspend fun addXpToActive(delta: Int)
}

@Dao
interface CourseProgressDao {
    @Query("SELECT * FROM course_progress")
    fun observeAllProgress(): Flow<List<CourseProgressEntity>>

    @Query("SELECT * FROM course_progress WHERE courseId = :courseId LIMIT 1")
    suspend fun getProgressOnce(courseId: String): CourseProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: CourseProgressEntity)
}

@Dao
interface ExperimentDao {
    @Query("SELECT * FROM innovation_experiments ORDER BY bookmarked DESC, createdAt DESC")
    fun observeExperiments(): Flow<List<ExperimentEntity>>

    @Query("SELECT COUNT(*) FROM innovation_experiments")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ExperimentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ExperimentEntity)

    @Query("UPDATE innovation_experiments SET bookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: String, bookmarked: Boolean)

    @Query("UPDATE innovation_experiments SET status = :status WHERE id = :id")
    suspend fun setStatus(id: String, status: String)

    @Query("DELETE FROM innovation_experiments WHERE id = :id AND isUserCreated = 1")
    suspend fun deleteUserExperiment(id: String)
}

@Dao
interface AiInteractionDao {
    @Query("SELECT * FROM ai_interactions WHERE channel = :channel ORDER BY timestamp ASC")
    fun observeChannel(channel: String): Flow<List<AiInteractionEntity>>

    @Query("SELECT * FROM ai_interactions WHERE channel != 'CHAT' ORDER BY timestamp DESC LIMIT 20")
    fun observeRecentToolOutputs(): Flow<List<AiInteractionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(interaction: AiInteractionEntity): Long

    @Query("DELETE FROM ai_interactions WHERE channel = :channel")
    suspend fun clearChannel(channel: String)
}
