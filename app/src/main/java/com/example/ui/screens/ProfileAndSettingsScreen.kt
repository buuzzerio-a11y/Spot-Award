package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.ui.SpotAwardViewModel
import com.example.ui.theme.*

@Composable
fun ProfileAndSettingsScreen(viewModel: SpotAwardViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val allAudits by viewModel.allAudits.collectAsState()

    var profileTab by remember { mutableStateOf("profile") } // profile, referrals, anti_cheat

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightSurface)
            .testTag("profile_parent")
    ) {
        
        // 1. Corporate avatar and credentials summary
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(CorporateBlue, Color(0xFF003780))
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular design avatar initials
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .background(CorporateYellow, CircleShape)
                        .border(2.dp, Color.White, CircleShape)
                ) {
                    Text(
                        text = profile?.username?.take(2)?.uppercase() ?: "CP",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextDark
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = profile?.username ?: "GuestProfessional",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = profile?.email ?: "salapakshi.info@gmail.com",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // 2. Profile Screen Navigation Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(BorderStroke(1.dp, LightBorder))
        ) {
            listOf(
                "profile" to "PROFILE",
                "history" to "HISTORY",
                "referrals" to "REFERRALS",
                "anti_cheat" to "ANTI-CHEAT"
            ).forEach { (id, label) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { profileTab = id }
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label,
                        fontWeight = FontWeight.Bold,
                        color = if (profileTab == id) CorporateBlue else TextMedium,
                        fontSize = 10.sp
                    )
                    if (profileTab == id) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(modifier = Modifier.width(45.dp).height(3.dp).background(CorporateBlue))
                    }
                }
            }
        }

        // Toggle sub-components
        when (profileTab) {
            "history" -> {
                val selectedOffset by viewModel.selectedHistoryDayOffset.collectAsState()
                val historyLogs by viewModel.historyEntries.collectAsState()

                data class DayFilterOption(val offset: Int, val label: String, val subtitle: String)

                val dayOptions = remember {
                    val list = mutableListOf<DayFilterOption>()
                    list.add(DayFilterOption(-1, "ALL DAYS", "7 Days"))
                    val sdfDayName = java.text.SimpleDateFormat("EEE dd", java.util.Locale.getDefault())
                    val sdfSub = java.text.SimpleDateFormat("MMM", java.util.Locale.getDefault())
                    for (i in 0 until 7) {
                        val tempCal = java.util.Calendar.getInstance()
                        tempCal.add(java.util.Calendar.DAY_OF_YEAR, -i)
                        val label = when (i) {
                            0 -> "TODAY"
                            1 -> "YESTERDAY"
                            else -> sdfDayName.format(tempCal.time).uppercase()
                        }
                        val subtitle = sdfSub.format(tempCal.time)
                        list.add(DayFilterOption(i, label, subtitle))
                    }
                    list
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Self-Assessment History",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = "Review your attended technology questions, chosen answer configurations, and expert detailed explanations with dynamic date filtering.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMedium,
                            lineHeight = 16.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // Date Select Horizontal Scroll Strip
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            dayOptions.forEach { opt ->
                                val isSelected = selectedOffset == opt.offset
                                Card(
                                    modifier = Modifier
                                        .width(105.dp)
                                        .clickable { viewModel.selectedHistoryDayOffset.value = opt.offset },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) CorporateBlue else Color.White
                                    ),
                                    border = BorderStroke(1.dp, if (isSelected) CorporateBlue else LightBorder),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = opt.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isSelected) Color.White else TextDark,
                                            maxLines = 1,
                                            fontSize = 10.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = opt.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) Color.White.copy(alpha = 0.8f) else TextMedium,
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (historyLogs.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, LightBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AssignmentLate,
                                        contentDescription = "No items",
                                        tint = TextMedium,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "No history records found",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark
                                    )
                                    Text(
                                        text = "There are no saved quiz answers registered on the selected day filter.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMedium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(historyLogs) { log ->
                            val isCorrect = log.selectedOptionIndex == log.correctOptionIndex
                            val isSkipped = log.selectedOptionIndex == null
                            
                            val statusColor = when {
                                isSkipped -> CorporateYellow
                                isCorrect -> ColorSuccess
                                else -> ColorError
                            }
                            
                            val statusLabel = when {
                                isSkipped -> "SKIPPED/TIMED-OUT"
                                isCorrect -> "CORRECT ASSIGNMENT"
                                else -> "INCORRECT RESPONSE"
                            }

                            val statusIcon = when {
                                isSkipped -> Icons.Default.Warning
                                isCorrect -> Icons.Default.CheckCircle
                                else -> Icons.Default.Cancel
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = CorporateBlue.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = log.technology.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = CorporateBlue,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = statusIcon,
                                                contentDescription = "Status",
                                                tint = statusColor,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = statusLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = statusColor,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = log.questionText,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark,
                                        lineHeight = 16.sp
                                    )
                                    
                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Display list of options with selected/correct highlighted
                                    listOf(
                                        0 to log.optionA,
                                        1 to log.optionB,
                                        2 to log.optionC,
                                        3 to log.optionD
                                    ).forEach { (idx, value) ->
                                        val isSelected = log.selectedOptionIndex == idx
                                        val isCorrectAns = log.correctOptionIndex == idx
                                        
                                        val rowBg = when {
                                            isCorrectAns -> ColorSuccess.copy(alpha = 0.08f)
                                            isSelected -> ColorError.copy(alpha = 0.08f)
                                            else -> Color.Transparent
                                        }
                                        val rowBorder = when {
                                            isCorrectAns -> ColorSuccess.copy(alpha = 0.3f)
                                            isSelected -> ColorError.copy(alpha = 0.3f)
                                            else -> LightBorder
                                        }
                                        val textCol = when {
                                            isCorrectAns -> ColorSuccess
                                            isSelected -> ColorError
                                            else -> TextDark
                                        }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp)
                                                .background(rowBg, RoundedCornerShape(4.dp))
                                                .border(1.dp, rowBorder, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val indicator = when(idx) {
                                                0 -> "A"
                                                1 -> "B"
                                                2 -> "C"
                                                else -> "D"
                                            }
                                            Text(
                                                text = "$indicator.",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = textCol,
                                                modifier = Modifier.width(18.dp)
                                            )
                                            Text(
                                                text = value,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextDark,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (isCorrectAns) {
                                                Icon(Icons.Default.Check, "Correct option", tint = ColorSuccess, modifier = Modifier.size(14.dp))
                                            } else if (isSelected) {
                                                Icon(Icons.Default.Close, "Incorrect layout", tint = ColorError, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Explanation card
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = LightSurface)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "DEVELOPER KEY EXPLANATION:",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = TextMedium
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = log.explanation,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextDark,
                                                lineHeight = 15.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    val logDate = remember(log.timestamp) {
                                        try {
                                            val sdf = java.text.SimpleDateFormat("MMM dd, yyyy · hh:mm a", java.util.Locale.getDefault())
                                            sdf.format(java.util.Date(log.timestamp))
                                        } catch (e: Exception) {
                                            "Recent Assessment"
                                        }
                                    }
                                    
                                    Text(
                                        text = "Session Completed: $logDate",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMedium,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            "profile" -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Profile Info items
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, LightBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "TECHNICAL IDENTITY CARDS",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMedium,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                ProfileFieldItem(label = "Verified Domain Category", value = profile?.technology ?: "Java")
                                ProfileFieldItem(label = "Experience Grade Tier", value = profile?.experienceLevel ?: "3-5 Years")
                                ProfileFieldItem(label = "Skill Compliance Deck", value = if (profile?.skills.isNullOrBlank()) "None selected" else profile?.skills ?: "")
                                ProfileFieldItem(label = "Unique Profile Fingerprint", value = "UID-62381273-XNQMZK")
                                ProfileFieldItem(label = "OTP SMS Checked", value = if (profile?.phoneOtpVerified == true) "VERIFIED" else "PENDING")
                            }
                        }
                    }

                    // SKILLSET COMPLIANCE MATRIX card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, LightBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = "Skills Checklist",
                                            tint = CorporateYellow,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "SKILLSET COMPLIANCE PILES",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TextDark
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            viewModel.navigateTo("select_skills")
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit Skillset",
                                            tint = CorporateBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Active verified capabilities for scoring context:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMedium
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                val skillsList = remember(profile?.skills) {
                                    profile?.skills?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
                                }
                                if (skillsList.isEmpty()) {
                                    Text(
                                        text = "No custom skillset configured. Tap edit or the button below to align your account skillset.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMedium
                                    )
                                } else {
                                    @OptIn(ExperimentalLayoutApi::class)
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        skillsList.forEach { s ->
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = CorporateBlue.copy(alpha = 0.08f),
                                                border = BorderStroke(1.dp, CorporateBlue.copy(alpha = 0.2f))
                                            ) {
                                                Text(
                                                    text = s,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CorporateBlue,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        viewModel.navigateTo("select_skills")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue.copy(alpha = 0.1f), contentColor = CorporateBlue),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(36.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Icon(Icons.Default.Settings, "Configure", modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Update Professional Skillset", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Locked technology notification panel
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, LightBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Technology Locked",
                                        tint = CorporateBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "TECHNOLOGY FOCUS TRACK",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CorporateBlue
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Your Focus Domain: ${profile?.technology ?: "Java"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "To guarantee the integrity of HPE benchmark scores, technology focus paths are locked once onboarding is completed. You cannot change your track.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMedium,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    // Log Out Action
                    item {
                        Button(
                            onClick = { viewModel.logout() },
                            colors = ButtonDefaults.buttonColors(containerColor = ColorError),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Filled.ExitToApp, "Log out icon")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sign Out Securely", fontWeight = FontWeight.Bold)
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            "referrals" -> {
                val context = LocalContext.current
                val rCode = profile?.referralCode ?: "SA-HP-8871"
                val rLink = "https://spotaward.corp/signup?ref=$rCode"
                var shareBannerMessage by remember { mutableStateOf("") }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Professional Referral Program",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = "Share the Spot Award experience on Hewlett Packard Enterprise ecosystem. When referred connections sign up, they immediately unlock 100 extra tokens!",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMedium
                        )
                    }

                    // Active Code Display CARD
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, LightBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "YOUR EXCLUSIVE REFERRAL CODE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = rCode,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CorporateBlue,
                                    letterSpacing = 2.sp
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("Spot Award Referral Code", rCode)
                                            clipboard.setPrimaryClip(clip)
                                            shareBannerMessage = "Referral Code '$rCode' copied to clipboard!"
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, "Copy icon", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Copy Code", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("Spot Award Referral Link", rLink)
                                            clipboard.setPrimaryClip(clip)
                                            shareBannerMessage = "Referral Link copied successfully!"
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CorporateBlue),
                                        border = BorderStroke(1.5.dp, CorporateBlue),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Share, "Share icon", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Share Link", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                if (shareBannerMessage.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = CorporateYellow.copy(alpha = 0.15f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(Icons.Default.CheckCircle, "Success", tint = ColorSuccess, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = shareBannerMessage,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TextDark,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Program perks panel
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = LightSurface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "PROGRAM BENEFITS",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CardGiftcard, "Gift", tint = CorporateBlue, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Referred connections receive 100 bonus Spot Tokens automatically.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextDark
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.WorkspacePremium, "Tokens", tint = ColorCoin, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Your referral total contributes to exclusive brand achievements.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextDark
                                    )
                                }
                            }
                        }
                    }

                    // Referred list
                    item {
                        Text(
                            text = "Referred Connections Summary",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    val baseReferrals = if ((profile?.referralCount ?: 0) > 0) {
                        listOf(
                            Triple("sara.jenkins@corp.com", "Active - Credited 100 Spot Tokens", true),
                            Triple("brian.m@corp.com", "Pending authentication", false)
                        )
                    } else {
                        listOf(
                            Triple("brian.m@corp.com", "Pending verification", false)
                        )
                    }

                    items(baseReferrals) { (email, status, isActive) ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, LightBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(if (isActive) ColorSuccess else CorporateYellow, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = email,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark
                                    )
                                    Text(
                                        text = status,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            "anti_cheat" -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Fair Play & Anti-Cheat System",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = "Real-time assessments are protected by a smart multi-point security checker:",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMedium
                        )
                    }

                    item {
                        // Trust meter display
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, LightBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "YOUR ACTIVE TRUST LEVEL",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMedium
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                TrustGaugeWidget(trustScore = profile?.trustScore ?: 98)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Unfair gestures, abnormal rapid submission times, or tab focus switching reduces this index. Fall below 50% and professional verification badges are suspended.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "INTEGRITY AUDIT REPORT LIST",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                        )
                    }

                    // Filter Tab switch logs
                    val tabLogs = allAudits.filter { it.eventType == "TAB_SWITCH" || it.eventType == "TIMEOUT" }
                    if (tabLogs.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, LightBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, "Security logs clear", tint = ColorSuccess)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "No focus violations. Excellent job maintaining integrity!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextDark
                                    )
                                }
                            }
                        }
                    } else {
                        items(tabLogs) { audit ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, LightBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "INTEGRITY ALERT: ${audit.eventType}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ColorError
                                        )
                                        Text(
                                            text = "Today",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMedium
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = audit.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextDark
                                    )
                                    Text(
                                        text = "Action: ${audit.actionTaken}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextMedium,
                                        modifier = Modifier.padding(top = 4.dp)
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

@Composable
fun ProfileFieldItem(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMedium)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TextDark)
        Divider(color = LightBorder, modifier = Modifier.padding(top = 6.dp))
    }
}
