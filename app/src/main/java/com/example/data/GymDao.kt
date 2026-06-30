package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GymDao {

    // --- User Profile ---
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    // --- Daily Logs ---
    @Query("SELECT * FROM daily_log WHERE date = :date")
    fun getDailyLog(date: String): Flow<DailyLog?>

    @Query("SELECT * FROM daily_log WHERE date = :date")
    suspend fun getDailyLogValue(date: String): DailyLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyLog(log: DailyLog)

    // --- Weight Logs ---
    @Query("SELECT * FROM weight_log ORDER BY date ASC")
    fun getAllWeightLogs(): Flow<List<WeightLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLog(log: WeightLog)

    // --- Exercises ---
    @Query("SELECT * FROM exercises WHERE splitDayId = :dayId")
    fun getExercisesForDay(dayId: Int): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises")
    fun getAllExercises(): Flow<List<ExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<ExerciseEntity>)

    // --- Workout Splits ---
    @Query("SELECT * FROM workout_splits ORDER BY dayId ASC")
    fun getWorkoutSplits(): Flow<List<WorkoutSplitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutSplits(splits: List<WorkoutSplitEntity>)

    // --- Community Posts ---
    @Query("SELECT * FROM community_posts ORDER BY timestamp DESC")
    fun getCommunityPosts(): Flow<List<CommunityPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunityPost(post: CommunityPostEntity)

    @Update
    suspend fun updateCommunityPost(post: CommunityPostEntity)

    // --- Personal Trainer Coach Chat ---
    @Query("SELECT * FROM coach_messages ORDER BY timestamp ASC")
    fun getCoachMessages(): Flow<List<CoachMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoachMessage(message: CoachMessageEntity)

    @Query("DELETE FROM coach_messages")
    suspend fun clearCoachMessages()
}
