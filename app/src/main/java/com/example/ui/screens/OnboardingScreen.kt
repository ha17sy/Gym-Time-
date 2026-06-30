package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.GymViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    viewModel: GymViewModel,
    onOnboardingComplete: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var heightStr by remember { mutableStateOf("") }
    var weightStr by remember { mutableStateOf("") }
    var ageStr by remember { mutableStateOf("") }
    var targetWeightStr by remember { mutableStateOf("") }
    var activityLevel by remember { mutableStateOf("MEDIUM") } // "LOW", "MEDIUM", "HIGH"
    var errorMsg by remember { mutableStateOf("") }

    val isSaving by viewModel.isOnboardingSaving.collectAsState()

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Decorative background gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(PrimaryOrange.copy(alpha = 0.15f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(24.dp)
                .padding(top = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Logo/App title
            Surface(
                color = PrimaryOrange.copy(alpha = 0.1f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        "💪",
                        fontSize = 36.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "مرحباً بك في ضخامة",
                style = MaterialTheme.typography.headlineMedium,
                color = TextWhite,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = "دليلك الذكي للتضخيم وبناء الكتلة العضلية النظيفة",
                style = MaterialTheme.typography.bodyMedium,
                color = TextGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, SurfaceLighter),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "أدخل بياناتك لحساب سعراتك وبرنامجك المخصص:",
                        style = MaterialTheme.typography.titleMedium,
                        color = SecondaryGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Right
                    )

                    // Name Input
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("الاسم") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("name_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryOrange,
                            focusedLabelColor = PrimaryOrange,
                            unfocusedBorderColor = SurfaceLighter,
                            unfocusedLabelColor = TextGray,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Height Input
                        OutlinedTextField(
                            value = heightStr,
                            onValueChange = { heightStr = it },
                            label = { Text("الطول (سم)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("height_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryOrange,
                                focusedLabelColor = PrimaryOrange,
                                unfocusedBorderColor = SurfaceLighter,
                                unfocusedLabelColor = TextGray,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            )
                        )

                        // Weight Input
                        OutlinedTextField(
                            value = weightStr,
                            onValueChange = { weightStr = it },
                            label = { Text("الوزن الحالي (كجم)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("weight_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryOrange,
                                focusedLabelColor = PrimaryOrange,
                                unfocusedBorderColor = SurfaceLighter,
                                unfocusedLabelColor = TextGray,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Age Input
                        OutlinedTextField(
                            value = ageStr,
                            onValueChange = { ageStr = it },
                            label = { Text("العمر") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("age_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryOrange,
                                focusedLabelColor = PrimaryOrange,
                                unfocusedBorderColor = SurfaceLighter,
                                unfocusedLabelColor = TextGray,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            )
                        )

                        // Target Weight Input
                        OutlinedTextField(
                            value = targetWeightStr,
                            onValueChange = { targetWeightStr = it },
                            label = { Text("الوزن المستهدف (كجم)") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("target_weight_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryOrange,
                                focusedLabelColor = PrimaryOrange,
                                unfocusedBorderColor = SurfaceLighter,
                                unfocusedLabelColor = TextGray,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            )
                        )
                    }

                    // Activity Level Header
                    Text(
                        text = "مستوى النشاط البدني الأسبوعي:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextWhite,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Right
                    )

                    // Segmented / Column selection for Activity Level
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(
                            Triple("LOW", "خامل (قليل النشاط، عمل مكتبي)", "معدل الحرق منخفض"),
                            Triple("MEDIUM", "نشاط متوسط (تمارين 3 - 5 أيام بالسبوع)", "معدل الحرق معتدل"),
                            Triple("HIGH", "نشاط عالي جداً (تمارين يومية مكثفة)", "معدل الحرق مرتفع")
                        ).forEach { (level, title, desc) ->
                            val isSelected = activityLevel == level
                            Surface(
                                onClick = { activityLevel = level },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) PrimaryOrange.copy(alpha = 0.15f) else SurfaceLighter,
                                border = if (isSelected) BorderStroke(1.5.dp, PrimaryOrange) else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { activityLevel = level },
                                        colors = RadioButtonDefaults.colors(selectedColor = PrimaryOrange)
                                    )
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        modifier = Modifier.weight(1f).padding(end = 12.dp)
                                    ) {
                                        Text(title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(desc, color = TextGray, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = errorMsg.isNotEmpty()) {
                        Text(
                            text = errorMsg,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Button(
                        onClick = {
                            val h = heightStr.toDoubleOrNull()
                            val w = weightStr.toDoubleOrNull()
                            val a = ageStr.toIntOrNull()
                            val tw = targetWeightStr.toDoubleOrNull()

                            if (name.isBlank() || h == null || w == null || a == null || tw == null) {
                                errorMsg = "يرجى ملء جميع الحقول بشكل صحيح يا بطل!"
                            } else if (h < 100 || h > 250 || w < 30 || w > 250 || a < 10 || a > 90) {
                                errorMsg = "يرجى إدخال قيم منطقية للطول والوزن والعمر."
                            } else {
                                errorMsg = ""
                                viewModel.saveProfile(
                                    name = name,
                                    heightCm = h,
                                    weightKg = w,
                                    age = a,
                                    activityLevel = activityLevel,
                                    targetWeightKg = tw
                                )
                                onOnboardingComplete()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_onboarding_button"),
                        enabled = !isSaving
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(color = DarkBackground, modifier = Modifier.size(24.dp))
                        } else {
                            Text(
                                "احسب احتياجي وابدأ التضخيم 🚀",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkBackground
                            )
                        }
                    }
                }
            }
        }
    }
}
