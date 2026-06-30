package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyLog
import com.example.data.UserProfile
import com.example.ui.theme.*
import com.example.viewmodel.GymViewModel
import kotlinx.coroutines.delay

data class ProposedMeal(
    val nameAr: String,
    val descAr: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val emoji: String
)

@Composable
fun DietScreen(
    viewModel: GymViewModel,
    userProfile: UserProfile
) {
    val todayLog by viewModel.todayLog.collectAsState()

    // Custom food manual inputs
    var foodName by remember { mutableStateOf("") }
    var foodCalories by remember { mutableStateOf("") }
    var foodProtein by remember { mutableStateOf("") }
    var foodCarbs by remember { mutableStateOf("") }
    var foodFat by remember { mutableStateOf("") }

    var isManualExpanded by remember { mutableStateOf(false) }
    var showSuccessMsg by remember { mutableStateOf(false) }

    // Predefined professional bulking meals for beginners
    val proposedMeals = listOf(
        ProposedMeal(
            nameAr = "الفطور الضخم بالشوفان والموز",
            descAr = "100 غرام شوفان، 3 بيضات كاملة، موزة، كوب حليب كامل الدسم، ملعقة عسل",
            calories = 780,
            protein = 38,
            carbs = 98,
            fat = 24,
            emoji = "🍳"
        ),
        ProposedMeal(
            nameAr = "وجبة الغداء الرئيسية (دجاج وأرز)",
            descAr = "200 غرام صدور دجاج مشوية، 150 غرام أرز أبيض مطبوخ، خضار سوتيه، ملعقة زيت زيتون",
            calories = 690,
            protein = 54,
            carbs = 72,
            fat = 16,
            emoji = "🍗"
        ),
        ProposedMeal(
            nameAr = "مخفوق الضخامة العضلية المنزلي (Gainer)",
            descAr = "كوب حليب، 1 سكوب واي بروتين، 50 غ شوفان مطحون، ملعقة زبدة فول سوداني، ملعقة عسل",
            calories = 610,
            protein = 40,
            carbs = 64,
            fat = 21,
            emoji = "🥤"
        ),
        ProposedMeal(
            nameAr = "وجبة العشاء (لحم مفروم وبطاطس)",
            descAr = "150 غرام لحم بقري مفروم صافي، 200 غرام بطاطس مشوية في الفرن، سلطة خضراء متنوعة",
            calories = 590,
            protein = 42,
            carbs = 58,
            fat = 18,
            emoji = "🥩"
        ),
        ProposedMeal(
            nameAr = "وجبة خفيفة قبل التمرين للطاقة",
            descAr = "موزتين كبيرتين، 30 غرام لوز أو مكسرات مشكلة، فنجان قهوة سوداء دافئة",
            calories = 360,
            protein = 8,
            carbs = 48,
            fat = 16,
            emoji = "🍌"
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Screen Title
            Text(
                text = "النظام الغذائي المخصص وحساب السعرات 🍎",
                style = MaterialTheme.typography.headlineSmall,
                color = TextWhite,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                textAlign = TextAlign.Right
            )

            // Main content
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            // 1. Calorie Targets Box
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SurfaceLighter),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "أهدافك الغذائية للتضخيم النظيف 🎯",
                            style = MaterialTheme.typography.titleMedium,
                            color = SecondaryGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "تم حساب هذه الأرقام علمياً بناءً على طولك (${userProfile.heightCm} سم) ووزنك الحركي الحالي (${userProfile.weightKg} كجم) لتحقيق نمو عضلي نقي وتقليل تراكم الدهون الزائدة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextGray,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                        )

                        Divider(color = SurfaceLighter, modifier = Modifier.padding(bottom = 12.dp))

                        // Targets display
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TargetNutrientCol("سعرات الهدف", "${userProfile.dailyCalorieTarget}", PrimaryOrange)
                            TargetNutrientCol("بروتين (بناء)", "${userProfile.dailyProteinTarget}غ", SecondaryGold)
                            TargetNutrientCol("كارب (طاقة)", "${userProfile.dailyCarbsTarget}غ", TertiarySteel)
                            TargetNutrientCol("دهون (هرمون)", "${userProfile.dailyFatTarget}غ", TextWhite)
                        }
                    }
                }
            }

            // 2. Manual Food Logger
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SurfaceLighter),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isManualExpanded = !isManualExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isManualExpanded) "▲" else "▼",
                                color = SecondaryGold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "تسجيل وجبة يدوية مخصصة ✍️",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        AnimatedVisibility(visible = isManualExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = foodName,
                                    onValueChange = { foodName = it },
                                    label = { Text("اسم الوجبة (مثال: علبة تونة)") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("diet_food_name"),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = PrimaryOrange,
                                        focusedLabelColor = PrimaryOrange,
                                        unfocusedBorderColor = SurfaceLighter,
                                        focusedTextColor = TextWhite,
                                        unfocusedTextColor = TextWhite
                                    )
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = foodCalories,
                                        onValueChange = { foodCalories = it },
                                        label = { Text("السعرات") },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("diet_calories_input"),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = PrimaryOrange,
                                            unfocusedBorderColor = SurfaceLighter,
                                            focusedTextColor = TextWhite,
                                            unfocusedTextColor = TextWhite
                                        )
                                    )

                                    OutlinedTextField(
                                        value = foodProtein,
                                        onValueChange = { foodProtein = it },
                                        label = { Text("البروتين (غ)") },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("diet_protein_input"),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = PrimaryOrange,
                                            unfocusedBorderColor = SurfaceLighter,
                                            focusedTextColor = TextWhite,
                                            unfocusedTextColor = TextWhite
                                        )
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = foodCarbs,
                                        onValueChange = { foodCarbs = it },
                                        label = { Text("الكارب (غ)") },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("diet_carbs_input"),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = PrimaryOrange,
                                            unfocusedBorderColor = SurfaceLighter,
                                            focusedTextColor = TextWhite,
                                            unfocusedTextColor = TextWhite
                                        )
                                    )

                                    OutlinedTextField(
                                        value = foodFat,
                                        onValueChange = { foodFat = it },
                                        label = { Text("الدهون (غ)") },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("diet_fat_input"),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = PrimaryOrange,
                                            unfocusedBorderColor = SurfaceLighter,
                                            focusedTextColor = TextWhite,
                                            unfocusedTextColor = TextWhite
                                        )
                                    )
                                }

                                Button(
                                    onClick = {
                                        val cal = foodCalories.toIntOrNull() ?: 0
                                        val prot = foodProtein.toIntOrNull() ?: 0
                                        val carb = foodCarbs.toIntOrNull() ?: 0
                                        val fat = foodFat.toIntOrNull() ?: 0

                                        if (cal > 0) {
                                            viewModel.logFood(cal, prot, carb, fat)
                                            foodName = ""
                                            foodCalories = ""
                                            foodProtein = ""
                                            foodCarbs = ""
                                            foodFat = ""
                                            showSuccessMsg = true
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .testTag("save_custom_food_button")
                                ) {
                                    Text("تسجيل هذه الوجبة اليدوية 💾", fontWeight = FontWeight.Bold, color = DarkBackground)
                                }
                            }
                        }
                    }
                }
            }

            // 3. Recommended Meals List Header
            item {
                Text(
                    text = "وجبات تضخيم مقترحة جاهزة للتشغيل (سجل بضغطة واحدة):",
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 4. List of Predefined Meals
            items(proposedMeals) { meal ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SurfaceLighter),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Quick log button (Left)
                        Button(
                            onClick = {
                                viewModel.logFood(meal.calories, meal.protein, meal.carbs, meal.fat)
                                showSuccessMsg = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange.copy(alpha = 0.15f)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .height(38.dp)
                                .border(1.dp, PrimaryOrange, RoundedCornerShape(10.dp))
                                .testTag("log_meal_${meal.nameAr}")
                        ) {
                            Text(
                                text = "سجّلها ➕",
                                color = PrimaryOrange,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Meal Details (Right)
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "${meal.emoji} ${meal.nameAr}",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextWhite,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Right
                            )
                            Text(
                                text = meal.descAr,
                                fontSize = 11.sp,
                                color = TextGray,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                QuickMacroBadge("دهون: ${meal.fat}غ", TextGray)
                                QuickMacroBadge("كارب: ${meal.carbs}غ", TertiarySteel)
                                QuickMacroBadge("بروتين: ${meal.protein}غ", SecondaryGold)
                                QuickMacroBadge("${meal.calories} سعرة", PrimaryOrange)
                            }
                        }
                    }
                }
            }

            // Reset Day Button (Bottom)
            item {
                TextButton(
                    onClick = { viewModel.resetDailyLog() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_diet_day_button")
                ) {
                    Text("إعادة تصفير ميزان الغذاء لليوم 🔄", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }
        }

        }

        // Quick overlay toast simulation for logged food
        if (showSuccessMsg) {
            LaunchedEffect(showSuccessMsg) {
                delay(2000)
                showSuccessMsg = false
            }
            Surface(
                color = AccentGreen,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .padding(bottom = 64.dp)
            ) {
                Text(
                    text = "تم تسجيل الوجبة وإضافتها إلى ميزان السعرات بنجاح! 🍗🔥",
                    color = DarkBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun TargetNutrientCol(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = TextGray, fontSize = 11.sp)
        Text(value, color = color, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
fun QuickMacroBadge(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(0.5.dp, color.copy(alpha = 0.4f))
    ) {
        Text(
            text = text,
            fontSize = 9.sp,
            color = color,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            fontWeight = FontWeight.SemiBold
        )
    }
}
