package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.SpotAwardViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(viewModel: SpotAwardViewModel) {
    var logoVisible by remember { mutableStateOf(false) }
    var badgeVisible by remember { mutableStateOf(false) }
    var progressState by remember { mutableStateOf(0.0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "emblem_glow")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val ambientRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    LaunchedEffect(Unit) {
        // Trigger sequential entrance
        delay(200)
        badgeVisible = true
        delay(300)
        logoVisible = true
        
        // Progress bar simulation
        for (i in 1..20) {
            delay(90)
            progressState = i / 20.0f
        }
        
        delay(300)
        viewModel.onSplashScreenFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF071126), // Ultra Deep Navy
                        Color(0xFF001F4D), // Dark Blue
                        Color(0xFF003780)  // Deep Corporate Blue
                    )
                )
            )
            .testTag("splash_screen_parent"),
        contentAlignment = Alignment.Center
    ) {
        // Background tech ambient matrix / rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = CorporateBlue.copy(alpha = 0.08f),
                radius = 350f,
                center = center
            )
            drawCircle(
                color = CorporateBlue.copy(alpha = 0.05f),
                radius = 550f,
                center = center
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
        ) {
            // Top Margin space
            Spacer(modifier = Modifier.height(30.dp))

            // Middle Block (Badge + App Title)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
            ) {
                // Shiny Animated Trophy/Premium Badge Container
                AnimatedVisibility(
                    visible = badgeVisible,
                    enter = scaleIn(initialScale = 0.3f, animationSpec = tween(700, easing = OvershootInterpolator().toEasing())) + fadeIn(animationSpec = tween(500)),
                    exit = fadeOut()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(110.dp)
                            .scale(pulseScale)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFFF7C2), // Sparkling Gold light
                                        Color(0xFFD97706)  // Premium Gold
                                    )
                                ),
                                shape = CircleShape
                            )
                            .border(3.dp, Color(0xFFFEF3C7), CircleShape)
                            .padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = "Spot Award Official Crown Emblem",
                            tint = Color(0xFF78350F), // Rich dark gold
                            modifier = Modifier.size(56.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Brand text block with beautiful enter animation
                AnimatedVisibility(
                    visible = logoVisible,
                    enter = slideInVertically(initialOffsetY = { 40 }) + fadeIn(animationSpec = tween(600)),
                    exit = fadeOut()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // OFFICIAL TAG
                        Surface(
                            color = CorporateYellow,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.padding(bottom = 10.dp)
                        ) {
                            Text(
                                text = "OFFICIAL SKILL ARENA",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextDark,
                                letterSpacing = 1.2.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        // App Name Header
                        Text(
                            text = "Spot Award",
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            fontSize = 38.sp,
                            letterSpacing = 0.5.sp,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.4f),
                                    offset = Offset(0f, 4f),
                                    blurRadius = 8f
                                )
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Subtitle tagline
                        Text(
                            text = "Assess Scenarios. Earn Coins. Win Vouchers.",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))

                // Modern Linear Progress Indicator
                AnimatedVisibility(
                    visible = logoVisible,
                    enter = fadeIn(animationSpec = tween(800))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(220.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { progressState },
                            color = CorporateYellow,
                            trackColor = Color.White.copy(alpha = 0.15f),
                            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (progressState >= 0.95f) "Readying Arena..." else "Securing Playground Environment...",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.6f),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            // Bottom Footer branding cards
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.alpha(if (logoVisible) 1f else 0f)
            ) {
                // Device verification status
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = ColorSuccess,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "INTEGRITY ANTI-CHEAT ENGINE ACTIVE",
                        style = MaterialTheme.typography.labelSmall,
                        color = ColorSuccess,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Sponsor banner note
                Text(
                    text = "IN PARTNERSHIP WITH",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.4f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "HP Enterprise Elite Workspace",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = CorporateYellow,
                    fontSize = 14.sp
                )
            }
        }
    }
}

// Simple interpolator bridge for Overshoot Easing transition
class OvershootInterpolator(private val tension: Float = 2.0f) {
    fun toEasing() = Easing { t ->
        val x = t - 1.0f
        x * x * ((tension + 1) * x + tension) + 1.0f
    }
}
