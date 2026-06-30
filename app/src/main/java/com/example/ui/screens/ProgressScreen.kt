package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.data.WeightLog
import com.example.ui.theme.*
import com.example.viewmodel.GymViewModel

@Composable
fun ProgressScreen(
    viewModel: GymViewModel,
    userProfile: UserProfile
) {
    val weightLogs by viewModel.weightLogs.collectAsState()
    var newWeightStr by remember { mutableStateOf("") }
    var showConfirmDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Title
        Text(
            text = "تتبع الوزن والنمو العضلي 📈",
            style = MaterialTheme.typography.headlineSmall,
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            textAlign = TextAlign.Right
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Weight Logging Input Card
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
                            text = "سجل وزنك اليومي لتحديث الرسم البياني:",
                            fontWeight = FontWeight.Bold,
                            color = SecondaryGold,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    val w = newWeightStr.toDoubleOrNull()
                                    if (w != null && w > 30.0 && w < 250.0) {
                                        viewModel.logNewWeight(w)
                                        newWeightStr = ""
                                        showConfirmDialog = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("log_new_weight_button")
                            ) {
                                Text("تسجيل 💾", color = DarkBackground, fontWeight = FontWeight.Bold)
                            }

                            OutlinedTextField(
                                value = newWeightStr,
                                onValueChange = { newWeightStr = it },
                                label = { Text("الوزن الحالي (كجم)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("new_weight_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryOrange,
                                    unfocusedBorderColor = SurfaceLighter,
                                    focusedTextColor = TextWhite,
                                    unfocusedTextColor = TextWhite
                                )
                            )
                        }
                    }
                }
            }

            // 2. High Fidelity Weight Canvas Chart
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, SurfaceLighter),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "مخطط الوزن والكتلة العضلية العام 📊",
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "منحنى تطور الوزن منذ بدء التضخيم",
                            color = TextGray,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        if (weightLogs.size < 2) {
                            // Empty state chart placeholder
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .background(SurfaceLighter, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("📈", fontSize = 32.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "قم بتسجيل وزنك لمدة يومين على الأقل لتفعيل الرسم البياني!",
                                        fontSize = 12.sp,
                                        color = TextGray,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                        } else {
                            // Custom Weight Canvas Line Chart
                            WeightLineChart(weightLogs)
                        }
                    }
                }
            }

            // 3. Bulking Stats Comparison
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Start weight vs current vs target
                    val currentWeight = weightLogs.lastOrNull()?.weightKg ?: userProfile.weightKg
                    val startWeight = weightLogs.firstOrNull()?.weightKg ?: userProfile.weightKg
                    val targetWeight = userProfile.targetWeightKg

                    StatSummaryCard(
                        title = "الهدف المأمول 🎯",
                        value = "$targetWeight كجم",
                        color = TertiarySteel,
                        modifier = Modifier.weight(1f)
                    )

                    StatSummaryCard(
                        title = "الوزن الحالي 🏋️‍♂️",
                        value = "$currentWeight كجم",
                        color = PrimaryOrange,
                        modifier = Modifier.weight(1f)
                    )

                    StatSummaryCard(
                        title = "وزن البداية 🏁",
                        value = "$startWeight كجم",
                        color = TextGray,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. Milestone Logs / Achievements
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
                            text = "إنجازات القوة والمستوى العام 🏆",
                            fontWeight = FontWeight.Bold,
                            color = SecondaryGold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        MilestoneRow("سكوات بالبار حر (Squat)", "80 كجم × 10 تكرار", "💪 بطل")
                        MilestoneRow("بنش برس مستوي (Bench Press)", "65 كجم × 8 تكرار", "🔥 تقدم")
                        MilestoneRow("سحب عالي للظهر (Lat)", "55 كجم × 12 تكرار", "🛡️ ثبات")
                    }
                }
            }
        }

        // Overlay dialog confirming weight log success
        if (showConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmDialog = false },
                confirmButton = {
                    TextButton(onClick = { showConfirmDialog = false }) {
                        Text("حسناً يا بطل", color = PrimaryOrange, fontWeight = FontWeight.Bold)
                    }
                },
                title = {
                    Text(
                        "تحديث الوزن بنجاح 👏",
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth(),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        "تم تسجيل وزنك اليوم وتحديث الرسوم البيانية لتطور العضلات ومستوى اللياقة البدنية العام في حسابك.",
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                containerColor = SurfaceDark,
                textContentColor = TextWhite,
                titleContentColor = SecondaryGold
            )
        }
    }
}

