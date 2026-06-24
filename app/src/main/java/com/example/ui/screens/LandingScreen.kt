package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.SpotAwardViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandingScreen(viewModel: SpotAwardViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val onboardingTech by viewModel.onboardingTech.collectAsState()
    val onboardingExp by viewModel.onboardingExp.collectAsState()
    val loginEmail by viewModel.loginEmailInput.collectAsState()
    val loginPass by viewModel.loginPasswordInput.collectAsState()
    val loginReferral by viewModel.loginReferralInput.collectAsState()
    val isOtpMode by viewModel.isOtpLoginMode.collectAsState()
    val otpInput by viewModel.otpUserInput.collectAsState()
    val otpSentCode by viewModel.otpSentCode.collectAsState()
    val statusMessage by viewModel.loginStatusMessage.collectAsState()

    var signupStep by remember { mutableStateOf(1) }

    val context = LocalContext.current
    val imageResId = context.resources.getIdentifier(
        "professional_showcase_banner_1782124185074", 
        "drawable", 
        context.packageName
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("landing_screen_parent"),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Core Banner & Title Section
        if (currentScreen != "signup" || signupStep < 4) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, LightBorder, RoundedCornerShape(16.dp))
                ) {
                    if (imageResId != 0) {
                        Image(
                            painter = painterResource(id = imageResId),
                            contentDescription = "Spot Award Professional Banner",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(listOf(CorporateBlue, Color(0xFF003780))))
                        )
                    }
                    // Ambient Overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f))
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Surface(
                            color = CorporateYellow,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            Text(
                                text = "OFFICIAL Skill Arena",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "Spot Award",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // CONDITIONAL BRANCHES (landing / login / signup / select_tech)
        when (currentScreen) {
            "landing" -> {
                item {
                    Text(
                        text = "Your Skills. Elevated.",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 30.sp,
                            letterSpacing = (-0.5).sp,
                            lineHeight = 36.sp
                        ),
                        color = TextDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )

                    Text(
                        text = "Step into the elite professional arena. Solve corporate scenarios, prove industry-level expertise, and redeem rewards with top brands.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            lineHeight = 22.sp
                        ),
                        color = TextMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Elegant Premium Sponsor Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1E36)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(CorporateYellow.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Campaign,
                                    contentDescription = "Sponsor Logo",
                                    tint = CorporateYellow,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "DAILY ASSESSMENT SPONSOR",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CorporateYellow,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "Hewlett Packard Enterprise Elite",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Professional CTA Buttons
                    Button(
                        onClick = { viewModel.navigateTo("login") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("get_started_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LockOpen,
                                contentDescription = "Security login",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Get Started (Log In with Credentials)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { viewModel.navigateTo("signup") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CorporateBlue),
                        border = BorderStroke(1.5.dp, CorporateBlue)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = "Sign Up",
                                tint = CorporateBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Register Professional Account",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = CorporateBlue
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Professional pillars
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            Triple(Icons.Filled.Security, "Anti-Cheat\nEngine", "Active Device\nAudits"),
                            Triple(Icons.Filled.EmojiEvents, "Fair Play\nAwards", "Genuine Coins\nPool"),
                            Triple(Icons.Filled.TrendingUp, "Leaderboards\n", "Highest correct\nscore wins")
                        ).forEach { (icon, title, desc) ->
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, LightBorder),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(42.dp)
                                            .background(CorporateBlue.copy(alpha = 0.08f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = title,
                                            tint = CorporateBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TextDark,
                                        textAlign = TextAlign.Center,
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMedium,
                                        textAlign = TextAlign.Center,
                                        fontSize = 9.sp,
                                        lineHeight = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            "login" -> {
                item {
                    val textFieldColors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextDark,
                        unfocusedTextColor = TextDark,
                        focusedLabelColor = CorporateBlue,
                        unfocusedLabelColor = TextMedium,
                        focusedBorderColor = CorporateBlue,
                        unfocusedBorderColor = LightBorder,
                        focusedLeadingIconColor = CorporateBlue,
                        unfocusedLeadingIconColor = TextMedium,
                        focusedPlaceholderColor = TextMedium,
                        unfocusedPlaceholderColor = TextMedium
                    )

                    Text(
                        text = "Welcome Back to Spot Award",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextDark,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Enter corporate credentials or verify identity via fast SMS OTP codes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMedium,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (!isOtpMode) {
                        // Regular Email / Password Inputs
                        OutlinedTextField(
                            value = loginEmail,
                            onValueChange = { viewModel.loginEmailInput.value = it },
                            label = { Text("Professional Email") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("email_input"),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Email, "Email") },
                            colors = textFieldColors
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = loginPass,
                            onValueChange = { viewModel.loginPasswordInput.value = it },
                            label = { Text("Password") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("password_input"),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            leadingIcon = { Icon(Icons.Default.Lock, "PasswordSecure") },
                            colors = textFieldColors
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { viewModel.loginWithEmail() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("login_submit"),
                            colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Verify & Login")
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "— OR VERIFY WITH MOBILE SMS —",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMedium
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { viewModel.initiateOtpFlow("+1 (555) 0192-332") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CorporateYellow),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.PhoneAndroid, "OTP verification", tint = TextDark)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Fast OTP Authentication", color = TextDark, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        // OTP verification Mode
                        Text(
                            text = "We sent you a verification code to authenticate your login safely.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMedium
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = { viewModel.otpUserInput.value = it },
                            label = { Text("4-digit SMS OTP Code") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_input"),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Default.PhoneAndroid, "OTP Icon") },
                            colors = textFieldColors
                        )

                        if (otpSentCode.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = CorporateYellow.copy(alpha = 0.15f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Campaign, "Code Alert", tint = CorporateBlue)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Simulated SMS Alert: Your code is $otpSentCode",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { viewModel.verifyOtp() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("verify_otp_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Verify Code & Complete")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        TextButton(onClick = { viewModel.isOtpLoginMode.value = false }) {
                            Text("Go back to password options", color = CorporateBlue)
                        }
                    }

                    // Status Alerts
                    if (statusMessage.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ColorError,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Back Navigation
                    TextButton(onClick = { 
                        viewModel.isOtpLoginMode.value = false
                        viewModel.navigateTo("landing") 
                    }) {
                        Icon(Icons.Default.ArrowBack, "Back icon", tint = CorporateBlue)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Back to Landing Arena", color = CorporateBlue)
                    }
                }
            }

            "signup" -> {
                item {
                    var usernameInput by remember { mutableStateOf("") }
                    var signupEmailInput by remember { mutableStateOf("") }
                    var signupPasswordInput by remember { mutableStateOf("") }
                    var techSearchQuery by remember { mutableStateOf("") }
                    var selectedExpOption by remember { mutableStateOf("3-5 Years") }
                    var isTechDropdownExpanded by remember { mutableStateOf(false) }

                    var whatsappNumberInput by remember { mutableStateOf("") }
                    var whatsappOtpSent by remember { mutableStateOf(false) }
                    var whatsappOtpSentCode by remember { mutableStateOf("") }
                    var whatsappOtpInput by remember { mutableStateOf("") }
                    var whatsappVerified by remember { mutableStateOf(false) }

                    val preDefinedTechs = remember {
                        listOf("Java", "React", "Spring Boot", "AWS", "SAP SD", "Workday", "Salesforce", "Appian", "DevOps")
                    }

                    // Simple Step Indicator Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 1..6) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (signupStep == i) CorporateBlue else LightBorder)
                            )
                            if (i < 6) {
                                Spacer(modifier = Modifier.width(16.dp))
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height(2.dp)
                                        .background(if (signupStep > i) CorporateBlue else LightBorder)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Step Cases
                    when (signupStep) {
                        1 -> {
                            // Slide 1: What is Spot Award & Payment info
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(CorporateBlue.copy(alpha = 0.1f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "What is Spot Award",
                                        tint = CorporateBlue,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "What is Spot Award?",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Spot Award is an exclusive continuous micro-credential and gamified tech assessment platform. Under corporate sponsorship, experts tackle real-world development scenes, earn Spot Coins, and benchmark their mastery against international rankings.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMedium,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 21.sp
                                )
                                
                                Spacer(modifier = Modifier.height(20.dp))

                                // IMPORTANT Payment Notice Card
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = CorporateYellow.copy(alpha = 0.12f)),
                                    border = BorderStroke(1.5.dp, CorporateYellow),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AttachMoney,
                                            contentDescription = "Zero Cost",
                                            tint = TextDark,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = "Is there any payment?",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = TextDark
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Absolutely NOT! Spot Award is 100% free for developers. No registration fee, subscription charge, or deposit is ever requested.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMedium,
                                                lineHeight = 15.sp
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(28.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TextButton(onClick = { signupStep = 4 }) {
                                        Text("Skip directly to Register", color = TextMedium)
                                    }
                                    Button(
                                        onClick = { signupStep = 2 },
                                        colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Next: How it Works")
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Default.ArrowForward, "Next", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                        2 -> {
                            // Slide 2: How it works & security
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(CorporateBlue.copy(alpha = 0.1f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "How it works",
                                        tint = CorporateBlue,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "How Spot Award Works",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                val bulletPoints = listOf(
                                    "🎯 Select Focus: Pick your domain technology focus track (Java, AWS, React, DevOps, etc.).",
                                    "⏱️ 10 Scenario Challenges: Face 10 active developer scenarios. Tick-down security timers ensure quick response.",
                                    "🛡️ Active Cheating Guard: Focus window monitoring prevents tab-switching. Respect rules to keep high trust ratings!",
                                    "💰 Score Spot Coins: Correct responses earn basic cash tokens. Fast solvers lock bonus multiplier coins!"
                                )

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    bulletPoints.forEach { pt ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = LightSurface)
                                        ) {
                                            Text(
                                                text = pt,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = TextDark,
                                                modifier = Modifier.padding(12.dp),
                                                lineHeight = 16.sp
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(28.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TextButton(onClick = { signupStep = 1 }) {
                                        Icon(Icons.Default.ArrowBack, "Back", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Back", color = TextMedium)
                                    }
                                    Button(
                                        onClick = { signupStep = 3 },
                                        colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Next: Benefits")
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Default.ArrowForward, "Next", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                        3 -> {
                            // Slide 3: Benefits & rewards
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(CorporateBlue.copy(alpha = 0.1f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = "Benefits",
                                        tint = CorporateBlue,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Instructions & Your Benefits",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Accumulating a high Spot Coin balance opens up direct integration with our sponsor stores. Win workstations, premium server credits, and exclusive educational certificates perfectly tailored to your selected technology specialization.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMedium,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 21.sp
                                )

                                Spacer(modifier = Modifier.height(16.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        Icons.Default.Storefront to "Workstations",
                                        Icons.Default.Leaderboard to "Global Ranks",
                                        Icons.Default.Security to "Skill Audits"
                                    ).forEach { (icon, name) ->
                                        Card(
                                            modifier = Modifier.weight(1f),
                                            colors = CardDefaults.cardColors(containerColor = LightSurface)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Icon(icon, name, tint = CorporateBlue, modifier = Modifier.size(24.dp))
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(name, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = TextDark)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(28.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TextButton(onClick = { signupStep = 2 }) {
                                        Icon(Icons.Default.ArrowBack, "Back", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Back", color = TextMedium)
                                    }
                                    Button(
                                        onClick = { signupStep = 4 },
                                        colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Register Profile")
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Default.ArrowForward, "Next", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                        4 -> {
                            // Slide 4: Specialization & Track Selection (Step 1 of 3)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                                    colors = CardDefaults.cardColors(containerColor = CorporateBlue.copy(alpha = 0.05f)),
                                    border = BorderStroke(1.dp, CorporateBlue.copy(alpha = 0.2f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Computer,
                                            contentDescription = "Step 1 Icon",
                                            tint = CorporateBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "PROFILE SETUP - STEP 1 OF 3",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = CorporateBlue
                                        )
                                    }
                                }

                                Text(
                                    text = "Technology Specialist Track",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Text(
                                    text = "Select your core technology specialization and industry experience range.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMedium,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                val fieldColors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextDark,
                                    unfocusedTextColor = TextDark,
                                    focusedLabelColor = CorporateBlue,
                                    unfocusedLabelColor = TextMedium,
                                    focusedBorderColor = CorporateBlue,
                                    unfocusedBorderColor = LightBorder,
                                    focusedLeadingIconColor = CorporateBlue,
                                    unfocusedLeadingIconColor = TextMedium
                                )

                                // --- FIELD 1: Technology selection ---
                                Text(
                                    text = "SELECTED TECHNOLOGY TRACK *",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMedium,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = techSearchQuery,
                                        onValueChange = {
                                            techSearchQuery = it
                                            isTechDropdownExpanded = true
                                        },
                                        placeholder = { Text("Search or Type Technology Track (e.g. Java)") },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("signup_tech_input"),
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.Computer, "Tech Icon") },
                                        trailingIcon = {
                                            IconButton(onClick = { isTechDropdownExpanded = !isTechDropdownExpanded }) {
                                                Icon(
                                                    imageVector = if (isTechDropdownExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                                    contentDescription = "Expand suggestion list"
                                                )
                                            }
                                        },
                                        colors = fieldColors
                                    )
                                }

                                // Interactive autocomplete suggestions block
                                if (isTechDropdownExpanded) {
                                    val filteredTechs = preDefinedTechs.filter {
                                        it.contains(techSearchQuery.trim(), ignoreCase = true)
                                    }

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp)
                                            .border(1.dp, LightBorder, RoundedCornerShape(8.dp)),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(4.dp)
                                        ) {
                                            if (filteredTechs.isEmpty()) {
                                                Text(
                                                    text = "No direct matching technology found.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextMedium,
                                                    modifier = Modifier.padding(8.dp)
                                                )
                                            } else {
                                                filteredTechs.forEach { tech ->
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clickable {
                                                                techSearchQuery = tech
                                                                isTechDropdownExpanded = false
                                                            }
                                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = "Select option",
                                                            tint = CorporateBlue,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(
                                                            text = tech,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = TextDark
                                                        )
                                                    }
                                                }
                                            }

                                            Divider(color = LightBorder, thickness = 1.dp)

                                            // Special matching "Choose Other" item for waitlist
                                            val otherText = if (techSearchQuery.isBlank()) "Other Tech" else techSearchQuery.trim()
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(CorporateYellow.copy(alpha = 0.08f))
                                                    .clickable {
                                                        techSearchQuery = otherText
                                                        isTechDropdownExpanded = false
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Schedule,
                                                    contentDescription = "Select other option",
                                                    tint = CorporateBlue,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Choose Other: '$otherText' (Admin Waitlist)",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = TextDark
                                                )
                                            }
                                        }
                                    }
                                }

                                if (techSearchQuery.isNotBlank()) {
                                    val isListedTech = preDefinedTechs.any { it.equals(techSearchQuery.trim(), ignoreCase = true) }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isListedTech) ColorSuccess.copy(alpha = 0.06f) else CorporateYellow.copy(alpha = 0.08f)
                                        ),
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (isListedTech) ColorSuccess.copy(alpha = 0.3f) else CorporateYellow.copy(alpha = 0.5f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (isListedTech) Icons.Default.CheckCircle else Icons.Default.Warning,
                                                contentDescription = "Tech check",
                                                tint = if (isListedTech) ColorSuccess else CorporateBlue,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (isListedTech) {
                                                    "✅ Listed Core Track. You will gain immediate access to active daily quizzes, levels, and voucher redemptions!"
                                                } else {
                                                    "⚠️ Unlisted Custom Track. Submitting this will record an Admin Request and place you on the waitlist."
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextDark,
                                                lineHeight = 13.sp
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // --- FIELD 2: Work Experience level ---
                                Text(
                                    text = "WORK EXPERIENCE LEVEL *",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMedium,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                val expOptions = listOf("0-2 Years", "3-5 Years", "6-8 Years", "9+ Years")
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    expOptions.forEach { exp ->
                                        val isSelected = selectedExpOption == exp
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) CorporateBlue else LightSurface)
                                                .border(
                                                    1.dp,
                                                    if (isSelected) CorporateYellow else LightBorder,
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .clickable { selectedExpOption = exp }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = exp,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else TextDark,
                                                textAlign = TextAlign.Center,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(28.dp))

                                // Proceed Button
                                Button(
                                    onClick = {
                                        if (techSearchQuery.isBlank()) {
                                            viewModel.loginStatusMessage.value = "Please select or type a technology track before continuing."
                                        } else {
                                            viewModel.loginStatusMessage.value = ""
                                            signupStep = 5
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("signup_step_4_next"),
                                    colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Continue to Credentials", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Default.ArrowForward, "Next", modifier = Modifier.size(16.dp))
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                val errorMsg by viewModel.loginStatusMessage.collectAsState()
                                if (errorMsg.isNotEmpty()) {
                                    Text(
                                        text = errorMsg,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ColorError,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    TextButton(onClick = { signupStep = 3 }) {
                                        Text("< Back to Benefits", color = CorporateBlue)
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    TextButton(onClick = { viewModel.navigateTo("landing") }) {
                                        Text("Cancel and Go Home", color = ColorError)
                                    }
                                }
                            }
                        }

                        5 -> {
                            // Slide 5: Full Name & Account Credentials (Step 2 of 3)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                                    colors = CardDefaults.cardColors(containerColor = CorporateBlue.copy(alpha = 0.05f)),
                                    border = BorderStroke(1.dp, CorporateBlue.copy(alpha = 0.2f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = "Step 2 Icon",
                                            tint = CorporateBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "PROFILE SETUP - STEP 2 OF 3",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = CorporateBlue
                                        )
                                    }
                                }

                                Text(
                                    text = "Professional Credentials",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Text(
                                    text = "Enter your display name, corporate email address, and establish a secure password.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMedium,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                val fieldColors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextDark,
                                    unfocusedTextColor = TextDark,
                                    focusedLabelColor = CorporateBlue,
                                    unfocusedLabelColor = TextMedium,
                                    focusedBorderColor = CorporateBlue,
                                    unfocusedBorderColor = LightBorder,
                                    focusedLeadingIconColor = CorporateBlue,
                                    unfocusedLeadingIconColor = TextMedium
                                )

                                // --- FIELD 1: Display Username ---
                                Text(
                                    text = "DISPLAY USERNAME / FULL NAME *",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMedium,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                OutlinedTextField(
                                    value = usernameInput,
                                    onValueChange = { usernameInput = it },
                                    placeholder = { Text("e.g. Sally Rogers") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("signup_username_input"),
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.Person, "User Icon") },
                                    colors = fieldColors
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // --- FIELD 2: Email Address ---
                                Text(
                                    text = "CORPORATE EMAIL ADDRESS *",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMedium,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                OutlinedTextField(
                                    value = signupEmailInput,
                                    onValueChange = { signupEmailInput = it },
                                    placeholder = { Text("e.g. sally.rogers@company.com") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("signup_email_input"),
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.Email, "Email Icon") },
                                    colors = fieldColors
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // --- FIELD 3: Password ---
                                Text(
                                    text = "ACCOUNT PASSWORD *",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMedium,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                OutlinedTextField(
                                    value = signupPasswordInput,
                                    onValueChange = { signupPasswordInput = it },
                                    placeholder = { Text("Enter a secure password") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("signup_password_input"),
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.Lock, "Password Icon") },
                                    colors = fieldColors,
                                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                                )

                                Spacer(modifier = Modifier.height(28.dp))

                                // Proceed Button
                                Button(
                                    onClick = {
                                        if (usernameInput.isBlank()) {
                                            viewModel.loginStatusMessage.value = "Username is a mandatory field."
                                        } else if (signupEmailInput.isBlank() || !signupEmailInput.contains("@")) {
                                            viewModel.loginStatusMessage.value = "Please enter a valid email address."
                                        } else if (signupPasswordInput.length < 4) {
                                            viewModel.loginStatusMessage.value = "Password must be at least 4 characters."
                                        } else {
                                            viewModel.loginStatusMessage.value = ""
                                            signupStep = 6
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("signup_step_5_next"),
                                    colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Continue to Verification", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Default.ArrowForward, "Next", modifier = Modifier.size(16.dp))
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                val errorMsg by viewModel.loginStatusMessage.collectAsState()
                                if (errorMsg.isNotEmpty()) {
                                    Text(
                                        text = errorMsg,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ColorError,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    TextButton(onClick = { signupStep = 4 }) {
                                        Text("< Back to Specialization", color = CorporateBlue)
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    TextButton(onClick = { viewModel.navigateTo("landing") }) {
                                        Text("Cancel and Go Home", color = ColorError)
                                    }
                                }
                            }
                        }

                        6 -> {
                            // Slide 6: Mandatory WhatsApp Mobile OTP Verification (Step 3 of 3)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                                    colors = CardDefaults.cardColors(containerColor = CorporateBlue.copy(alpha = 0.05f)),
                                    border = BorderStroke(1.dp, CorporateBlue.copy(alpha = 0.2f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhoneAndroid,
                                            contentDescription = "Step 3 Icon",
                                            tint = CorporateBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "PROFILE SETUP - STEP 3 OF 3",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = CorporateBlue
                                        )
                                    }
                                }

                                Text(
                                    text = "Identity Security Binding",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Text(
                                    text = "Mandatory multi-factor verification. Bind your account with WhatsApp OTP to secure coin transactions and score dynamic challenge rewards.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMedium,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                // --- FIELD: MANDATORY WHATSAPP MOBILE OTP VERIFICATION ---
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                                    border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "MANDATORY WHATSAPP VERIFICATION *",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF166534),
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                        Text(
                                            text = "Bind your account with WhatsApp OTP to receive authentic award alerts & protect your Spot Coins balance.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF1E293B),
                                            lineHeight = 14.sp
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        OutlinedTextField(
                                            value = whatsappNumberInput,
                                            onValueChange = {
                                                if (it.all { char -> char.isDigit() || char == '+' || char == '-' || char == ' ' }) {
                                                    whatsappNumberInput = it
                                                    whatsappVerified = false // reset on change
                                                }
                                            },
                                            placeholder = { Text("e.g. +91 98765 43210") },
                                            label = { Text("WhatsApp Phone Number") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            leadingIcon = { Icon(Icons.Default.PhoneAndroid, "Phone Icon", tint = Color(0xFF15803D)) },
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = TextDark,
                                                unfocusedTextColor = TextDark,
                                                focusedLabelColor = Color(0xFF15803D),
                                                unfocusedLabelColor = Color(0xFF475569),
                                                focusedBorderColor = Color(0xFF15803D),
                                                unfocusedBorderColor = Color(0xFF86EFAC)
                                            )
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        if (!whatsappVerified) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End
                                            ) {
                                                Button(
                                                    onClick = {
                                                        if (whatsappNumberInput.trim().length < 10) {
                                                            viewModel.loginStatusMessage.value = "Please enter a valid 10+ digit WhatsApp number."
                                                        } else {
                                                            val randomCode = (1000..9999).random().toString()
                                                            whatsappOtpSentCode = randomCode
                                                            whatsappOtpSent = true
                                                            viewModel.loginStatusMessage.value = "WhatsApp Security Code Transmitted successfully!"
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text("Send WhatsApp OTP", color = Color.White, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }

                                        if (whatsappOtpSent && !whatsappVerified) {
                                            Spacer(modifier = Modifier.height(12.dp))

                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                                                border = BorderStroke(1.dp, Color(0xFFFDE68A))
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Default.PhoneAndroid, "WhatsApp SMS Sim", tint = Color(0xFFB45309))
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "WhatsApp Alert: Your Spot Award OTP code is $whatsappOtpSentCode",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF78350F)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            OutlinedTextField(
                                                value = whatsappOtpInput,
                                                onValueChange = { whatsappOtpInput = it },
                                                label = { Text("4-digit OTP Code") },
                                                placeholder = { Text("Enter 4-digit Code") },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = TextDark,
                                                    unfocusedTextColor = TextDark,
                                                    focusedBorderColor = Color(0xFF15803D),
                                                    unfocusedBorderColor = Color(0xFF86EFAC)
                                                )
                                            )

                                            Spacer(modifier = Modifier.height(8.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End
                                            ) {
                                                Button(
                                                    onClick = {
                                                        if (whatsappOtpInput.trim() == whatsappOtpSentCode) {
                                                            whatsappVerified = true
                                                            viewModel.loginStatusMessage.value = "WhatsApp Authenticated successfully!"
                                                        } else {
                                                            viewModel.loginStatusMessage.value = "Incorrect WhatsApp code sequence. Try again."
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text("Verify OTP Code", color = Color.White)
                                                }
                                            }
                                        }

                                        if (whatsappVerified) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Verified Icon",
                                                    tint = Color(0xFF15803D),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "WhatsApp OTP Verified ($whatsappNumberInput)",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF15803D)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // Registration Submission Button
                                Button(
                                    onClick = {
                                        if (!whatsappVerified) {
                                            viewModel.loginStatusMessage.value = "WhatsApp mobile OTP verification is mandatory."
                                        } else {
                                            viewModel.loginStatusMessage.value = ""
                                            viewModel.submitSignUpUser(
                                                name = usernameInput,
                                                exp = selectedExpOption,
                                                tech = techSearchQuery.trim(),
                                                mail = signupEmailInput.trim(),
                                                pass = signupPasswordInput,
                                                phoneVerified = true
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("signup_form_submit"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (whatsappVerified) CorporateBlue else Color(0xFF94A3B8)
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    val isListedTech = preDefinedTechs.any { it.equals(techSearchQuery.trim(), ignoreCase = true) }
                                    Text(
                                        text = if (isListedTech) "Launch Experience" else "Submit Waitlist Request & Start",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color.White
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                val errorMsg by viewModel.loginStatusMessage.collectAsState()
                                if (errorMsg.isNotEmpty()) {
                                    Text(
                                        text = errorMsg,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ColorError,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Go Back Navigation
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    TextButton(onClick = { signupStep = 5 }) {
                                        Text("< Back to Credentials", color = CorporateBlue)
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    TextButton(onClick = { viewModel.navigateTo("landing") }) {
                                        Text("Cancel and Go Home", color = ColorError)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "select_tech" -> {
                item {
                    Text(
                        text = "Customize Skill Profile",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextDark,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Step 1 of 2: Confirm chosen focus tech domain.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val techList = listOf(
                        "Java", "React", "Spring Boot", "AWS", 
                        "SAP SD", "Workday", "Salesforce", "Appian", "DevOps"
                    )

                    // Profile User Nickname Input
                    val onboardingUser by viewModel.onboardingUsername.collectAsState()
                    OutlinedTextField(
                        value = onboardingUser,
                        onValueChange = { viewModel.onboardingUsername.value = it },
                        label = { Text("Display Username") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_username"),
                        singleLine = true,
                        placeholder = { Text("e.g., CodeMaven_99") },
                        leadingIcon = { Icon(Icons.Default.Person, "User tag") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextDark,
                            unfocusedTextColor = TextDark,
                            focusedLabelColor = CorporateBlue,
                            unfocusedLabelColor = TextMedium,
                            focusedBorderColor = CorporateBlue,
                            unfocusedBorderColor = LightBorder,
                            focusedLeadingIconColor = CorporateBlue,
                            unfocusedLeadingIconColor = TextMedium
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "CHOOSE TECHNOLOGY FOCUS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Split technology listing grid
                        Column(modifier = Modifier.weight(1f)) {
                            techList.take(5).forEach { tech ->
                                TechPill(tech, onboardingTech == tech) {
                                    viewModel.onboardingTech.value = tech
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            techList.drop(5).forEach { tech ->
                                TechPill(tech, onboardingTech == tech) {
                                    viewModel.onboardingTech.value = tech
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "CHOOSE EXPERIENCE RANGE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    val expList = listOf("0-2 Years", "3-5 Years", "6-8 Years", "9+ Years")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        expList.forEach { exp ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (onboardingExp == exp) CorporateBlue else LightSurface)
                                    .border(
                                        1.dp,
                                        if (onboardingExp == exp) CorporateYellow else LightBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.onboardingExp.value = exp }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = exp,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (onboardingExp == exp) Color.White else TextDark,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ColorError.copy(alpha = 0.08f)),
                        border = BorderStroke(1.dp, ColorError.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Permanent selection notice",
                                tint = ColorError,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "LOCKED TECH TRACK: Once selected, you cannot change your technology focus path. Quizzes and leaderboards are locked permanently to this domain.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextDark,
                                lineHeight = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.completeOnboarding() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("complete_onboarding_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Launch Experience & Enter Dashboard", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun TechPill(name: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) CorporateBlue else LightSurface)
            .border(
                1.dp,
                if (isSelected) CorporateYellow else LightBorder,
                RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else TextDark
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = CorporateYellow,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
