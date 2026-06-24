package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileDirect(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateProfile(profile: UserProfile)

    @Query("UPDATE user_profile SET coins = :newCoins WHERE id = 1")
    suspend fun updateCoins(newCoins: Int)

    @Query("UPDATE user_profile SET trustScore = :newScore WHERE id = 1")
    suspend fun updateTrustScore(newScore: Int)
}

@Dao
interface QuizQuestionDao {
    @Query("SELECT * FROM quiz_questions WHERE technology = :tech")
    suspend fun getQuestionsByTech(tech: String): List<QuizQuestion>

    @Query("SELECT * FROM quiz_questions")
    suspend fun getAllQuestions(): List<QuizQuestion>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuizQuestion>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuizQuestion)

    @Query("DELETE FROM quiz_questions WHERE id = :id")
    suspend fun deleteQuestionById(id: Int)
}

@Dao
interface LeaderboardDao {
    @Query("SELECT * FROM leaderboard_entries WHERE technology = :tech ORDER BY score DESC, timeTakenSec ASC, submissionTimestamp ASC")
    fun getLeaderboardByTech(tech: String): Flow<List<LeaderboardEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeaderboardEntry(entry: LeaderboardEntry)

    @Query("SELECT * FROM leaderboard_entries")
    suspend fun getAllEntries(): List<LeaderboardEntry>
}

@Dao
interface RewardStoreDao {
    @Query("SELECT * FROM redeemable_rewards")
    fun getAllRewardsFlow(): Flow<List<RedeemableReward>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRewards(rewards: List<RedeemableReward>)

    @Query("UPDATE redeemable_rewards SET isRedeemed = 1, redeemedCode = :code WHERE id = :id")
    suspend fun redeemReward(id: Int, code: String)
}

@Dao
interface SecurityAuditDao {
    @Query("SELECT * FROM security_audit_logs ORDER BY timestamp DESC")
    fun getAllAuditsFlow(): Flow<List<SecurityAudit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAudit(audit: SecurityAudit)
}

@Dao
interface AttendedQuestionDao {
    @Query("SELECT * FROM attended_questions_history ORDER BY timestamp DESC")
    fun getAllHistoryFlow(): Flow<List<AttendedQuestionAttempt>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendedQuestions(attempts: List<AttendedQuestionAttempt>)

    @Query("SELECT * FROM attended_questions_history WHERE timestamp >= :sinceEpoch ORDER BY timestamp DESC")
    fun getHistorySinceFlow(sinceEpoch: Long): Flow<List<AttendedQuestionAttempt>>
}

