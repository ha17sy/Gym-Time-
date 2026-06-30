package com.example.ui.screens

import android.os.CountDownTimer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExerciseEntity
import com.example.data.WorkoutSplitEntity
import com.example.ui.theme.*
import com.example.viewmodel.GymViewModel

@Composable
fun WorkoutScreen(viewModel: GymViewModel) {
    val workoutSplits by viewModel.workoutSplits.collectAsState()
    val selectedDayId by viewModel.selectedDayId.collectAsState()
    val exercises by viewModel.selectedDayExercises.collectAsState()

    // Rest Timer States
    var timerDurationSeconds by remember { mutableStateOf(90) }
    var timerRemainingSeconds by remember { mutableStateOf(90) }
    var isTimerRunning by remember { mutableStateOf(false) }
    var activeTimer by remember { mutableStateOf<CountDownTimer?>(null) }

    // Helper to start/stop the rest timer
    fun toggleRestTimer() {
        if (isTimerRunning) {
            activeTimer?.cancel()
            isTimerRunning = false
        } else {
            isTimerRunning = true
            activeTimer = object : CountDownTimer((timerRemainingSeconds * 1000).toLong(), 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    timerRemainingSeconds = (millisUntilFinished / 1000).toInt()
                }

                override fun onFinish() {
                    timerRemainingSeconds = 0
                    isTimerRunning = false
                }
            }.start()
        }
    }

    fun resetRestTimer(duration: Int) {
        activeTimer?.cancel()
        timerDurationSeconds = duration
        timerRemainingSeconds = duration
        isTimerRunning = false
    }

    DisposableEffect(Unit) {
        onDispose {
            activeTimer?.cancel()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // App Title
        Text(
            text = "جدول التمارين المفصل 🏋️‍♂️",
            style = MaterialTheme.typography.headlineSmall,
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            textAlign = TextAlign.Right
        )

        // Day Selection Slider (LazyRow)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            reverseLayout = true // Align right for Arabic structure
        ) {
            items(workoutSplits) { split ->
                val isSelected = split.dayId == selectedDayId
                Surface(
                    onClick = {
                        viewModel.selectWorkoutDay(split.dayId)
                        // Reset timer to default rest of the split day's first exercise if selected
                        resetRestTimer(90)
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) PrimaryOrange else SurfaceDark,
                    border = if (isSelected) null else BorderStroke(1.dp, SurfaceLighter),
                    modifier = Modifier
                        .width(90.dp)
                        .testTag("day_tab_${split.dayId}")
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = split.dayNameAr,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) DarkBackground else TextWhite,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (split.isRestDay) "راحة" else "تمارين",
                            fontSize = 11.sp,
                            color = if (isSelected) DarkBackground.copy(alpha = 0.8f) else TextGray
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Selected Split Details Card
        val selectedSplit = workoutSplits.find { it.dayId == selectedDayId }
        selectedSplit?.let { split ->
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SurfaceLighter),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (split.isRestDay) "الاستشفاء والنمو العضلي" else "هدف التدريب لليوم",
                            fontSize = 12.sp,
                            color = TextGray,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = split.workoutTitleAr,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                        color = if (split.isRestDay) RestBlue.copy(alpha = 0.15f) else PrimaryOrange.copy(alpha = 0.15f),
                        shape = CircleShape,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (split.isRestDay) "🧘" else "⚡",
                                fontSize = 20.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Rest Timer Floating/Bar Section
        Surface(
            color = SurfaceDark,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.dp, SurfaceLighter, RoundedCornerShape(16.dp))
                .testTag("rest_timer_box")
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Timer Controls (Left)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = { toggleRestTimer() },
                        modifier = Modifier
                            .size(36.dp)
                            .background(if (isTimerRunning) PrimaryOrange else RestBlue, CircleShape)
                            .testTag("timer_play_pause")
                    ) {
                        Text(
                            text = if (isTimerRunning) "⏸" else "▶",
                            color = DarkBackground,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    IconButton(
                        onClick = { resetRestTimer(timerDurationSeconds) },
                        modifier = Modifier
                            .size(36.dp)
                            .background(SurfaceLighter, CircleShape)
                            .testTag("timer_reset")
                    ) {
                        Text("🔄", color = TextWhite, fontSize = 12.sp)
                    }
                }

                // Timer Display (Right)
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "عداد الراحة بين المجموعات ⏱",
                        fontSize = 11.sp,
                        color = TextGray
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Quick duration adjusters
                        Text(
                            text = "+30ث",
                            fontSize = 11.sp,
                            color = RestBlue,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { resetRestTimer(timerDurationSeconds + 30) }
                                .padding(horizontal = 4.dp)
                        )
                        Text(
                            text = "-30ث",
                            fontSize = 11.sp,
                            color = RestBlue,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable {
                                    if (timerDurationSeconds > 30) resetRestTimer(
                                        timerDurationSeconds - 30
                                    )
                                }
                                .padding(horizontal = 4.dp)
                        )

                        Text(
                            text = String.format(
                                "%02d:%02d",
                                timerRemainingSeconds / 60,
                                timerRemainingSeconds % 60
                            ),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (timerRemainingSeconds < 15 && isTimerRunning) PrimaryOrange else RestBlue
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Main Exercise List or Rest Day Screen
        if (selectedSplit?.isRestDay == true) {
            // Rest Day View
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "🛌",
                        fontSize = 64.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "اليوم هو يوم راحة واستشفاء",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "العضلات تنمو عندما ترتاح وتتلقى التغذية الكافية في المنزل، وليس أثناء التمرين! تأكد من تحقيق التوازن الغذائي وشرب كميات كافية من المياه والنوم لـ 8 ساعات كاملة لتهيئة عضلاتك للضخامة القادمة.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGray,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                }
            }
        } else {
            // Workout Exercise List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(exercises) { exercise ->
                    ExerciseCardItem(
                        exercise = exercise,
                        onStartTimer = { restSeconds ->
                            resetRestTimer(restSeconds)
                            toggleRestTimer()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ExerciseCardItem(
    exercise: ExerciseEntity,
    onStartTimer: (Int) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    // Checkboxes for sets tracker (Max 4 sets supported by model)
    val checkedSets = remember { mutableStateListOf(false, false, false, false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SurfaceLighter),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exercise_item_${exercise.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Main Summary Line
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isExpanded) "▲" else "▼",
                    color = TextGray,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = exercise.nameAr,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right
                    )
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = SurfaceLighter,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "الماكينة: ${exercise.machineAr}",
                                fontSize = 11.sp,
                                color = SecondaryGold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "${exercise.sets} مجموعات × ${exercise.reps}",
                            fontSize = 12.sp,
                            color = TextGray
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                    color = PrimaryOrange.copy(alpha = 0.15f),
                    shape = CircleShape,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = when (exercise.categoryAr) {
                                "صدر", "صدر علوي" -> "🪵"
                                "بايسبس", "بايسبس وساعد" -> "💪"
                                "ظهر", "ظهر داخلي", "ظهر جانب وسماكة" -> "🦇"
                                "أرجل", "أفخاذ وكوادز", "فخذ خلفي" -> "🦵"
                                "أكتاف", "كتف أمامي", "كتف جانبي", "كتف خلفي وترابيس" -> "🛡️"
                                else -> "🏋️"
                            },
                            fontSize = 18.sp
                        )
                    }
                }
            }

            // Expanded Instructions & Set Tracker
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Divider(color = SurfaceLighter, modifier = Modifier.padding(bottom = 12.dp))

                    Text(
                        text = "طريقة الأداء واللعب الموصى بها:",
                        fontWeight = FontWeight.Bold,
                        color = SecondaryGold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Right
                    )

                    Text(
                        text = exercise.descriptionAr,
                        color = TextWhite,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Right,
                        lineHeight = 20.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 16.dp)
                    )

                    // Set checkboxes tracker
                    Text(
                        text = "تتبع مجموعات اليوم:",
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Right
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Row of checkboxes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // rest button on the left
                        Button(
                            onClick = { onStartTimer(exercise.restSeconds) },
                            colors = ButtonDefaults.buttonColors(containerColor = RestBlue),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text(
                                "راحة ${exercise.restSeconds}ث ⏱",
                                color = TextWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Checkboxes on the right
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (i in 0 until exercise.sets.coerceAtMost(4)) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable { checkedSets[i] = !checkedSets[i] }
                                ) {
                                    Text(
                                        text = "م ${i + 1}",
                                        fontSize = 10.sp,
                                        color = if (checkedSets[i]) AccentGreen else TextGray
                                    )
                                    Checkbox(
                                        checked = checkedSets[i],
                                        onCheckedChange = { checkedSets[i] = it },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = AccentGreen,
                                            checkmarkColor = DarkBackground,
                                            uncheckedColor = SurfaceLighter
                                        ),
                                        modifier = Modifier.scale(0.85f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
