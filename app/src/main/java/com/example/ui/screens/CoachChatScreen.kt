package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CoachMessageEntity
import com.example.ui.theme.*
import com.example.viewmodel.GymViewModel
import kotlinx.coroutines.launch

@Composable
fun CoachChatScreen(viewModel: GymViewModel) {
    val messages by viewModel.coachMessages.collectAsState()
    val isTyping by viewModel.isCoachTyping.collectAsState()
    var textInput by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    // Welcoming message if chat is empty
    LaunchedEffect(messages) {
        if (messages.isEmpty()) {
            val userProfile = viewModel.userProfile.value
            val greeting = """
                أهلاً بك يا بطل ${userProfile?.name ?: ""}! أنا مدربك الشخصي الكابتن كريم 🏋️‍♂️👑.
                لقد راجعت بياناتك: طولك ${userProfile?.heightCm ?: ""} سم، ووزنك الحالي ${userProfile?.weightKg ?: ""} كجم، ومعدل السعرات المحسوب للضخامة النظيفة هو ${userProfile?.dailyCalorieTarget ?: ""} سعرة حرارية.
                أنا هنا لمساعدتك خطوة بخطوة في النادي والمنزل! يمكنك سؤالي عن:
                1. طريقة لعب أي تمرين وكيفية استخدام الماكينات بدقة.
                2. تقسيم وجباتك للتضخيم السريع وتجنب تراكم الدهون.
                3. تنظيم فترات الراحة بين المجموعات لضمان أفضل أداء بدني.
                اسألني أي سؤال يخطر في بالك ودعنا نبني جسداً حديدياً معاً! 💪🔥
            """.trimIndent()
            viewModel.sendMessageToCoach(greeting) // Prepopulate with a simulated first coach greeting
        }
        
        // Auto scroll to bottom
        if (messages.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(messages.size - 1)
            }
        }
    }

    // Auto scroll to bottom when coach is typing
    LaunchedEffect(isTyping) {
        if (isTyping && messages.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(messages.size - 1)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Coach Profile Header
        Surface(
            color = SurfaceDark,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "الكابتن كريم - مدربك الشخصي",
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        fontSize = 15.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = AccentGreen,
                            shape = CircleShape,
                            modifier = Modifier.size(8.dp)
                        ) {}
                        Text(
                            text = if (isTyping) "يكتب الآن..." else "متصل بالذكاء الاصطناعي",
                            color = if (isTyping) PrimaryOrange else TextGray,
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                // Trainer Avatar
                Surface(
                    color = PrimaryOrange.copy(alpha = 0.15f),
                    shape = CircleShape,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("👑", fontSize = 24.sp)
                    }
                }
            }
        }

        // Chat Message Area
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
        ) {
            items(messages) { msg ->
                MessageBubble(msg)
            }

            // Coach Typing Indicator bubble
            if (isTyping) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Surface(
                            color = SurfaceDark,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.padding(end = 60.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                TypingDot(delayMillis = 0)
                                TypingDot(delayMillis = 200)
                                TypingDot(delayMillis = 400)
                            }
                        }
                    }
                }
            }
        }

        // Message Input Row
        Surface(
            color = SurfaceDark,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .imePadding(), // Ensure it moves above the keyboard nicely
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Send Button (Left)
                IconButton(
                    onClick = {
                        if (textInput.isNotBlank()) {
                            viewModel.sendMessageToCoach(textInput)
                            textInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .background(PrimaryOrange, CircleShape)
                        .testTag("send_coach_message_button"),
                    enabled = !isTyping
                ) {
                    Text("⬆️", color = DarkBackground, fontWeight = FontWeight.Bold)
                }

                // Input Field (Right)
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = {
                        Text(
                            "اسأل الكوتش (مثال: كيف ألعب سكوات؟)",
                            textAlign = TextAlign.Right,
                            fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("coach_chat_input"),
                    singleLine = true,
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

@Composable
fun MessageBubble(message: CoachMessageEntity) {
    val isUser = message.sender == "user"
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isUser) PrimaryOrange.copy(alpha = 0.15f) else SurfaceDark,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            border = if (isUser) BorderStroke(1.dp, PrimaryOrange.copy(alpha = 0.4f)) else null,
            modifier = Modifier
                .padding(
                    start = if (isUser) 48.dp else 0.dp,
                    end = if (isUser) 0.dp else 48.dp
                )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = message.content,
                    color = TextWhite,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun TypingDot(delayMillis: Int) {
    val infiniteTransition = rememberInfiniteTransition()
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(delayMillis)
        )
    )

    Box(
        modifier = Modifier
            .size(6.dp)
            .clip(CircleShape)
            .background(SecondaryGold.copy(alpha = scale))
    )
}