@Database(
    entities = [
        UserProfile::class,
        LeaderboardEntry::class,
        QuizQuestion::class,
        RedeemableReward::class,
        SecurityAudit::class,
        AttendedQuestionAttempt::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun quizQuestionDao(): QuizQuestionDao
    abstract fun leaderboardDao(): LeaderboardDao
    abstract fun rewardStoreDao(): RewardStoreDao
    abstract fun securityAuditDao(): SecurityAuditDao
    abstract fun attendedQuestionDao(): AttendedQuestionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "spot_award_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabasePrepopulationCallback(context))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class DatabasePrepopulationCallback(private val context: Context) : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        // Prepopulate data when the database is created
        CoroutineScope(Dispatchers.IO).launch {
            val database = AppDatabase.getDatabase(context)
            
            // 1. Prepopulate default User profile
            database.userProfileDao().updateProfile(
                UserProfile(
                    id = 1,
                    username = "DevArchitect",
                    email = "salapakshi.info@gmail.com",
                    technology = "Java",
                    experienceLevel = "3-5 Years",
                    coins = 450,
                    currentStreak = 4,
                    maxStreak = 8,
                    totalCorrect = 34,
                    isLoggedIn = true,
                    phoneOtpVerified = true,
                    referralCode = "SA-HP-8871",
                    referredByCode = "",
                    referralCount = 0,
                    skills = "Java 17/21, Spring Boot 3, PostgresSQL, Redis, Kafka"
                )
            )

            // 2. Prepopulate professional scenario-based questions
            val preloadedQuestions = listOf(
                // JAVA QUESTIONS
                QuizQuestion(
                    technology = "Java",
                    questionText = "Your high-throughput banking system experiences micro-pauses of 1-2 seconds. Garbage Collection analysis reveals excessive allocation during message serialization. Which Garbage Collector and optimization strategy fits best?",
                    optionA = "Switch to G1 GC and increase InitiatingHeapOccupancyPercent to delay GC cycles.",
                    optionB = "Use ZGC (-XX:+UseZGC) and refactor serialization to use Object Pooling / direct ByteBuffers to bypass heap allocation.",
                    optionC = "Switch to Serial GC to save memory overhead and raise heap size to 32GB.",
                    optionD = "Switch to Parallel GC and invoke System.gc() after processing every 10,000 transactions.",
                    correctOptionIndex = 1,
                    explanation = "ZGC is styled for low-latency sub-millisecond pauses. Reusing serialization buffers via Direct ByteBuffers reduces heap pressure, solving micro-pauses at runtime.",
                    experienceLevel = "3-5 Years"
                ),
                QuizQuestion(
                    technology = "Java",
                    questionText = "A multithreaded application writes to a shared map during peak hours. Thread dumps show heavy contention. ConcurrentHashMap is already in use, but lock contention remains. How do you optimize?",
                    optionA = "Synchronize the entire method that accesses the ConcurrentHashMap.",
                    optionB = "Use a ReentrantReadWriteLock to lock all reads and writes.",
                    optionC = "Use LongAdder for metric counters and computeIfAbsent for atomic updates to avoid thread interference on identical keys.",
                    optionD = "Replace ConcurrentHashMap with a legacy Hashtable.",
                    correctOptionIndex = 2,
                    explanation = "Even on ConcurrentHashMap, frequent lock-striping operations on identical keys can block. LongAdder reduces atomic contention significantly, and computeIfAbsent keeps key creation thread-safe.",
                    experienceLevel = "3-5 Years"
                ),
                QuizQuestion(
                    technology = "Java",
                    questionText = "A high-performance thread pool runs tasks using LinkedBlockingQueue. During stress tests, some tasks trigger RejectedExecutionException even when CPU usage is low. Why?",
                    optionA = "The queue size is infinite, causing the JVM to run out of memory before rejection.",
                    optionB = "The corePoolSize is equal to maxPoolSize, which is a Java compiler error.",
                    optionC = "The queue has reached its finite threshold, and the ThreadPoolExecutor has already spun up maximumPoolSize threads and executed RejectedExecutionHandler.",
                    optionD = "The JVM has automatically paused the thread pool to cool down the processor cache.",
                    correctOptionIndex = 2,
                    explanation = "In ThreadPoolExecutor, when a bounded queue fills up, tasks are rejected if maxPoolSize is reached. Raising the queue limits, task tuning, or selecting DiscardOldestPolicy resolves it.",
                    experienceLevel = "3-5 Years"
                ),
                QuizQuestion(
                    technology = "Java",
                    questionText = "What is the primary benefit of virtual threads introduced in Project Loom (Java 21) for modern backend architectures?",
                    optionA = "They speed up high-frequency CPU-bound computation algorithms.",
                    optionB = "They execute directly in OS Kernel space to bypass the JDK completely.",
                    optionC = "They offer lightweight, user-mode threads, allowing applications to scale to millions of concurrent blocking I/O tasks efficiently.",
                    optionD = "They automatically synchronize all primitive fields to prevent race conditions.",
                    correctOptionIndex = 2,
                    explanation = "Virtual threads are cheap to mount/unmount from OS threads. They excel in network blocking operations (REST endpoints, SQL calls), enabling microservices to handle scale in stride.",
                    experienceLevel = "Any"
                ),

                // SPRING BOOT QUESTIONS
                QuizQuestion(
                    technology = "Spring Boot",
                    questionText = "An API endpoint fails with LazyInitializationException when retrieving nested client records. The entity relationship is defined as @OneToMany(fetch = FetchType.LAZY). What is the cleanest production fix?",
                    optionA = "Change the FetchType to EAGER globally for all relationships.",
                    optionB = "Use @EntityGraph(attributePaths = [\"nestedEntityName\"]) in the Spring Data JPA Repository query to fetch it selectively in one database join.",
                    optionC = "Wrap the database service call in a synchronized block in the RestController.",
                    optionD = "Manually call system.gc() to force Hibernate to populate the session proxies.",
                    correctOptionIndex = 1,
                    explanation = "Using @EntityGraph instructs Hibernate to construct a single SQL SELECT query with left outer joins, populating required dependencies without the database round-trip or global EAGER issues.",
                    experienceLevel = "3-5 Years"
                ),
                QuizQuestion(
                    technology = "Spring Boot",
                    questionText = "Under peak load, your Spring Boot service experiences connection pool starvation. HikariCP throws 'Connection is not available' timeouts. How should you resolve this?",
                    optionA = "Increase maximum-pool-size to 1000 and ignore database connection limits.",
                    optionB = "Apply @Transactional(readOnly = true) to non-writing services, tune connectionTimeout, and keep queries/HTTP requests outside transaction boundaries.",
                    optionC = "Disable HikariCP and fall back to native Tomcat pool.",
                    optionD = "Switch database dialect to Memory-only mode during peak traffic.",
                    correctOptionIndex = 1,
                    explanation = "Holding database connections while making long HTTP client requests causes pool starvation. Applying transactional scopes tightly around database operations keeps Hikari connections available.",
                    experienceLevel = "6-8 Years"
                ),

                // REACT QUESTIONS
                QuizQuestion(
                    technology = "React",
                    questionText = "Your React dashboard re-renders a heavy chart component on every keystroke in a sidebar text field. How do you prevent this visual bottleneck?",
                    optionA = "Wrap the chart component with React.memo and memoize its props using useMemo and useCallback.",
                    optionB = "Implement local storage caching inside the text input to delay React state propagation.",
                    optionC = "Store the text input state globally in Redux instead of local component state.",
                    optionD = "Use the useTransit API to trigger a hard page reload on every second keypress.",
                    correctOptionIndex = 0,
                    explanation = "React.memo compares props shallowly. Memoizing complex reference types like custom data arrays and event handlers keeps the chart from re-rendering unless its specific data changes.",
                    experienceLevel = "3-5 Years"
                ),
                QuizQuestion(
                    technology = "React",
                    questionText = "Which hook should you use to execute synchronous layout measurements before the screen flickers or redraws?",
                    optionA = "useEffect",
                    optionB = "useLayoutEffect",
                    optionC = "useInsertionEffect",
                    optionD = "useMemo",
                    correctOptionIndex = 1,
                    explanation = "useLayoutEffect fires synchronously after all DOM mutations but before the browser performs paints, making it perfect for dynamic element dimension scans.",
                    experienceLevel = "Any"
                ),

                // AWS QUESTIONS
                QuizQuestion(
                    technology = "AWS",
                    questionText = "Your architecture needs to process high-throughput transaction files uploaded to S3. Processing takes roughly 20-25 minutes per file. Which compute model handles this cost-effectively?",
                    optionA = "An AWS Lambda function triggered directly by S3 ObjectCreated events.",
                    optionB = "An S3 Event Notification sent to SQ S, consumed by an Auto Scaling Group of ECS Tasks on Fargate.",
                    optionC = "Deploying a massive 24/7 dedicated m6g.4xlarge EC2 instance with CRON cronjobs checking S3.",
                    optionD = "Re-architecting files to compile directly inside AWS CloudFront Edge Lambda.",
                    correctOptionIndex = 1,
                    explanation = "AWS Lambda has a 15-minute maximum timeout. For tasks exceeding 15 minutes, AWS ECS Fargate tasks are recommended since they have no execution duration caps and can scale in/out programmatically.",
                    experienceLevel = "Any"
                ),
                QuizQuestion(
                    technology = "AWS",
                    questionText = "A web application's DynamoDB database faces hot partition throttling issues. High-frequency item keys are accessed 1000x more than others. What is the scalable solution?",
                    optionA = "Enable DynamoDB Streams to automatically duplicate the tables across all AWS availability zones.",
                    optionB = "Implement DynamoDB Accelerator (DAX) as an in-memory cache and append an calculated random suffix key to distribute entries.",
                    optionC = "Change the billing mode from On-Demand to high Provisioned capacity of 100,000 WCU.",
                    optionD = "Switch database models back to RDS PostgreSQL.",
                    correctOptionIndex = 1,
                    explanation = "DynamoDB Accelerator (DAX) caches read requests for highly repeated keys to prevent database thermal throttling. Adding synthetic hash suffixes also spreads keys across partitions.",
                    experienceLevel = "3-5 Years"
                ),

                // DEV OPS QUESTIONS
                QuizQuestion(
                    technology = "DevOps",
                    questionText = "Your blue-green deployment fails because the Kubernetes cluster runs out of allocatable memory. The pods enter ImagePullBackOff or OOMKilled state. What is the immediate recovery approach?",
                    optionA = "Use kubectl scale to set replica count of the old green deployment to 0, or rollback limit bounds.",
                    optionB = "Delete the kube-system namespace to clear host resources manually.",
                    optionC = "Turn of CPU hyper-threading on the virtual clusters directly.",
                    optionD = "Manually download the docker images inside the worker nodes.",
                    correctOptionIndex = 0,
                    explanation = "OOMKilled pods indicate memory bounds violation. Scaling down the passive green deployments releases node memory, allowing the active deployment pods to schedule correctly.",
                    experienceLevel = "Any"
                ),

                // SALESFORCE QUESTIONS
                QuizQuestion(
                    technology = "Salesforce",
                    questionText = "A database transaction hits the governor limit of 'Too many SOQL queries: 101'. The issue happens when updating Accounts because of triggered code. What is the corrective action?",
                    optionA = "Wrap the SOQL query in a standard try-catch block inside the loop.",
                    optionB = "Refactor the trigger to query relationships outside the 'for' loop (bulkify queries) using collection sets.",
                    optionC = "Call Database.rollback() inside the loop to reset SOQL limits dynamically.",
                    optionD = "Migrate trigger events directly to Process Builder.",
                    correctOptionIndex = 1,
                    explanation = "governor limits restrict Apex to 100 SOQL queries per transaction. Bulkifying triggers by querying once before loop executions completely avoids this bottleneck.",
                    experienceLevel = "Any"
                )
            )
            database.quizQuestionDao().insertQuestions(preloadedQuestions)

            // 3. Prepopulate leaderboard competitors
            val preloadedLeaderboard = listOf(
                // JAVA LEADERBOARD
                LeaderboardEntry(technology = "Java", username = "JavaNinja_99", score = 10, timeTakenSec = 34, submissionTimestamp = System.currentTimeMillis() - 2 * 3600_000, coinsAwarded = 100, rank = 1),
                LeaderboardEntry(technology = "Java", username = "ByteMaster", score = 10, timeTakenSec = 42, submissionTimestamp = System.currentTimeMillis() - 4 * 3600_000, coinsAwarded = 100, rank = 2),
                LeaderboardEntry(technology = "Java", username = "SpringSeeker", score = 9, timeTakenSec = 28, submissionTimestamp = System.currentTimeMillis() - 1 * 3600_000, coinsAwarded = 90, rank = 3),
                LeaderboardEntry(technology = "Java", username = "GC_Collector", score = 9, timeTakenSec = 45, submissionTimestamp = System.currentTimeMillis() - 6 * 3600_000, coinsAwarded = 90, rank = 4),
                LeaderboardEntry(technology = "Java", username = "LambdaForce", score = 7, timeTakenSec = 52, submissionTimestamp = System.currentTimeMillis() - 8 * 3600_000, coinsAwarded = 70, rank = 5),

                // SPRING BOOT LEADERBOARD
                LeaderboardEntry(technology = "Spring Boot", username = "BeanSprouter", score = 10, timeTakenSec = 39, submissionTimestamp = System.currentTimeMillis() - 5 * 3600_000, coinsAwarded = 100, rank = 1),
                LeaderboardEntry(technology = "Spring Boot", username = "ContextKing", score = 9, timeTakenSec = 31, submissionTimestamp = System.currentTimeMillis() - 3 * 3600_000, coinsAwarded = 90, rank = 2),
                LeaderboardEntry(technology = "Spring Boot", username = "DataJPA_Dev", score = 8, timeTakenSec = 41, submissionTimestamp = System.currentTimeMillis() - 1 * 3600_000, coinsAwarded = 80, rank = 3),

                // REACT LEADERBOARD
                LeaderboardEntry(technology = "React", username = "VDOM_Lord", score = 10, timeTakenSec = 28, submissionTimestamp = System.currentTimeMillis() - 2 * 3600_000, coinsAwarded = 100, rank = 1),
                LeaderboardEntry(technology = "React", username = "Redux_Racer", score = 10, timeTakenSec = 41, submissionTimestamp = System.currentTimeMillis() - 4 * 3600_000, coinsAwarded = 100, rank = 2),
                LeaderboardEntry(technology = "React", username = "HookSlinger", score = 8, timeTakenSec = 34, submissionTimestamp = System.currentTimeMillis() - 1 * 3600_000, coinsAwarded = 80, rank = 3),

                // AWS LEADERBOARD
                LeaderboardEntry(technology = "AWS", username = "CloudWalker", score = 10, timeTakenSec = 37, submissionTimestamp = System.currentTimeMillis() - 3 * 3600_000, coinsAwarded = 100, rank = 1),
                LeaderboardEntry(technology = "AWS", username = "LambdaRunner", score = 9, timeTakenSec = 45, submissionTimestamp = System.currentTimeMillis() - 2 * 3600_000, coinsAwarded = 90, rank = 2),
                LeaderboardEntry(technology = "AWS", username = "S3_Architect", score = 7, timeTakenSec = 29, submissionTimestamp = System.currentTimeMillis() - 1 * 3600_000, coinsAwarded = 70, rank = 3)
            )
            val lDao = database.leaderboardDao()
            preloadedLeaderboard.forEach { entry ->
                lDao.insertLeaderboardEntry(entry)
            }

            // 4. Prepopulate coin shop redeemable rewards
            val preloadedRewards = listOf(
                RedeemableReward(
                    title = "HP Enterprise INR 1,000 Store Voucher",
                    provider = "HP Enterprise",
                    coinCost = 1000,
                    description = "Official digital voucher redeemable on the corporate HP India hardware store for EliteBook accessories.",
                    sponsorName = "HP Enterprise Elite",
                    itemType = "Voucher"
                ),
                RedeemableReward(
                    title = "HP Enterprise INR 500 Gift Voucher",
                    provider = "HP Enterprise",
                    coinCost = 500,
                    description = "Instant E-Voucher redeemable on standard HP Developer Gear lists, valid for 12 months.",
                    sponsorName = "HP Enterprise Elite",
                    itemType = "Voucher"
                ),
                RedeemableReward(
                    title = "HP Elite Workday ANC Earbuds",
                    provider = "HP Enterprise",
                    coinCost = 4500,
                    description = "Ergonomic workspace headphones optimized for virtual meetings with professional dual-mic active noise cancelling.",
                    sponsorName = "HP Enterprise Elite",
                    itemType = "Gadget"
                ),
                RedeemableReward(
                    title = "HP ZBook Developer Smart Watch",
                    provider = "HP Enterprise",
                    coinCost = 7500,
                    description = "Tracks active keyboard hours, computer glare alerts, standing logs, and system deployment stress trends.",
                    sponsorName = "HP Enterprise Elite",
                    itemType = "Gadget"
                ),
                RedeemableReward(
                    title = "HP Enterprise Insulated Thermal Mug",
                    provider = "HP Enterprise",
                    coinCost = 350,
                    description = "Double-walled matte metal container keeping corporate beverages hot during late-night service migrations.",
                    sponsorName = "HP Enterprise Elite",
                    itemType = "Merchandise"
                ),
                RedeemableReward(
                    title = "HP Elite Heavyweight Workspace Hoodie",
                    provider = "HP Enterprise",
                    coinCost = 1500,
                    description = "Sleek, high-comfort dark cotton hoodie featuring stylus-holders and specialized pockets for power blocks.",
                    sponsorName = "HP Enterprise Elite",
                    itemType = "Merchandise"
                )
            )
            database.rewardStoreDao().insertRewards(preloadedRewards)

            // 5. Prepopulate illustrative attended quiz questions history spanning the past week
            val preloadedHistory = listOf(
                AttendedQuestionAttempt(
                    questionText = "Your high-throughput banking system experiences micro-pauses of 1-2 seconds. Garbage Collection analysis reveals excessive allocation. Which collector fits best?",
                    optionA = "Switch to G1 GC & increase InitiatingHeapOccupancyPercent.",
                    optionB = "Use ZGC (-XX:+UseZGC) and refactor to use Object Pooling / direct ByteBuffers.",
                    optionC = "Switch to Serial GC & rise heap to 32GB.",
                    optionD = "Switch to Parallel GC and force System.gc() every 10k transactions.",
                    selectedOptionIndex = 1,
                    correctOptionIndex = 1,
                    explanation = "ZGC is configured for ultra-low latency sub-millisecond pauses by collecting garbage concurrently with worker threads.",
                    technology = "Java",
                    timestamp = System.currentTimeMillis() - 1 * 24 * 3600_000L
                ),
                AttendedQuestionAttempt(
                    questionText = "A web application's DynamoDB database faces hot partition throttling issues. High-frequency item keys are accessed 1000x more than others. What is the scalable solution?",
                    optionA = "Enable DynamoDB Streams to automatically duplicate the tables.",
                    optionB = "Implement DynamoDB Accelerator (DAX) and dynamic partition hashes.",
                    optionC = "Change performance bounds to provision 100,000 WCUs.",
                    optionD = "Fallback database to RDS PostgreSQL.",
                    selectedOptionIndex = 0,
                    correctOptionIndex = 1,
                    explanation = "DynamoDB Accelerator (DAX) caches read requests for highly repeated keys to prevent database partition throttling triggers.",
                    technology = "AWS",
                    timestamp = System.currentTimeMillis() - 3 * 24 * 3600_000L
                ),
                AttendedQuestionAttempt(
                    questionText = "What is the primary benefit of virtual threads introduced in Project Loom (Java 21) for modern backend architectures?",
                    optionA = "They speed up high-frequency CPU-bound computation algorithms.",
                    optionB = "They execute directly in OS Kernel space to bypass the JVM completely.",
                    optionC = "They offer lightweight, user-mode threads, allowing applications to scale to millions of concurrent blocking I/O tasks efficiently.",
                    optionD = "They automatically synchronize all primitive fields to prevent race conditions.",
                    selectedOptionIndex = 2,
                    correctOptionIndex = 2,
                    explanation = "Virtual threads are lightweight JDK-managed threads that allow backend servers to easily scale blocking I/O calls.",
                    technology = "Java",
                    timestamp = System.currentTimeMillis() - 5 * 24 * 3600_000L
                ),
                AttendedQuestionAttempt(
                    questionText = "Your React dashboard re-renders a heavy chart component on every keystroke in a sidebar text field. How do you prevent this visual bottleneck?",
                    optionA = "Wrap the chart component with React.memo and memoize its props using useMemo and useCallback.",
                    optionB = "Implement local storage caching inside the text input to delay React state propagation.",
                    optionC = "Store the text input state globally in Redux instead of local component state.",
                    optionD = "Use the useTransit API to trigger a hard page reload on every second keypress.",
                    selectedOptionIndex = null,
                    correctOptionIndex = 0,
                    explanation = "React.memo compares props shallowly. Memoizing reference types avoids unnecessary re-renders.",
                    technology = "React",
                    timestamp = System.currentTimeMillis() - 6 * 24 * 3600_000L
                )
            )
            database.attendedQuestionDao().insertAttendedQuestions(preloadedHistory)
        }
    }
}
