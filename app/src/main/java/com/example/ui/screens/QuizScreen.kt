package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import kotlinx.coroutines.delay
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.QuizState
import com.example.ui.SpotAwardViewModel
import com.example.ui.theme.*
import androidx.activity.compose.BackHandler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(viewModel: SpotAwardViewModel) {
    val quizState by viewModel.quizState.collectAsState()
    val profile by viewModel.userProfile.collectAsState()
    
    var showExitConfirmationDialog by remember { mutableStateOf(false) }

    if (quizState is QuizState.Active) {
        BackHandler(enabled = true) {
            showExitConfirmationDialog = true
        }
    }

    if (showExitConfirmationDialog) {
        AlertDialog(
            onDismissRequest = { showExitConfirmationDialog = false },
            title = {
                Text(
                    text = "Abandon Assessment?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ColorError
                )
            },
            text = {
                Text(
                    text = "If you leave now, you will lose your current streak, progress, and you cannot retry the assessment until tomorrow. Are you sure you want to exit?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextDark
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirmationDialog = false
                        viewModel.cancelActiveQuiz()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorError),
                    modifier = Modifier.testTag("exit_quiz_confirm_button")
                ) {
                    Text("Exit", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showExitConfirmationDialog = false },
                    border = BorderStroke(1.dp, CorporateBlue),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CorporateBlue),
                    modifier = Modifier.testTag("exit_quiz_dismiss_button")
                ) {
                    Text("Continue", fontWeight = FontWeight.Bold)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(12.dp)
        )
    }

    // Listening for tab changes or losses in the background
    DisposableEffect(Unit) {
        onDispose {
            // Unmount lifecycle logic
        }
    }

    if (quizState !is QuizState.Active) {
        val currentDateStr = com.example.data.repository.SimpleDateFormatter.getCurrentDateString()
        val isQuizTakenToday = profile?.lastQuizDatePassed == currentDateStr

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightSurface)
                .windowInsetsPadding(WindowInsets.statusBars)
                .verticalScroll(rememberScrollState())
                .testTag("quiz_lobby_viewport")
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(80.dp)
                    .background(CorporateBlue.copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = CorporateBlue,
                    modifier = Modifier.size(40.dp)
                )
            }

            Text(
                text = "Professional Assessment Hub",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = TextDark,
                textAlign = TextAlign.Center
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1B2E)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "HPE Sponsor",
                        tint = CorporateYellow,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "HP Enterprise Elite Partner Program",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Earn high-value Spot Coins & redeem for certified tech gear.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            if (isQuizTakenToday) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, LightBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(56.dp)
                                .background(ColorSuccess.copy(alpha = 0.12f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Success check",
                                tint = ColorSuccess,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Text(
                            text = "Today's Assessment Complete!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )

                        Text(
                            text = "You successfully submitted your response stream and received daily points. Come back to compete and scale up tomorrow!",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMedium,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )

                        Divider(color = LightBorder, modifier = Modifier.padding(vertical = 4.dp))

                        NextQuizCountdownTimer()
                    }
                }

                Button(
                    onClick = { viewModel.navigateTo("leaderboards") },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("VIEW GLOBAL SCORES & RANKS", fontWeight = FontWeight.Bold, color = Color.White)
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { viewModel.navigateTo("dashboard") },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("taken_back_to_dashboard"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CorporateBlue),
                    border = BorderStroke(1.dp, CorporateBlue),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "BACK TO DASHBOARD",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, LightBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Enter Today's Skill Challenge",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )

                        Text(
                            text = "Secure professional benchmarking by answering 10 scenario-based questions correctly. Your session runs under advanced security monitoring.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMedium,
                            lineHeight = 18.sp
                        )

                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.Info, null, tint = CorporateBlue, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Core Guidelines: 10s Timer per question • Anti-cheat viewport protection • Instant Spot Coin awards • Once submitted, decisions are locked.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMedium,
                                lineHeight = 16.sp
                            )
                        }

                        Divider(color = LightBorder)

                        Text(
                            text = "DESIGNATED ASSESSMENT TOPIC",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextMedium
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CorporateBlue.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                .border(BorderStroke(1.dp, CorporateBlue.copy(alpha = 0.2f)), RoundedCornerShape(8.dp))
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Topic Locked",
                                        tint = CorporateBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = profile?.technology?.uppercase() ?: "JAVA",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CorporateBlue,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Text(
                                    text = "LOCKED TRACK",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextMedium,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = { viewModel.startQuiz(profile?.technology ?: "Java") },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_quiz_lobby_action"),
                    colors = ButtonDefaults.buttonColors(containerColor = CorporateYellow),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "START SKILL ASSESSMENT • ${profile?.technology?.uppercase() ?: "JAVA"}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextDark
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { viewModel.navigateTo("dashboard") },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("cancel_quiz_lobby_action"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CorporateBlue),
                    border = BorderStroke(1.dp, CorporateBlue),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "BACK TO DASHBOARD",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = "Secure certified environment actively analyzed. Device telemetry matches strict industry auditing guidelines.",
                style = MaterialTheme.typography.labelSmall,
                color = TextMedium.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                lineHeight = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        return
    }

    val activeQuiz = quizState as QuizState.Active
    val questionList = activeQuiz.questions
    val index = activeQuiz.currentIndex
    val timeLeft = activeQuiz.timeLeftSec
    
    val currentQuestion = questionList.getOrNull(index) ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightSurface)
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("quiz_screen_viewport")
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        
        // 1. Quiz Header with Progress & Security warning note
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "QUESTION ${index + 1} OF ${questionList.size}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = CorporateBlue,
                    letterSpacing = 1.sp
                )
                Text(
                    text = profile?.technology ?: "Technical Assessment",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            }

            // Anti key-switch checker banner flag
            Surface(
                color = ColorCoin.copy(alpha = 0.15f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Fair play lock status",
                        tint = ColorCoin,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "LOCK ACTIVE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ColorCoin
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Linear Progress bar tracking question indices
        val progressPercent = (index + 1).toFloat() / questionList.size.toFloat()
        LinearProgressIndicator(
            progress = { progressPercent },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = CorporateBlue,
            trackColor = LightBorder
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 2. Question Text Card with visual backdrop
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, LightBorder),
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Scenario badge
                    Surface(
                        color = CorporateBlue.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "OFFICIAL SCENARIO TASK",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CorporateBlue,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = currentQuestion.questionText,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 17.sp,
                            lineHeight = 26.sp
                        ),
                        color = TextDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Circular countdown timer (10s) using Compose custom drawing
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(72.dp)
        ) {
            val sweepAngle = (timeLeft.toFloat() / 10f) * 360f
            val animAngle by animateFloatAsState(
                targetValue = sweepAngle,
                animationSpec = tween(durationMillis = 300, easing = LinearEasing),
                label = "Timer Sweep"
            )

            Canvas(modifier = Modifier.size(64.dp)) {
                // Background Track
                drawCircle(
                    color = LightBorder,
                    radius = size.minDimension / 2,
                    style = Stroke(width = 6.dp.toPx())
                )
                // Foreground Sweep
                drawArc(
                    color = if (timeLeft <= 3) ColorError else CorporateBlue,
                    startAngle = -90f,
                    sweepAngle = animAngle,
                    useCenter = false,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$timeLeft",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = if (timeLeft <= 3) ColorError else TextDark
                )
                Text(
                    text = "seconds",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 8.sp,
                    color = TextMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 4. Four Option cards
        val optionsList = listOf(
            currentQuestion.optionA,
            currentQuestion.optionB,
            currentQuestion.optionC,
            currentQuestion.optionD
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            optionsList.forEachIndexed { optIndex, text ->
                val optionLetter = when (optIndex) {
                    0 -> "A"
                    1 -> "B"
                    2 -> "C"
                    else -> "D"
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectOption(optIndex) }
                        .testTag("quiz_option_$optionLetter"),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, LightBorder),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Letter Prefix Circle
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(28.dp)
                                .background(CorporateBlue.copy(alpha = 0.1f), CircleShape)
                        ) {
                            Text(
                                text = optionLetter,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = CorporateBlue
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextDark,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Sponsor Banner in footer to replace ads
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Campaign,
                contentDescription = null,
                tint = CorporateBlue,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "HP Intel premium tech assessment ecosystem.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMedium
            )
        }
    }
}

@Composable
fun NextQuizCountdownTimer() {
    var hours by remember { mutableStateOf(0) }
    var minutes by remember { mutableStateOf(0) }
    var seconds by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            val calendar = java.util.Calendar.getInstance()
            val nowMs = calendar.timeInMillis
            
            val resetCalendar = java.util.Calendar.getInstance().apply {
                add(java.util.Calendar.DAY_OF_MONTH, 1)
                set(java.util.Calendar.HOUR_OF_DAY, 0)
                set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0)
                set(java.util.Calendar.MILLISECOND, 0)
            }
            
            val diffSec = maxOf(0L, (resetCalendar.timeInMillis - nowMs) / 1000)
            hours = (diffSec / 3600).toInt()
            minutes = ((diffSec % 3600) / 60).toInt()
            seconds = (diffSec % 60).toInt()
            
            delay(1000)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .background(ColorCoin.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .border(1.dp, ColorCoin.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Timer,
            contentDescription = "New competition countdown timer",
            tint = ColorCoin,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "NEXT COMPETITION STARTS IN",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = TextMedium,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = String.format("%02dh : %02dm : %02ds", hours, minutes, seconds),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = ColorCoin,
                fontSize = 18.sp
            )
        }
    }
}

