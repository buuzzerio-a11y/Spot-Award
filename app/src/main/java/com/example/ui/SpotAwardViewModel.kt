package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.repository.SimpleDateFormatter
import com.example.data.model.*
import com.example.data.repository.SpotAwardRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface QuizState {
    object Idle : QuizState
    data class Active(
        val questions: List<QuizQuestion>,
        val currentIndex: Int,
        val timeLeftSec: Int,
        val userAnswers: List<Int?>
    ) : QuizState
    data class Completed(
        val correctAnswers: Int,
        val wrongAnswers: Int,
        val coinsEarned: Int,
        val timeTakenSec: Int,
        val questions: List<QuizQuestion>,
        val userAnswers: List<Int?>
    ) : QuizState
}

class SpotAwardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SpotAwardRepository
    private var quizTimerJob: Job? = null
    
    // Core data streams
    val userProfile: StateFlow<UserProfile?>
    val allRewards: StateFlow<List<RedeemableReward>>
    val allAudits: StateFlow<List<SecurityAudit>>

    // Dynamic technology leaderboard
    private val _selectedLeaderboardTech = MutableStateFlow("Java")
    val selectedLeaderboardTech = _selectedLeaderboardTech.asStateFlow()

    val leaderboardEntries: StateFlow<List<LeaderboardEntry>> = _selectedLeaderboardTech
        .flatMapLatest { tech ->
            repository.getLeaderboardByTech(tech)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Quiz states
    private val _quizState = MutableStateFlow<QuizState>(QuizState.Idle)
    val quizState: StateFlow<QuizState> = _quizState.asStateFlow()
    
    private var activeQuestionsList = emptyList<QuizQuestion>()
    private var activeCurrentIndex = 0
    private var activeTimeLeft = 10
    private val activeAnswers = mutableListOf<Int?>()
    private var totalQuizTimeSec = 0

    // Navigation and screen stack states
    private val _currentScreen = MutableStateFlow("splash") // splash, landing, login, signup, select_tech, dashboard, quiz, results, leaderboards, wallet, rewards, profile, settings, sponsors, admin
    val currentScreen = _currentScreen.asStateFlow()

    // Temporary onboarding flow states
    val onboardingUsername = MutableStateFlow("")
    val onboardingEmail = MutableStateFlow("")
    val onboardingTech = MutableStateFlow("Java")
    val onboardingExp = MutableStateFlow("3-5 Years")

    // OTP / Login states
    val loginEmailInput = MutableStateFlow("")
    val loginPasswordInput = MutableStateFlow("")
    val loginReferralInput = MutableStateFlow("")
    val isOtpLoginMode = MutableStateFlow(false)
    val otpSentCode = MutableStateFlow("")
    val otpUserInput = MutableStateFlow("")
    val loginStatusMessage = MutableStateFlow("")

    val selectedHistoryDayOffset = MutableStateFlow(-1)
    val historyEntries: StateFlow<List<AttendedQuestionAttempt>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = SpotAwardRepository(database)
        
        userProfile = repository.profileFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        allRewards = repository.allRewardsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allAudits = repository.allAudits.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        historyEntries = combine(
            repository.allHistoryLogsFlow,
            selectedHistoryDayOffset
        ) { logs, offset ->
            val cutoff = System.currentTimeMillis() - 7 * 24 * 3600_000L
            val last7DaysLogs = logs.filter { it.timestamp >= cutoff }
            if (offset == -1) {
                last7DaysLogs
            } else {
                val calendar = java.util.Calendar.getInstance()
                calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
                calendar.set(java.util.Calendar.MINUTE, 0)
                calendar.set(java.util.Calendar.SECOND, 0)
                calendar.set(java.util.Calendar.MILLISECOND, 0)
                calendar.add(java.util.Calendar.DAY_OF_YEAR, -offset)
                val startTime = calendar.timeInMillis
                val endTime = startTime + 24 * 3600_000L
                last7DaysLogs.filter { it.timestamp in startTime until endTime }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    // AUTH ACTIONS
    fun loginWithEmail() {
        if (loginEmailInput.value.isEmpty() || loginPasswordInput.value.isEmpty()) {
            loginStatusMessage.value = "Please complete all fields"
            return
        }
        val isSignup = _currentScreen.value == "signup"
        viewModelScope.launch {
            val prof = repository.getProfileDirect() ?: UserProfile()
            val enteredEmail = loginEmailInput.value.trim()
            val enteredPassword = loginPasswordInput.value

            // If profile has an email and password, verify them
            if (prof.email.isNotEmpty() && prof.email.equals(enteredEmail, ignoreCase = true)) {
                if (prof.password.isNotEmpty() && prof.password != enteredPassword) {
                    loginStatusMessage.value = "Incorrect password. Please try again."
                    return@launch
                }
            }

            // Starter coins: default is 120. If signed up with referral, they get +100 bonus = 220 coins!
            val referralEntered = loginReferralInput.value.trim()
            val hasReferral = isSignup && referralEntered.isNotEmpty()
            val startingCoins = if (hasReferral) 220 else 120
            
            val uName = if (prof.email.equals(enteredEmail, ignoreCase = true) && prof.username.isNotEmpty()) {
                prof.username
            } else {
                enteredEmail.substringBefore("@")
            }
            
            val updatedProfile = prof.copy(
                username = uName,
                email = enteredEmail,
                password = enteredPassword,
                isLoggedIn = true,
                phoneOtpVerified = false,
                coins = if (prof.email.equals(enteredEmail, ignoreCase = true)) prof.coins else startingCoins,
                referredByCode = if (hasReferral) referralEntered else "",
                referralCode = "REF-${uName.uppercase()}"
            )
            repository.saveProfile(updatedProfile)
            
            if (hasReferral) {
                repository.insertAudit(
                    com.example.data.model.SecurityAudit(
                        eventType = "REFERRAL_REWARD",
                        description = "Registered with Referral Code '$referralEntered'. Credited 100 bonus Spot Tokens.",
                        actionTaken = "CREDITED_100_COINS"
                    )
                )
            }
            loginStatusMessage.value = ""
            _currentScreen.value = "dashboard"
        }
    }

    fun initiateOtpFlow(phone: String) {
        if (phone.length < 10) {
            loginStatusMessage.value = "Enter a valid phone number"
            return
        }
        isOtpLoginMode.value = true
        // Generate a 4 digit OTP
        val code = (1000..9999).random().toString()
        otpSentCode.value = code
        loginStatusMessage.value = "OTP Code Sent: [ $code ] (Simulated SMS)"
    }

    fun verifyOtp() {
        if (otpUserInput.value == otpSentCode.value) {
            viewModelScope.launch {
                val prof = repository.getProfileDirect() ?: UserProfile()
                repository.saveProfile(prof.copy(
                    username = "User_" + (1000..9999).random(),
                    isLoggedIn = true,
                    phoneOtpVerified = true
                ))
                loginStatusMessage.value = ""
                _currentScreen.value = "dashboard"
            }
        } else {
            loginStatusMessage.value = "Invalid OTP code. Please try again."
        }
    }

    fun logout() {
        viewModelScope.launch {
            val prof = repository.getProfileDirect()
            if (prof != null) {
                repository.saveProfile(prof.copy(isLoggedIn = false))
            }
            _currentScreen.value = "landing"
        }
    }

    // PROFILE SELECTION / ONBOARDING
    fun completeOnboarding() {
        if (onboardingUsername.value.isEmpty()) {
            onboardingUsername.value = "ExpertDeveloper"
        }
        viewModelScope.launch {
            val originalProf = repository.getProfileDirect() ?: UserProfile()
            val finalProf = originalProf.copy(
                username = onboardingUsername.value,
                email = if (onboardingEmail.value.isNotEmpty()) onboardingEmail.value else originalProf.email,
                technology = onboardingTech.value,
                experienceLevel = onboardingExp.value,
                isLoggedIn = true
            )
            repository.saveProfile(finalProf)
            _selectedLeaderboardTech.value = onboardingTech.value
            _currentScreen.value = "select_skills"
        }
    }

    // Direct registration with unlisted technology support (Admin Waitlist Request)
    fun submitSignUpUser(name: String, exp: String, tech: String, mail: String, pass: String, phoneVerified: Boolean = false) {
        val finalName = if (name.isBlank()) "ExpertDeveloper" else name
        val finalExp = if (exp.isBlank()) "3-5 Years" else exp
        val finalTech = if (tech.isBlank()) "Java" else tech

        val preDefinedTechs = listOf("Java", "React", "Spring Boot", "AWS", "SAP SD", "Workday", "Salesforce", "Appian", "DevOps")
        val isListed = preDefinedTechs.any { it.equals(finalTech.trim(), ignoreCase = true) }

        viewModelScope.launch {
            val originalProf = repository.getProfileDirect() ?: UserProfile()
            val finalProf = originalProf.copy(
                username = finalName,
                email = mail,
                password = pass,
                technology = finalTech,
                experienceLevel = finalExp,
                isLoggedIn = true,
                isOnWaitlist = !isListed,
                coins = 120,
                phoneOtpVerified = phoneVerified
            )
            repository.saveProfile(finalProf)
            _selectedLeaderboardTech.value = finalTech
            _currentScreen.value = "select_skills"
        }
    }

    fun selectTechFilter(tech: String) {
        _selectedLeaderboardTech.value = tech
    }

    fun onSplashScreenFinished() {
        viewModelScope.launch {
            val prof = repository.getProfileDirect()
            if (prof != null && prof.isLoggedIn) {
                _currentScreen.value = "dashboard"
            } else {
                _currentScreen.value = "landing"
            }
        }
    }

    // RE-SELECT PROFILE TECH
    fun changeTechnology(tech: String) {
        viewModelScope.launch {
            val originalProf = repository.getProfileDirect()
            if (originalProf != null) {
                repository.saveProfile(originalProf.copy(technology = tech))
                _selectedLeaderboardTech.value = tech
            }
        }
    }

    // QUIZ CONTROLS
    fun startQuiz(tech: String) {
        viewModelScope.launch {
            // Get questions for selected technology
            val list = repository.getQuestionsForTech(tech)
            val mergedList = list.toMutableList()
            val backupPool = com.example.data.repository.QuestionBank.getBackupQuestions(tech)
            
            for (backupQ in backupPool) {
                if (mergedList.size >= 10) break
                if (mergedList.none { it.questionText.trim().equals(backupQ.questionText.trim(), ignoreCase = true) }) {
                    mergedList.add(backupQ)
                }
            }
            
            // Ultimate guard layer to guarantee exactly 10 questions under any custom input
            if (mergedList.size < 10) {
                val needed = 10 - mergedList.size
                for (i in 1..needed) {
                    mergedList.add(
                        QuizQuestion(
                            technology = tech,
                            questionText = "Scenario Integration Module $i: Under high architectural load in $tech, which strategy maintains response latency standards?",
                            optionA = "Integrate memory caching and asynchronous queues.",
                            optionB = "Execute systematic physical node restarts every 15 minutes.",
                            optionC = "Remove database indexing configuration parameters.",
                            optionD = "Bypass verification security protocols during peak load.",
                            correctOptionIndex = 0,
                            explanation = "Caching alongside background worker queues minimizes thread contention and scales processing flows safely under stress."
                        )
                    )
                }
            }

            activeQuestionsList = mergedList.shuffled().take(10)

            activeCurrentIndex = 0
            activeTimeLeft = 10
            totalQuizTimeSec = 0
            activeAnswers.clear()
            for (i in 1..activeQuestionsList.size) {
                activeAnswers.add(null)
            }

            _quizState.value = QuizState.Active(
                questions = activeQuestionsList,
                currentIndex = activeCurrentIndex,
                timeLeftSec = activeTimeLeft,
                userAnswers = activeAnswers.toList()
            )
            _currentScreen.value = "quiz"
            
            startQuestionTimer()
        }
    }

    private fun startQuestionTimer() {
        quizTimerJob?.cancel()
        quizTimerJob = viewModelScope.launch {
            while (activeTimeLeft > 0) {
                delay(1000)
                activeTimeLeft--
                totalQuizTimeSec++
                
                val current = _quizState.value
                if (current is QuizState.Active) {
                    _quizState.value = current.copy(timeLeftSec = activeTimeLeft)
                }
            }
            // Timer hit 0: Auto move to next question (Core core rule: auto move, user cannot go back)
            recordAnswerAndProceed(null)
        }
    }

    fun selectOption(optionIndex: Int) {
        // Core Rule: User records answer and goes directly to the next question.
        recordAnswerAndProceed(optionIndex)
    }

    private fun recordAnswerAndProceed(selectedOption: Int?) {
        quizTimerJob?.cancel()
        
        // Record response
        if (activeCurrentIndex < activeAnswers.size) {
            activeAnswers[activeCurrentIndex] = selectedOption
        }

        activeCurrentIndex++
        if (activeCurrentIndex < activeQuestionsList.size) {
            activeTimeLeft = 10
            _quizState.value = QuizState.Active(
                questions = activeQuestionsList,
                currentIndex = activeCurrentIndex,
                timeLeftSec = activeTimeLeft,
                userAnswers = activeAnswers.toList()
            )
            startQuestionTimer()
        } else {
            // Quiz completed! Compute final scoring columns
            finishQuiz()
        }
    }

    private fun finishQuiz() {
        quizTimerJob?.cancel()
        
        var correctCount = 0
        activeQuestionsList.forEachIndexed { i, q ->
            if (activeAnswers[i] == q.correctOptionIndex) {
                correctCount++
            }
        }
        
        val wrongCount = activeQuestionsList.size - correctCount
        // Core Rule: Correct answer = 10 coins, Wrong = 0 coins
        val baseCoinsEarned = correctCount * 10
        
        // Check Streaks and top performer bonuses (Core Rule)
        viewModelScope.launch {
            val prof = repository.getProfileDirect()
            var bonusCoins = 0
            if (prof != null) {
                // Simulate daily quiz completion and award streak bonuses
                val currentStreakCount = prof.currentStreak + 1
                if (currentStreakCount % 30 == 0) {
                    bonusCoins += 150 // 30 Day streak bonus
                } else if (currentStreakCount % 7 == 0) {
                    bonusCoins += 50  // 7 Day streak bonus
                }
            }

            val totalCoinsAwarded = baseCoinsEarned + bonusCoins
            val totalTime = totalQuizTimeSec

            // Convert to attended question history logs and insert to persist previous weeks data
            val attempts = activeQuestionsList.mapIndexed { index, q ->
                AttendedQuestionAttempt(
                    questionText = q.questionText,
                    optionA = q.optionA,
                    optionB = q.optionB,
                    optionC = q.optionC,
                    optionD = q.optionD,
                    selectedOptionIndex = activeAnswers.getOrNull(index),
                    correctOptionIndex = q.correctOptionIndex,
                    explanation = q.explanation,
                    technology = q.technology,
                    timestamp = System.currentTimeMillis()
                )
            }
            repository.insertAttendedQuestions(attempts)

            _quizState.value = QuizState.Completed(
                correctAnswers = correctCount,
                wrongAnswers = wrongCount,
                coinsEarned = totalCoinsAwarded,
                timeTakenSec = totalTime,
                questions = activeQuestionsList,
                userAnswers = activeAnswers.toList()
            )

            // Submit leaderboard ranking entry using rank filters
            prof?.let { p ->
                repository.submitQuizResult(
                    username = p.username,
                    tech = p.technology,
                    score = correctCount,
                    timeTakenSec = totalTime,
                    coinsEarned = totalCoinsAwarded
                )
            }
            _currentScreen.value = "results"
        }
    }

    // ANTI-CHEAT TRIGGERS (Core Rule: Tab shifts, suspicious behaviors)
    fun reportFocusLoss() {
        viewModelScope.launch {
            repository.insertAudit(
                SecurityAudit(
                    eventType = "TAB_SWITCH",
                    description = "Detected screen/app focus exit during active skill assessment.",
                    actionTaken = "TRUST_SCORE_DEDUCTED_WARNING_ISSUED"
                )
            )
            // Trigger penalty inside active quiz if active
            val current = _quizState.value
            if (current is QuizState.Active) {
                // Penalize immediately by setting current question as false
                recordAnswerAndProceed(null)
            }
        }
    }

    fun reportBypassAttempt() {
        viewModelScope.launch {
            repository.insertAudit(
                SecurityAudit(
                    eventType = "TIMEOUT",
                    description = "Multiple rapid action events or abnormal gesture rates detected.",
                    actionTaken = "SUSPICIOUS_BEHAVIOR_LOGGED"
                )
            )
        }
    }

    fun closeResults() {
        _quizState.value = QuizState.Idle
        _currentScreen.value = "dashboard"
    }

    // COINS SHOP REDEMPTION
    fun redeemItem(rewardId: Int) {
        viewModelScope.launch {
            repository.redeemReward(rewardId)
        }
    }

    fun updateProfileSkills(skills: String) {
        viewModelScope.launch {
            val prof = repository.getProfileDirect()
            if (prof != null) {
                repository.saveProfile(prof.copy(skills = skills))
            }
        }
    }

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    fun cancelActiveQuiz() {
        quizTimerJob?.cancel()
        _quizState.value = QuizState.Idle
        _currentScreen.value = "dashboard"
    }

    override fun onCleared() {
        super.onCleared()
        quizTimerJob?.cancel()
    }
}