@Composable
fun WeightLineChart(logs: List<WeightLog>) {
    // Limit to last 8 logs for readability
    val displayLogs = remember(logs) { logs.takeLast(8) }
    
    val minWeight = remember(displayLogs) { (displayLogs.minOfOrNull { it.weightKg } ?: 50.0) - 2.0 }
    val maxWeight = remember(displayLogs) { (displayLogs.maxOfOrNull { it.weightKg } ?: 100.0) + 2.0 }
    val weightRange = maxWeight - minWeight

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .padding(top = 16.dp, bottom = 16.dp, start = 24.dp, end = 24.dp)
            .testTag("weight_line_canvas")
    ) {
        val width = size.width
        val height = size.height
        val pointsCount = displayLogs.size

        val stepX = width / (pointsCount - 1).coerceAtLeast(1)

        val path = Path()
        val fillPath = Path()
        val points = mutableListOf<Offset>()

        displayLogs.forEachIndexed { index, log ->
            val ratioY = if (weightRange > 0) (log.weightKg - minWeight) / weightRange else 0.5
            val x = index * stepX
            val y = (height - (ratioY * height)).toFloat()
            val offset = Offset(x, y)
            points.add(offset)

            if (index == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, height)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }

            if (index == pointsCount - 1) {
                fillPath.lineTo(x, height)
                fillPath.close()
            }
        }

        // 1. Draw background grid
        val gridLines = 4
        for (i in 0..gridLines) {
            val gridY = (height / gridLines) * i
            drawLine(
                color = SurfaceLighter,
                start = Offset(0f, gridY),
                end = Offset(width, gridY),
                strokeWidth = 1f
            )
        }

        // 2. Draw gradient shadow under the line
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(PrimaryOrange.copy(alpha = 0.25f), Color.Transparent)
            )
        )

        // 3. Draw primary glowing line
        drawPath(
            path = path,
            color = PrimaryOrange,
            style = Stroke(width = 4.dp.toPx())
        )

        // 4. Draw joints/dots and texts
        points.forEachIndexed { index, offset ->
            // Draw circle dot
            drawCircle(
                color = DarkBackground,
                radius = 6.dp.toPx(),
                center = offset
            )
            drawCircle(
                color = SecondaryGold,
                radius = 4.dp.toPx(),
                center = offset
            )

            // Draw weight text above dot
            val weightText = "${displayLogs[index].weightKg}"
            drawContext.canvas.nativeCanvas.drawText(
                weightText,
                offset.x - 20f,
                offset.y - 20f,
                android.graphics.Paint().apply {
                    color = android.graphics.Color.WHITE
                    textSize = 30f
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                }
            )

            // Draw date text below
            val rawDate = displayLogs[index].date
            val displayDate = try {
                rawDate.substring(5) // Just show MM-DD
            } catch (e: Exception) {
                rawDate
            }
            drawContext.canvas.nativeCanvas.drawText(
                displayDate,
                offset.x - 25f,
                height + 25f,
                android.graphics.Paint().apply {
                    color = android.graphics.Color.GRAY
                    textSize = 24f
                }
            )
        }
    }
}

@Composable
fun StatSummaryCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceDark,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, SurfaceLighter),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, color = TextGray, fontSize = 11.sp, textAlign = TextAlign.Center)
            Text(
                value,
                color = color,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun MilestoneRow(
    title: String,
    stats: String,
    badge: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = SurfaceLighter,
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = badge,
                color = SecondaryGold,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(stats, color = TextGray, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
        }
    }
    Divider(color = SurfaceLighter)
}
