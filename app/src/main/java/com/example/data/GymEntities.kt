package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val heightCm: Double,
    val weightKg: Double,
    val age: Int,
    val activityLevel: String, // "LOW" (قليل النشاط), "MEDIUM" (نشاط متوسط), "HIGH" (نشط جداً)
    val targetWeightKg: Double,
    val dailyCalorieTarget: Int,
    val dailyProteinTarget: Int,
    val dailyCarbsTarget: Int,
    val dailyFatTarget: Int,
    val isCompleted: Boolean = false
)

@Entity(tableName = "daily_log")
data class DailyLog(
    @PrimaryKey val date: String, // Format: YYYY-MM-DD
    val caloriesConsumed: Int = 0,
    val proteinConsumed: Int = 0,
    val carbsConsumed: Int = 0,
    val fatConsumed: Int = 0,
    val waterMl: Int = 0
)

@Entity(tableName = "weight_log")
data class WeightLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // Format: YYYY-MM-DD
    val weightKg: Double
)

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val nameAr: String,
    val categoryAr: String,
    val machineAr: String,
    val descriptionAr: String,
    val sets: Int,
    val reps: String,
    val restSeconds: Int,
    val splitDayId: Int, // Maps to workout day ID (e.g. 1, 2, 4, 5)
    val difficultyAr: String = "مبتدئ"
)

@Entity(tableName = "workout_splits")
data class WorkoutSplitEntity(
    @PrimaryKey val dayId: Int, // 1 to 7 (e.g., 1 = Saturday, 2 = Sunday... 7 = Friday)
    val dayNameAr: String,
    val workoutTitleAr: String,
    val isRestDay: Boolean
)

@Entity(tableName = "community_posts")
data class CommunityPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val userLiked: Boolean = false
)

@Entity(tableName = "coach_messages")
data class CoachMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // "user" or "coach"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
