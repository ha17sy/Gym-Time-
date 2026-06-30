package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class GymViewModel(
    application: Application,
    private val repository: GymRepository
) : AndroidViewModel(application) {

    // Helper to get today's date string
    val todayDateString: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // --- State Flows ---
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val weightLogs: StateFlow<List<WeightLog>> = repository.weightLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workoutSplits: StateFlow<List<WorkoutSplitEntity>> = repository.workoutSplits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val communityPosts: StateFlow<List<CommunityPostEntity>> = repository.communityPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val coachMessages: StateFlow<List<CoachMessageEntity>> = repository.coachMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Live daily nutrition log for today
    private val _todayLog = MutableStateFlow<DailyLog?>(null)
    val todayLog: StateFlow<DailyLog?> = _todayLog.asStateFlow()

    // Selected day for workout splits details
    private val _selectedDayId = MutableStateFlow(1) // Defaults to Saturday (1)
    val selectedDayId: StateFlow<Int> = _selectedDayId.asStateFlow()

    // Exercises for the selected day
    val selectedDayExercises: StateFlow<List<ExerciseEntity>> = _selectedDayId
        .flatMapLatest { dayId -> repository.getExercisesForDay(dayId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Coach chatbot states
    private val _isCoachTyping = MutableStateFlow(false)
    val isCoachTyping: StateFlow<Boolean> = _isCoachTyping.asStateFlow()

    // Onboarding UI state
    private val _isOnboardingSaving = MutableStateFlow(false)
    val isOnboardingSaving: StateFlow<Boolean> = _isOnboardingSaving.asStateFlow()

    init {
        // Prepopulate db and load today's log
        viewModelScope.launch {
            repository.prepopulateDatabaseIfNeeded()
            loadTodayLog()
            
            // Adjust selectedDayId based on today's real day of week if possible,
            // or default to 1 (Saturday). In Arabic system Saturday = 1.
            val calendar = Calendar.getInstance()
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) // Sunday = 1, Monday = 2 ... Saturday = 7
            // Translate Calendar Day to our Split Day (1=Sat, 2=Sun, 3=Mon, 4=Tue, 5=Wed, 6=Thu, 7=Fri)
            val mappedDay = when (dayOfWeek) {
                Calendar.SATURDAY -> 1
                Calendar.SUNDAY -> 2
                Calendar.MONDAY -> 3
                Calendar.TUESDAY -> 4
                Calendar.WEDNESDAY -> 5
                Calendar.THURSDAY -> 6
                Calendar.FRIDAY -> 7
                else -> 1
            }
            _selectedDayId.value = mappedDay
        }
    }

    fun loadTodayLog() {
        viewModelScope.launch {
            val date = todayDateString
            val log = repository.getDailyLogValue(date) ?: DailyLog(date = date)
            _todayLog.value = log
        }
    }

    fun selectWorkoutDay(dayId: Int) {
        _selectedDayId.value = dayId
    }

    // --- Actions ---

    fun saveProfile(
        name: String,
        heightCm: Double,
        weightKg: Double,
        age: Int,
        activityLevel: String,
        targetWeightKg: Double
    ) {
        viewModelScope.launch {
            _isOnboardingSaving.value = true
            
            // Scientific Calorie Calculation for Muscle Building (Bulking): Mifflin-St Jeor
            // BMR (Men) = 10 * weight + 6.25 * height - 5 * age + 5
            val bmr = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age) + 5.0
            
            val activityFactor = when (activityLevel) {
                "LOW" -> 1.2        // Sedentary / Little exercise
                "MEDIUM" -> 1.375   // Moderate exercise 3-5 days/week
                "HIGH" -> 1.55      // Heavy exercise 6-7 days/week
                else -> 1.375
            }
            
            val tdee = bmr * activityFactor
            
            // Precise Surplus for Clean Bulking (التضخيم النظيف لتفادي تراكم الدهون)
            val surplus = 400.0
            val dailyCalorieTarget = (tdee + surplus).toInt()
            
            // Macronutrients calculations:
            // 1. Protein: 2.2 grams per kg of bodyweight (1g = 4 kcal)
            val proteinTarget = (weightKg * 2.2).toInt()
            // 2. Fat: 25% of total calorie intake (1g = 9 kcal)
            val fatTarget = ((dailyCalorieTarget * 0.25) / 9.0).toInt()
            // 3. Carbohydrates: Remaining calories (1g = 4 kcal)
            val carbsTarget = ((dailyCalorieTarget - (proteinTarget * 4) - (fatTarget * 9)) / 4.0).toInt()

            val profile = UserProfile(
                name = name,
                heightCm = heightCm,
                weightKg = weightKg,
                age = age,
                activityLevel = activityLevel,
                targetWeightKg = targetWeightKg,
                dailyCalorieTarget = dailyCalorieTarget,
                dailyProteinTarget = proteinTarget,
                dailyCarbsTarget = carbsTarget,
                dailyFatTarget = fatTarget,
                isCompleted = true
            )

            repository.saveUserProfile(profile)
            
            // Log initial weight
            repository.logWeight(WeightLog(date = todayDateString, weightKg = weightKg))
            
            _isOnboardingSaving.value = false
        }
    }

    fun logFood(calories: Int, protein: Int, carbs: Int, fat: Int) {
        viewModelScope.launch {
            val date = todayDateString
            val currentLog = _todayLog.value ?: DailyLog(date = date)
            val updatedLog = currentLog.copy(
                caloriesConsumed = currentLog.caloriesConsumed + calories,
                proteinConsumed = currentLog.proteinConsumed + protein,
                carbsConsumed = currentLog.carbsConsumed + carbs,
                fatConsumed = currentLog.fatConsumed + fat
            )
            repository.logDailyNutrition(updatedLog)
            _todayLog.value = updatedLog
        }
    }

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            val date = todayDateString
            val currentLog = _todayLog.value ?: DailyLog(date = date)
            val updatedLog = currentLog.copy(
                waterMl = currentLog.waterMl + amountMl
            )
            repository.logDailyNutrition(updatedLog)
            _todayLog.value = updatedLog
        }
    }

    fun resetDailyLog() {
        viewModelScope.launch {
            val date = todayDateString
            val emptyLog = DailyLog(date = date)
            repository.logDailyNutrition(emptyLog)
            _todayLog.value = emptyLog
        }
    }

    fun logNewWeight(weight: Double) {
        viewModelScope.launch {
            val date = todayDateString
            repository.logWeight(WeightLog(date = date, weightKg = weight))
        }
    }

    fun addPost(content: String, username: String) {
        viewModelScope.launch {
            if (content.isNotBlank()) {
                val post = CommunityPostEntity(
                    username = username.ifBlank { "بطل ضخامة" },
                    content = content
                )
                repository.addCommunityPost(post)
            }
        }
    }

    fun toggleLikePost(post: CommunityPostEntity) {
        viewModelScope.launch {
            repository.toggleLikePost(post)
        }
    }

    fun sendMessageToCoach(message: String) {
        if (message.isBlank()) return
        viewModelScope.launch {
            _isCoachTyping.value = true
            repository.sendUserMessageToCoach(message)
            _isCoachTyping.value = false
        }
    }

    fun clearCoachMessages() {
        viewModelScope.launch {
            repository.clearCoachChat()
        }
    }
}

// ViewModel Factory
class GymViewModelFactory(
    private val application: Application,
    private val repository: GymRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GymViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GymViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
