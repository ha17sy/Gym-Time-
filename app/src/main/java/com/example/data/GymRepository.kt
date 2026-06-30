package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GymRepository(private val gymDao: GymDao) {

    val userProfile: Flow<UserProfile?> = gymDao.getUserProfile()
    val weightLogs: Flow<List<WeightLog>> = gymDao.getAllWeightLogs()
    val workoutSplits: Flow<List<WorkoutSplitEntity>> = gymDao.getWorkoutSplits()
    val communityPosts: Flow<List<CommunityPostEntity>> = gymDao.getCommunityPosts()
    val coachMessages: Flow<List<CoachMessageEntity>> = gymDao.getCoachMessages()

    fun getDailyLog(date: String): Flow<DailyLog?> = gymDao.getDailyLog(date)

    fun getExercisesForDay(dayId: Int): Flow<List<ExerciseEntity>> = gymDao.getExercisesForDay(dayId)

    suspend fun saveUserProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        gymDao.insertUserProfile(profile)
    }

    suspend fun logDailyNutrition(log: DailyLog) = withContext(Dispatchers.IO) {
        gymDao.insertDailyLog(log)
    }

    suspend fun getDailyLogValue(date: String): DailyLog? = withContext(Dispatchers.IO) {
        gymDao.getDailyLogValue(date)
    }

    suspend fun logWeight(weightLog: WeightLog) = withContext(Dispatchers.IO) {
        gymDao.insertWeightLog(weightLog)
        
        // Also update weight in user profile if it exists
        val currentProfile = gymDao.getUserProfile().firstOrNull()
        if (currentProfile != null) {
            gymDao.insertUserProfile(currentProfile.copy(weightKg = weightLog.weightKg))
        }
    }

    suspend fun addCommunityPost(post: CommunityPostEntity) = withContext(Dispatchers.IO) {
        gymDao.insertCommunityPost(post)
    }

    suspend fun toggleLikePost(post: CommunityPostEntity) = withContext(Dispatchers.IO) {
        val updated = post.copy(
            userLiked = !post.userLiked,
            likesCount = if (post.userLiked) post.likesCount - 1 else post.likesCount + 1
        )
        gymDao.updateCommunityPost(updated)
    }

    suspend fun sendUserMessageToCoach(content: String): String = withContext(Dispatchers.IO) {
        // Save user message
        val userMsg = CoachMessageEntity(sender = "user", content = content)
        gymDao.insertCoachMessage(userMsg)

        // Fetch history and profile for Gemini
        val history = gymDao.getCoachMessages().firstOrNull() ?: emptyList()
        val profile = gymDao.getUserProfile().firstOrNull()

        // Get Coach Response from Gemini
        val coachResponseText = GeminiClient.chatWithCoach(history, profile, content)

        // Save Coach message
        val coachMsg = CoachMessageEntity(sender = "coach", content = coachResponseText)
        gymDao.insertCoachMessage(coachMsg)

        coachResponseText
    }

    suspend fun clearCoachChat() = withContext(Dispatchers.IO) {
        gymDao.clearCoachMessages()
    }

    suspend fun prepopulateDatabaseIfNeeded() = withContext(Dispatchers.IO) {
        val splits = gymDao.getWorkoutSplits().firstOrNull()
        if (splits.isNullOrEmpty()) {
            // Prepopulate workout splits (Saturday to Friday)
            val defaultSplits = listOf(
                WorkoutSplitEntity(1, "السبت", "الصدر والبايسبس (ضخامة)", false),
                WorkoutSplitEntity(2, "الأحد", "الظهر والترايسبس (تفاصيل وكثافة)", false),
                WorkoutSplitEntity(3, "الاثنين", "يوم راحة في المنزل واستشفاء عضلي", true),
                WorkoutSplitEntity(4, "الثلاثاء", "الأكتاف والبطن (عرض وتناسق)", false),
                WorkoutSplitEntity(5, "الأربعاء", "الأرجل والبطات (قوة وأساس)", false),
                WorkoutSplitEntity(6, "الخميس", "يوم راحة في المنزل واستشفاء عضلي", true),
                WorkoutSplitEntity(7, "الجمعة", "يوم راحة في المنزل وصلاة واستشفاء", true)
            )
            gymDao.insertWorkoutSplits(defaultSplits)

            // Prepopulate exercises mapping to dayId (1 = Saturday, 2 = Sunday, 4 = Tuesday, 5 = Wednesday)
            val defaultExercises = listOf(
                // Day 1: Chest & Biceps
                ExerciseEntity(
                    id = "bench_press",
                    nameAr = "ضغط الصدر بالبار مستوي (Bench Press)",
                    categoryAr = "صدر",
                    machineAr = "بنش مستوي وبار حر",
                    descriptionAr = "1. استلقِ على ظهرك على بنش مستوي.\n2. امسك البار بقبضة أوسع قليلاً من عرض كتفيك.\n3. أنزل البار ببطء وتركيز حتى يلامس منتصف صدرك.\n4. ادفع البار لأعلى بقوة مع قبض عضلات الصدر وبدون قفل كوعك بالكامل.",
                    sets = 4,
                    reps = "8 - 10 تكرارات",
                    restSeconds = 90,
                    splitDayId = 1
                ),
                ExerciseEntity(
                    id = "incline_db_press",
                    nameAr = "تجميع صدر أعلى بالدمبلز (Incline Dumbbell Press)",
                    categoryAr = "صدر علوي",
                    machineAr = "بنش مائل للأعلى بزاوية 30-40 درجة",
                    descriptionAr = "1. اجلس على البنش المائل مع إمساك دمبل في كل يد فوق فخذيك.\n2. ارفع الدمبلز لمستوى صدرك ثم ادفعهما لأعلى بتركيز.\n3. أنزل الدمبلز ببطء حتى تشعر بتمدد عضلات الصدر العلوية.\n4. ادفع مجدداً لأعلى.",
                    sets = 4,
                    reps = "10 - 12 تكراراً",
                    restSeconds = 90,
                    splitDayId = 1
                ),
                ExerciseEntity(
                    id = "cable_fly",
                    nameAr = "تفتيح صدر بالكروس كابل (Cable Fly)",
                    categoryAr = "عزل صدر",
                    machineAr = "جهاز الكروس كابل (Cable Crossover)",
                    descriptionAr = "1. اضبط الكوابل في مستوى متوسط الارتفاع وامسك المقابض.\n2. تقدم خطوة للأمام للحصول على شد عضلات الصدر.\n3. اسحب المقابض معاً أمام صدرك مع ثني كوعك ثنياً خفيفاً.\n4. ارجع لوضع البداية ببطء لتحقيق الاستفادة العظمى.",
                    sets = 3,
                    reps = "12 تكراراً",
                    restSeconds = 60,
                    splitDayId = 1
                ),
                ExerciseEntity(
                    id = "barbell_curl",
                    nameAr = "تبادل بايسبس بالبار الزجزاج (Barbell Curl)",
                    categoryAr = "بايسبس",
                    machineAr = "بار زجزاج حر (EZ Bar)",
                    descriptionAr = "1. قف مستقيماً وأمسك البار الزجزاج بقبضة مريحة في مستوى كتفيك.\n2. اثنِ ذراعيك لرفع البار نحو كتفيك بتركيز عالي وثبات الكوعين بجانب جسمك.\n3. أنزل البار ببطء وهدوء لمقاومة الجاذبية وبناء الألياف العضلية.",
                    sets = 4,
                    reps = "8 - 12 تكراراً",
                    restSeconds = 60,
                    splitDayId = 1
                ),
                ExerciseEntity(
                    id = "hammer_curl",
                    nameAr = "مطرقة بالدمبلز (Hammer Curl)",
                    categoryAr = "بايسبس وساعد",
                    machineAr = "دمبلز حرة",
                    descriptionAr = "1. قف مستقيماً مع إمساك الدمبلز بجانب جسمك وبحيث تكون راحة اليد مواجهة للداخل.\n2. ارفع الدمبلز لأعلى بدون تدوير المعصم (كحركة المطرقة).\n3. ركز على العضلة العضدية العميقة التي تمنح ذراعك ضخامة وسماكة أكبر.",
                    sets = 3,
                    reps = "10 - 12 تكراراً",
                    restSeconds = 60,
                    splitDayId = 1
                ),

                // Day 2: Back & Triceps
                ExerciseEntity(
                    id = "lat_pulldown",
                    nameAr = "سحب عالي للظهر (Lat Pulldown)",
                    categoryAr = "ظهر",
                    machineAr = "جهاز السحب العالي (Lat Machine)",
                    descriptionAr = "1. اجلس واضبط وسادة الركبة وامسك البار بقبضة واسعة.\n2. اسحب البار لأسفل باتجاه الجزء العلوي من صدرك مع ميلان خفيف للخلف بجذعك.\n3. ركز على سحب الكوع لأسفل لتشغيل مجنص الظهر بالكامل.\n4. ارجع للأعلى ببطء.",
                    sets = 4,
                    reps = "10 - 12 تكراراً",
                    restSeconds = 90,
                    splitDayId = 2
                ),
                ExerciseEntity(
                    id = "seated_cable_row",
                    nameAr = "سحب أرضي ضيق بالكابل (Seated Cable Row)",
                    categoryAr = "ظهر داخلي",
                    machineAr = "جهاز الكابل الأرضي مع مقبض ضيق (V-Bar)",
                    descriptionAr = "1. اجلس وضع قدميك على المنصة مع انحناء خفيف في ركبتيك.\n2. امسك المقبض واسحبه باتجاه سرتك مع سحب لوحي كتفك للخلف وعصر عضلات الظهر.\n3. مد ذراعيك للأمام ببطء دون انحناء ظهرك لتمديد العضلات.",
                    sets = 4,
                    reps = "10 تكرارات",
                    restSeconds = 90,
                    splitDayId = 2
                ),
                ExerciseEntity(
                    id = "db_row",
                    nameAr = "سحب دمبل فردي منشار (Dumbbell Row)",
                    categoryAr = "ظهر جانب وسماكة",
                    machineAr = "بنش مستوي ودمبل حر",
                    descriptionAr = "1. ضع ركبتك ويدك اليمنى على البنش لتدعيم جسمك.\n2. امسك دمبل باليد اليسرى ودع ذراعك تتدلى.\n3. اسحب الدمبل لأعلى باتجاه خصرك مع إبقاء الكوع قريباً من جسمك.\n4. أنزل الدمبل ببطء وكرر ثم اعكس الجانب.",
                    sets = 3,
                    reps = "10 - 12 تكراراً",
                    restSeconds = 60,
                    splitDayId = 2
                ),
                ExerciseEntity(
                    id = "overhead_extension",
                    nameAr = "ترايسبس فوق الرأس كابل (Overhead Cable Extension)",
                    categoryAr = "ترايسبس الرأس الطويل",
                    machineAr = "جهاز الكابل مع الحبل",
                    descriptionAr = "1. ثبت الحبل في البكرة السفلية وأمسك الحبل والتف ليكون خلف ظهرك.\n2. اسحب الحبل للأعلى ليكون كوعك متجهاً للأمام وقريباً من رأسك.\n3. افرد ذراعيك للأعلى تماماً لعصر عضلة الترايسبس.\n4. اثنِ ذراعيك ببطء للخلف.",
                    sets = 4,
                    reps = "10 - 12 تكراراً",
                    restSeconds = 60,
                    splitDayId = 2
                ),
                ExerciseEntity(
                    id = "tricep_pushdown",
                    nameAr = "ترايسبس سحب حبل لأسفل (Cable Pushdown)",
                    categoryAr = "ترايسبس خارجي",
                    machineAr = "جهاز الكابل العلوي مع حبل",
                    descriptionAr = "1. قف أمام الجهاز وامسك طرفي الحبل بقبضة قوية وكوعيك بجانب جذعك.\n2. ادفع الحبل لأسفل مع فتح الحبل عند النهاية للحصول على أقصى انقباض عالي.\n3. ارجع للأعلى ببطء حتى زاوية 90 درجة في الكوع لتجنب استخدام عضلات أخرى.",
                    sets = 3,
                    reps = "12 تكراراً",
                    restSeconds = 60,
                    splitDayId = 2
                ),

                // Day 4: Shoulders & Abs
                ExerciseEntity(
                    id = "db_shoulder_press",
                    nameAr = "ضغط كتف بالدمبلز جالساً (Dumbbell Shoulder Press)",
                    categoryAr = "كتف أمامي",
                    machineAr = "كرسي ذو مسند قائم قائم بزاوية 85-90 درجة",
                    descriptionAr = "1. اجلس واسند ظهرك جيداً وارفع الدمبلز لمستوى أذنيك.\n2. ادفع الدمبلز للأعلى في مسار قوسي خفيف حتى يلتقيا فوق رأسك.\n3. أنزل الدمبلز ببطء شديد حتى مستوى ذقنك للمحافظة على ضغط العضلة المستمر.\n4. ادفع مجدداً.",
                    sets = 4,
                    reps = "8 - 10 تكرارات",
                    restSeconds = 90,
                    splitDayId = 4
                ),
                ExerciseEntity(
                    id = "lateral_raises",
                    nameAr = "رفرفة كتف جانبي بالدمبلز (Lateral Raise)",
                    categoryAr = "كتف جانبي",
                    machineAr = "دمبلز خفيفة إلى متوسطة الوزن",
                    descriptionAr = "1. قف مستقيماً وأمسك دمبل في كل يد بجانب فخذيك.\n2. ارفع ذراعيك جانباً مع انحناء طفيف جداً في الكوع حتى يصبح موازياً للأرض.\n3. توقف لجزء من الثانية في القمة مع جعل إصبعك الخنصر مرتفعاً قليلاً.\n4. أنزل ببطء شديد.",
                    sets = 4,
                    reps = "12 - 15 تكراراً",
                    restSeconds = 60,
                    splitDayId = 4
                ),
                ExerciseEntity(
                    id = "face_pull",
                    nameAr = "سحب كتف خلفي وأعلى الظهر (Face Pull)",
                    categoryAr = "كتف خلفي وترابيس",
                    machineAr = "جهاز الكابل مع حبل في مستوى الوجه",
                    descriptionAr = "1. امسك الحبل بقبضة تكون فيها الإبهام متجهاً للخلف.\n2. اسحب الحبل للخلف باتجاه جبهتك مع فتح الكوعين للخارج وعصر عضلات الكتف الخلفية.\n3. ارجع ببطء وهدوء لوضع البداية.",
                    sets = 3,
                    reps = "12 - 15 تكراراً",
                    restSeconds = 60,
                    splitDayId = 4
                ),
                ExerciseEntity(
                    id = "hanging_leg_raise",
                    nameAr = "رفع الأرجل على العقلة (Hanging Leg Raise)",
                    categoryAr = "بطن سفلية",
                    machineAr = "عارضة عقلة أو جهاز رفع أرجل قائم",
                    descriptionAr = "1. تعلق على العقلة بقبضة قوية مع إرخاء جسمك.\n2. ارفع ركبتيك (أو رجليك مستقيمة للمحترفين) باتجاه صدرك باستخدام عضلات بطنك.\n3. أنزل رجليك ببطء وتجنب أرجحة جسمك.",
                    sets = 3,
                    reps = "12 - 15 تكراراً",
                    restSeconds = 60,
                    splitDayId = 4
                ),

                // Day 5: Legs & Calves
                ExerciseEntity(
                    id = "squat",
                    nameAr = "سكوات حر بالبار خلف الرأس (Barbell Squat)",
                    categoryAr = "أرجل كاملة",
                    machineAr = "حامل البار الحر (Squat Rack)",
                    descriptionAr = "1. ضع البار على عضلات الكتف الخلفية (الترابيس) وقف بقدمين بعرض كتفيك.\n2. خذ نفساً عميقاً وانزل ببطء بدفع المؤخرة للخلف وثني الركبتين حتى زاوية 90 أو أقل.\n3. ادفع الأرض بقوة بكعب قدميك للصعود لوضع الوقوف مجدداً بتركيز وثبات.",
                    sets = 4,
                    reps = "8 - 10 تكرارات",
                    restSeconds = 90,
                    splitDayId = 5
                ),
                ExerciseEntity(
                    id = "leg_press",
                    nameAr = "دفع أرجل بالآلة (Leg Press)",
                    categoryAr = "أفخاذ وكوادز",
                    machineAr = "جهاز ضغط الأرجل (Leg Press Machine)",
                    descriptionAr = "1. اجلس وضع قدميك على المنصة بعرض كتفيك.\n2. حرر أقفال الأمان وانزل بالوزن ببطء حتى تقترب ركبتاك من صدرك بزاوية 90 درجة.\n3. ادفع المنصة بقوة مستخدماً كعب قدميك مع الحذر التام من قفل ركبتك بالكامل في القمة.",
                    sets = 4,
                    reps = "10 - 12 تكراراً",
                    restSeconds = 90,
                    splitDayId = 5
                ),
                ExerciseEntity(
                    id = "leg_curl",
                    nameAr = "ثني أرجل خلفي بالآلة (Leg Curl)",
                    categoryAr = "فخذ خلفي",
                    machineAr = "جهاز ثني الساقين الخلفي جالساً أو مستلقياً",
                    descriptionAr = "1. اضبط مقعد وجهاز الدوران ليتناسب مع طول ساقك.\n2. اثنِ ساقيك للخلف ولأسفل بأقصى انقباض ممكن في العضلة الخلفية.\n3. مد ساقيك ببطء وهدوء للاستفادة من مرحلة المقاومة السلبية.",
                    sets = 3,
                    reps = "12 تكراراً",
                    restSeconds = 60,
                    splitDayId = 5
                ),
                ExerciseEntity(
                    id = "calf_raise",
                    nameAr = "رفع بطات واقفاً (Standing Calf Raise)",
                    categoryAr = "ساق وبطات",
                    machineAr = "جهاز رفع البطات أو جهاز سميث",
                    descriptionAr = "1. ضع مشط قدميك على حافة المنصة ودع الكعب يتدلى لأسفل.\n2. أنزل كعب قدميك ببطء لأقصى مدى تشعر فيه بالتمدد في عضلة الساق السفلية.\n3. ارفع جسمك لأعلى نقطة ممكنة على أطراف أصابعك واقبض عضلة البطات بثبات.",
                    sets = 4,
                    reps = "15 تكراراً",
                    restSeconds = 60,
                    splitDayId = 5
                )
            )
            gymDao.insertExercises(defaultExercises)
        }
    }
}
