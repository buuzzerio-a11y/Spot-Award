package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.SpotAwardViewModel
import com.example.ui.QuizState
import com.example.ui.screens.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    
    private var activeViewModel: SpotAwardViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val vm: SpotAwardViewModel = viewModel()
                activeViewModel = vm
                
                val currentScreen by vm.currentScreen.collectAsState()
                val profile by vm.userProfile.collectAsState()
                val quizState by vm.quizState.collectAsState()

                val isWaitlisted = profile?.isLoggedIn == true && profile?.isOnWaitlist == true
                val hasSkills = !profile?.skills.isNullOrBlank()
                val hideBarsOnSelectSkills = currentScreen == "select_skills" && !hasSkills

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        // Top corporate branding bar (Only visible when logged in, not on waitlist and not in active quiz)
                        if (profile?.isLoggedIn == true && !isWaitlisted && (currentScreen != "quiz" || quizState !is QuizState.Active) && currentScreen != "select_tech" && currentScreen != "results" && currentScreen != "splash" && !hideBarsOnSelectSkills) {
                            OptInCorporateHeader(vm, currentScreen)
                        }
                    },
                    bottomBar = {
                        // Persistent bottom Navigation Bar for standard sections
                        if (profile?.isLoggedIn == true && !isWaitlisted && (currentScreen != "quiz" || quizState !is QuizState.Active) && currentScreen != "select_tech" && currentScreen != "results" && currentScreen != "splash" && !hideBarsOnSelectSkills) {
                            CorporateNavigationBar(vm, currentScreen)
                        }
                    },
                    containerColor = LightSurface
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .run {
                                if (currentScreen != "splash") {
                                    padding(innerPadding)
                                } else {
                                    this
                                }
                            }
                    ) {
                        if (currentScreen == "splash") {
                            SplashScreen(viewModel = vm)
                        } else if (isWaitlisted) {
                            WaitlistDashboardScreen(viewModel = vm)
                        } else {
                            when (currentScreen) {
                                "landing", "login", "signup" -> LandingScreen(viewModel = vm)
                                "select_tech" -> LandingScreen(viewModel = vm)
                                "select_skills" -> SelectSkillsScreen(viewModel = vm)
                                "dashboard" -> DashboardScreen(viewModel = vm)
                                "quiz" -> QuizScreen(viewModel = vm)
                                "results" -> ResultsScreen(viewModel = vm)
                                "leaderboards" -> LeaderboardScreen(viewModel = vm)
                                "rewards" -> WalletAndStoreScreen(viewModel = vm)
                                "wallet" -> WalletAndStoreScreen(viewModel = vm)
                                "profile" -> ProfileAndSettingsScreen(viewModel = vm)
                                else -> DashboardScreen(viewModel = vm)
                            }
                        }
                    }
                }
            }
        }
    }

    // Hardware/OS Focus Integrity Trigger (ANTI-CHEAT ENGINE)
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) {
            // User exited the window viewport or checked system menus!
            activeViewModel?.reportFocusLoss()
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // User clicked Home button or triggered task switching!
        activeViewModel?.reportFocusLoss()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptInCorporateHeader(vm: SpotAwardViewModel, currentScreen: String) {
    TopAppBar(
        modifier = Modifier.border(0.dp, Color.Transparent),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .background(CorporateYellow, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = "Spot Token Logo",
                        tint = TextDark,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "Spot Award",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = CorporateBlue,
                    fontSize = 18.sp
                )
            }
        },
        actions = {},
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
    )
}

@Composable
fun CorporateNavigationBar(vm: SpotAwardViewModel, current: String) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp,
        modifier = Modifier.testTag("bottom_nav_bar")
    ) {
        listOf(
            Triple("dashboard", "Dashboard", Icons.Default.Dashboard),
            Triple("quiz", "Quiz", Icons.Default.Assignment),
            Triple("leaderboards", "Ranks", Icons.Default.Leaderboard),
            Triple("rewards", "Store", Icons.Default.Storefront),
            Triple("profile", "Profile", Icons.Default.AccountCircle)
        ).forEach { (screen, label, icon) ->
            val isSelected = when (screen) {
                "dashboard" -> current == "dashboard"
                "quiz" -> current == "quiz" || current == "select_tech"
                "leaderboards" -> current == "leaderboards"
                "rewards" -> current == "rewards" || current == "wallet"
                else -> current == "profile"
            }

            NavigationBarItem(
                selected = isSelected,
                onClick = { vm.navigateTo(screen) },
                icon = { Icon(imageVector = icon, contentDescription = label) },
                label = { Text(text = label, fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CorporateBlue,
                    selectedTextColor = CorporateBlue,
                    unselectedIconColor = TextMedium,
                    unselectedTextColor = TextMedium,
                    indicatorColor = CorporateYellow
                ),
                modifier = Modifier.testTag("nav_tab_$screen")
            )
        }
    }
}
