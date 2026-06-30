package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyLog
import com.example.data.UserProfile
import com.example.data.WorkoutSplitEntity
import com.example.ui.theme.*
import com.example.viewmodel.GymViewModel

@Composable
fun DashboardScreen(
    viewModel: GymViewModel,
    userProfile: UserProfile,
    onNavigateToWorkouts: () -> Unit,
    onNavigateToDiet: () -> Unit
) {
    val todayLog by viewModel.todayLog.collectAsState()
    val workoutSplits by viewModel.workoutSplits.collectAsState()
    val scrollState = rememberScrollState()

    // Determine today's workout split title based on current day of week
    val todaySplit = remember(workoutSplits) {
        val calendar = java.util.Calendar.getInstance()
        val dayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK)
        val mappedDay = when (dayOfWeek) {
            java.util.Calendar.SATURDAY -> 1
            java.util.Calendar.SUNDAY -> 2
            java.util.Calendar.MONDAY -> 3
            java.util.Calendar.TUESDAY -> 4
            java.util.Calendar.WEDNESDAY -> 5
            java.util.Calendar.THURSDAY -> 6
            java.util.Calendar.FRIDAY -> 7
            else -> 1
        }
        workoutSplits.find { it.dayId == mappedDay }
    }

    val dailyTips = listOf(
        "💡 كوتش كريم ينصحك: نمو العضلات وضخامتها يحدث أثناء النوم والراحة المنزلية وليس في النادي. احرص على النوم 7-8 ساعات يومياً!",
        "💡 نصيحة التضخيم: توازن الطاقة هو السر! الضخامة العضلية النظيفة تتطلب فائضاً طفيفاً لتفادي اكتساب دهون زائدة غير مرغوبة.",
        "💡 شرب الماء: يساعد شرب 3-4 لتر من الماء يومياً على دفع المغذيات داخل الخلايا العضلية مما يزيد من حجمها وقدرتها البدنية.",
        "💡 فترات الراحة: الراحة 60-90 ثانية بين مجموعات التمرين تضمن استشفاء مركبات الطاقة (ATP) لتقديم أقوى أداء بدني في المجموعة التالية.",
        "💡 التغذية: وجبة ما بعد التمرين يجب أن تحتوي على بروتين سريع الامتصاص وكربوهيدرات لإعادة ملء مخازن الجليكوجين العضلي بسرعة."
    )

    val randomTip = remember { dailyTips.random() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Subtle orange accent glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(PrimaryOrange.copy(alpha = 0.12f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Greeting & Motivation Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "أهلاً بك يا بطل، ${userProfile.name} 👋",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right
                    )
                    Text(
                        text = "جاهز لحصاد اليوم وبناء الضخامة العضلية؟",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextGray,
                        textAlign = TextAlign.Right
                    )
                }
            }

            // Calorie & Nutrients Summary Card
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, SurfaceLighter),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToDiet() }
                    .testTag("dashboard_calorie_card")
            ) {
                val log = todayLog ?: DailyLog(date = viewModel.todayDateString)
                val calTarget = userProfile.dailyCalorieTarget
                val calRatio = if (calTarget > 0) log.caloriesConsumed.toFloat() / calTarget else 0f
                val animatedProgress by animateFloatAsState(
                    targetValue = calRatio.coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 1000)
                )

                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "ميزان الطاقة والغذائ اليومي",
                        style = MaterialTheme.typography.titleMedium,
                        color = SecondaryGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Right
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Nutritional Details (Left)
                        Column(
                            modifier = Modifier.weight(1.2f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            MacroBar(
                                label = "البروتين (بناء العضلات)",
                                consumed = log.proteinConsumed,
                                target = userProfile.dailyProteinTarget,
                                color = PrimaryOrange
                            )
                            MacroBar(
                                label = "الكربوهيدرات (طاقة التمرين)",
                                consumed = log.carbsConsumed,
                                target = userProfile.dailyCarbsTarget,
                                color = SecondaryGold
                            )
                            MacroBar(
                                label = "الدهون الصحية (الهرمونات)",
                                consumed = log.fatConsumed,
                                target = userProfile.dailyFatTarget,
                                color = TertiarySteel
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Calorie Ring (Right)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(130.dp)
                        ) {
                            CircularProgressIndicator(
                                progress = { 1f },
                                modifier = Modifier.fillMaxSize(),
                                color = SurfaceLighter,
                                strokeWidth = 10.dp
                            )
                            CircularProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier.fillMaxSize(),
                                color = PrimaryOrange,
                                strokeWidth = 10.dp
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${log.caloriesConsumed}",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite
                                )
                                Text(
                                    text = "سعرة مسجلة",
                                    fontSize = 10.sp,
                                    color = TextGray
                                )
                                Divider(
                                    modifier = Modifier
                                        .width(40.dp)
                                        .padding(vertical = 4.dp),
                                    color = SurfaceLighter
                                )
                                Text(
                                    text = "الهدف: $calTarget",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SecondaryGold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Today's Workout Card
            Card(
                colors = CardDefaults.cardColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToWorkouts() }
                    .testTag("dashboard_workout_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "◀",
                        fontSize = 18.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                        Text(
                            text = "تمرين اليوم الموصى به",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f),
                            textAlign = TextAlign.Right
                        )
                        Text(
                            text = todaySplit?.workoutTitleAr ?: "يوم راحة واستشفاء في المنزل",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        if (todaySplit?.isRestDay == false) {
                            Text(
                                text = "اضغط للبدء وعرض طريقة لعب الماكينات والراحة البينية 🏋️‍♂️",
                                style = MaterialTheme.typography.bodySmall,
                                color = TertiarySteel,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        } else {
                            Text(
                                text = "اليوم هو فرصة لعضلاتك لتنمو! تناول وجباتك بانتظام 🏡",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = CircleShape,
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (todaySplit?.isRestDay == false) "🏋️" else "🛌",
                                fontSize = 24.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Water Log Card
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, SurfaceLighter),
                modifier = Modifier.fillMaxWidth()
            ) {
                val log = todayLog ?: DailyLog(date = viewModel.todayDateString)
                val waterTarget = 3000 // 3 Liters
                val waterRatio = log.waterMl.toFloat() / waterTarget
                val animatedWaterProgress by animateFloatAsState(
                    targetValue = waterRatio.coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 1000)
                )

                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${log.waterMl} / $waterTarget مل",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TertiarySteel,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "متابعة ترطيب الجسم والماء 💧",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { animatedWaterProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape),
                        color = TertiarySteel,
                        trackColor = SurfaceLighter
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { viewModel.addWater(500) },
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceLighter),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("add_500ml_button")
                        ) {
                            Text("+500 مل 🥛", color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = { viewModel.addWater(250) },
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceLighter),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("add_250ml_button")
                        ) {
                            Text("+250 مل 💧", color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Coach Tip of the Day Box
            Surface(
                color = SurfaceLighter,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFC4C6D0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = randomTip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextWhite,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun MacroBar(
    label: String,
    consumed: Int,
    target: Int,
    color: Color
) {
    val progress = if (target > 0) consumed.toFloat() / target else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 1000)
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$consumed / $target غرام",
                fontSize = 11.sp,
                color = TextWhite,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = TextGray,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = color,
            trackColor = SurfaceLighter
        )
    }
}
