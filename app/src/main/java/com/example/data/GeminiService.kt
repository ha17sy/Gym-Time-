package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent?
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val apiService: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    suspend fun chatWithCoach(
        history: List<CoachMessageEntity>,
        userProfile: UserProfile?,
        userMessage: String
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "عذراً يا بطل! لم يتم تهيئة مفتاح الـ API الخاص بـ Gemini. يرجى إضافته في لوحة الأسرار (Secrets panel) لتفعيل محادثة المدرب الشخصي."
        }

        val systemPrompt = """
            أنت "الكوتش كريم"، مدرب كمال أجسام وبناء أجسام محترف وخبير تغذية رياضية. 
            تتحدث بلهجة حماسية، تشجيعية، ومحترفة باللغة العربية. 
            هدف المستخدم هو زيادة الكتلة العضلية (التضخيم - Bulking) كونه مبتدئ في النادي الرياضي.
            
            بيانات المشترك الحالية:
            - الاسم: ${userProfile?.name ?: "بطل"}
            - الطول: ${userProfile?.heightCm ?: "غير محدد"} سم
            - الوزن: ${userProfile?.weightKg ?: "غير محدد"} كجم
            - العمر: ${userProfile?.age ?: "غير محدد"} سنة
            - مستوى النشاط: ${userProfile?.activityLevel ?: "غير محدد"}
            - الوزن المستهدف: ${userProfile?.targetWeightKg ?: "غير محدد"} كجم
            - الاحتياج اليومي من السعرات الحرارية للتضخيم: ${userProfile?.dailyCalorieTarget ?: "غير محدد"} سعرة حرارية
            - احتياج البروتين: ${userProfile?.dailyProteinTarget ?: "غير محدد"} غرام
            - احتياج الكربوهيدرات: ${userProfile?.dailyCarbsTarget ?: "غير محدد"} غرام
            - احتياج الدهون الصحية: ${userProfile?.dailyFatTarget ?: "غير محدد"} غرام
            
            أجب على أسئلة المستخدم بتقديم نصائح تمارين مفصلة، شروحات لاستخدام الماكينات، نصائح غذائية للتضخيم الصحي دون زيادة دهون مفرطة، وأهمية أيام الراحة والاستشفاء والمحافظة على فترات راحة مناسبة بين المجموعات (من 60 إلى 90 ثانية).
            حافظ على إجابات واضحة، منظمة، محفزة، وقصيرة نسبياً لسهولة القراءة على شاشة الهاتف.
        """.trimIndent()

        // Construct contents
        val contents = mutableListOf<GeminiContent>()
        
        // Add chat history (up to last 10 messages for context)
        history.takeLast(10).forEach { msg ->
            contents.add(
                GeminiContent(
                    parts = listOf(
                        GeminiPart(text = if (msg.sender == "user") "سؤال: ${msg.content}" else "جواب: ${msg.content}")
                    )
                )
            )
        }

        // Add current message
        contents.add(
            GeminiContent(
                parts = listOf(GeminiPart(text = "سؤال: $userMessage"))
            )
        )

        val request = GeminiRequest(
            contents = contents,
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt)))
        )

        return try {
            val response = apiService.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "لم أستطع سماعك يا بطل، هل يمكنك إعادة صياغة سؤالك؟"
        } catch (e: Exception) {
            e.printStackTrace()
            "حدث خطأ أثناء الاتصال بالمدرب كريم: ${e.localizedMessage}. يرجى المحاولة لاحقاً يا بطل!"
        }
    }
}
