package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CommunityPostEntity
import com.example.ui.theme.*
import com.example.viewmodel.GymViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CommunityScreen(
    viewModel: GymViewModel,
    userName: String
) {
    val posts by viewModel.communityPosts.collectAsState()
    var postContent by remember { mutableStateOf("") }
    var aliasName by remember { mutableStateOf(userName) }

    // Prepopulate community with realistic bulking posts if empty
    LaunchedEffect(posts) {
        if (posts.isEmpty()) {
            viewModel.addPost(
                "يا شباب، تمرين الدفع اليوم كان حكاية! ضخ دم غير طبيعي في الصدر بعد تمرين الكروس كابل. ركزوا على الانقباض السلبي والراحة 90 ثانية 🏋️‍♂️💪",
                "الكابتن أحمد"
            )
            viewModel.addPost(
                "نصيحة غذائية مهمة للتضخيم: الشوفان المطحون مع زبدة الفول السوداني وموز وحليب كامل الدسم هو المنقذ لتغطية سعراتك اليومية بدون الشعور بالشبع المفرط. جربوه قبل التمرين بساعتين 🍌🥜",
                "البطل يوسف"
            )
            viewModel.addPost(
                "الحمد لله، اليوم كسرت رقم جديد في السكوات (Squat) بوزن 80 كجم لـ 8 تكرارات نظيفة! البداية كانت بـ 40 كجم فقط قبل شهرين. الاستمرار هو سر الضخامة عضلات الأرجل هي الأساس 🦵🏆",
                "أبو العضلات"
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Header
        Text(
            text = "مجتمع الأبطال التفاعلي 🤝",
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
            // New Post Entry Card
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
                            text = "شارك تجربتك وحفّز زملائك في النادي ✍️",
                            fontWeight = FontWeight.Bold,
                            color = SecondaryGold,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Alias input
                        OutlinedTextField(
                            value = aliasName,
                            onValueChange = { aliasName = it },
                            label = { Text("اسم الشهرة في المجتمع") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("community_alias_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryOrange,
                                unfocusedBorderColor = SurfaceLighter,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Post content input
                        OutlinedTextField(
                            value = postContent,
                            onValueChange = { postContent = it },
                            placeholder = { Text("اكتب منشورك هنا... (تمرين اليوم، وجبة تضخيم، نصيحة، كسر رقم قوة...)") },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("community_post_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryOrange,
                                unfocusedBorderColor = SurfaceLighter,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                if (postContent.isNotBlank()) {
                                    viewModel.addPost(postContent, aliasName)
                                    postContent = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("publish_post_button")
                        ) {
                            Text("نشر في المجتمع 🚀", color = DarkBackground, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            // Post feed
            items(posts) { post ->
                PostItemCard(
                    post = post,
                    onLikeClick = { viewModel.toggleLikePost(post) }
                )
            }
        }
    }
}

@Composable
fun PostItemCard(
    post: CommunityPostEntity,
    onLikeClick: () -> Unit
) {
    val scaleHeart by animateFloatAsState(
        targetValue = if (post.userLiked) 1.25f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
    )

    val postTime = remember(post.timestamp) {
        val sdf = SimpleDateFormat("HH:mm - yyyy/MM/dd", Locale.getDefault())
        sdf.format(Date(post.timestamp))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SurfaceLighter),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("post_item_${post.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.End
        ) {
            // User Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = post.username,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryGold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = postTime,
                        color = TextGray,
                        fontSize = 10.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    color = PrimaryOrange.copy(alpha = 0.15f),
                    shape = CircleShape,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "👑",
                            fontSize = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Post Content
            Text(
                text = post.content,
                color = TextWhite,
                fontSize = 13.sp,
                textAlign = TextAlign.Right,
                lineHeight = 20.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            Divider(color = SurfaceLighter, modifier = Modifier.padding(bottom = 8.dp))

            // Like / Interact Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start, // Like on the left side
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onLikeClick() },
                    modifier = Modifier.size(32.dp).testTag("like_post_button_${post.id}")
                ) {
                    Text(
                        text = if (post.userLiked) "❤️" else "🖤",
                        fontSize = 18.sp,
                        modifier = Modifier.scale(scaleHeart)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (post.likesCount > 0) "${post.likesCount} إعجاب" else "تشجيع",
                    color = if (post.userLiked) PrimaryOrange else TextGray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
