package com.example.data.repository

import com.example.data.model.QuizQuestion

object QuestionBank {

    fun getBackupQuestions(tech: String): List<QuizQuestion> {
        val normalized = tech.trim().lowercase()
        return when {
            normalized.contains("java") && !normalized.contains("spring") -> javaQuestions
            normalized.contains("spring") -> springBootQuestions
            normalized.contains("react") -> reactQuestions
            normalized.contains("aws") -> awsQuestions
            normalized.contains("sap") -> sapSdQuestions
            normalized.contains("workday") -> workdayQuestions
            normalized.contains("salesforce") -> salesforceQuestions
            normalized.contains("appian") -> appianQuestions
            normalized.contains("devops") -> devopsQuestions
            else -> generateGenericQuestions(tech)
        }
    }

    private fun generateGenericQuestions(tech: String): List<QuizQuestion> {
        return (1..10).map { i ->
            QuizQuestion(
                technology = tech,
                questionText = "Scenario $i: Under high transaction load in a enterprise production cluster, how should you architect a $tech system to reduce horizontal database write latency?",
                optionA = "Deploy read replicas, implement distributed memory caching, and write-behind messaging queues.",
                optionB = "Trigger hard JVM server restarts programmatically whenever active API wait times exceed 3 seconds.",
                optionC = "Convert all local database table indices to non-sorted structures and disable transactional logs.",
                optionD = "Directly forward all writes synchronously to a single primary disk node with no replication buffer.",
                correctOptionIndex = 0,
                explanation = "Read replicas and write-behind caching are standard patterns to decouple database write operations and scale performance securely under stress.",
                experienceLevel = "Any"
            )
        }
    }

    private val javaQuestions = listOf(
        QuizQuestion(
            technology = "Java",
            questionText = "Your high-throughput banking system experiences micro-pauses of 1-2 seconds. Garbage Collection analysis reveals excessive allocation during message serialization. Which GC and optimization strategy fits best?",
            optionA = "Switch to G1 GC and increase InitiatingHeapOccupancyPercent to delay GC cycles.",
            optionB = "Use ZGC (-XX:+UseZGC) and refactor serialization to use Object Pooling / direct ByteBuffers to bypass heap allocation.",
            optionC = "Switch to Serial GC to save memory overhead and raise heap size to 32GB.",
            optionD = "Switch to Parallel GC and invoke System.gc() after processing every 10,000 transactions.",
            correctOptionIndex = 1,
            explanation = "ZGC is optimized for low-latency sub-millisecond pauses. Reusing serialization buffers via Direct ByteBuffers reduces heap pressure, resolving micro-pauses at runtime."
        ),
        QuizQuestion(
            technology = "Java",
            questionText = "A multithreaded application writes to a shared map during peak hours. Thread dumps show heavy contention. ConcurrentHashMap is already in use, but lock contention remains. How do you optimize?",
            optionA = "Synchronize the entire method that accesses the ConcurrentHashMap.",
            optionB = "Use a ReentrantReadWriteLock to lock all reads and writes.",
            optionC = "Use LongAdder for metric counters and computeIfAbsent for atomic updates to avoid thread interference on identical keys.",
            optionD = "Replace ConcurrentHashMap with a legacy Hashtable.",
            correctOptionIndex = 2,
            explanation = "In ConcurrentHashMap, frequent lock-striping operations on identical keys can block. LongAdder reduces atomic contention, and computeIfAbsent keeps key creation thread-safe."
        ),
        QuizQuestion(
            technology = "Java",
            questionText = "A high-performance thread pool runs tasks using LinkedBlockingQueue. During stress tests, some tasks trigger RejectedExecutionException even when CPU usage is low. Why?",
            optionA = "The queue size is infinite, causing the JVM to run out of memory before rejection.",
            optionB = "The corePoolSize is equal to maxPoolSize, which is a Java compiler error.",
            optionC = "The queue has reached its finite threshold, and the ThreadPoolExecutor has already spun up maximumPoolSize threads and executed RejectedExecutionHandler.",
            optionD = "The JVM has automatically paused the thread pool to cool down the processor cache.",
            correctOptionIndex = 2,
            explanation = "In ThreadPoolExecutor, when a bounded queue fills up, tasks are rejected if maxPoolSize is reached. Raising the queue limits, task tuning, or selecting DiscardOldestPolicy resolves it."
        ),
        QuizQuestion(
            technology = "Java",
            questionText = "What is the primary benefit of virtual threads introduced in Project Loom (Java 21) for modern backend architectures?",
            optionA = "They speed up high-frequency CPU-bound computation algorithms.",
            optionB = "They execute directly in OS Kernel space to bypass the JDK completely.",
            optionC = "They offer lightweight, user-mode threads, allowing applications to scale to millions of concurrent blocking I/O tasks efficiently.",
            optionD = "They automatically synchronize all primitive fields to prevent race conditions.",
            correctOptionIndex = 2,
            explanation = "Virtual threads are cheap to mount/unmount from OS threads. They excel in network blocking operations, enabling microservices to handle scale gracefully."
        ),
        QuizQuestion(
            technology = "Java",
            questionText = "A Java developer uses ThreadLocal to store user session context in an enterprise application deployed on Tomcat. Under heavy load, users randomly see sessions from other users. What is the root cause?",
            optionA = "The Tomcat thread pool reuses worker threads, and the developer forgot to call ThreadLocal.remove() inside a finally block.",
            optionB = "The JVM heap was consolidated, causing thread address ranges to overlap.",
            optionC = "Tomcat does not support multithreading unless JDK JNI blocks are enabled.",
            optionD = "ThreadLocal values are shared globally across all threads in Tomcat by default.",
            correctOptionIndex = 0,
            explanation = "Because application servers reuse threads from a pool, failure to clear ThreadLocal state via remove() allows subsequent requests handled by the same thread to leakage leftover context."
        ),
        QuizQuestion(
            technology = "Java",
            questionText = "You are optimizing a loop executing database processing in parallel. You choose Parallel streams, but the overall throughput drops. Thread dumps show many threads blocked in ForkJoinPool.commonPool(). What is the issue?",
            optionA = "Parallel streams do not use threads and run sequentially under multi-core environments.",
            optionB = "The common system thread pool is saturated by blocking I/O calls. You should run these tasks in a custom ForkJoinPool or standard thread executor.",
            optionC = "Java parallel streams are deprecated and replaced by standard Runnable blocks.",
            optionD = "Your computer CPU does not support floating task scheduling.",
            correctOptionIndex = 1,
            explanation = "Java's Parallel streams share a single, JVM-wide ForkJoinPool.commonPool(). Submitting blocking I/O operations to it starves other tasks. Run them in dedicated thread pools instead."
        ),
        QuizQuestion(
            technology = "Java",
            questionText = "To ensure memory visibility across multiple threads without lock overhead, which keyword should be used for flag variables?",
            optionA = "synchronized",
            optionB = "transient",
            optionC = "volatile",
            optionD = "final",
            correctOptionIndex = 2,
            explanation = "The volatile keyword ensures that writes to a variable are immediately visible to all other threads, preventing threads from reading cached stale values."
        ),
        QuizQuestion(
            technology = "Java",
            questionText = "When evaluating database operations, what does ClassNotFoundException: com.mysql.cj.jdbc.Driver at runtime usually point to?",
            optionA = "The MySQL driver JAR is missing from the application classpath or runtime dependencies.",
            optionB = "The database URL is syntactically invalid.",
            optionC = "The MySQL database server is offline or blocking incoming connections.",
            optionD = "Your Java version is too high for MySQL.",
            correctOptionIndex = 0,
            explanation = "ClassNotFoundException is thrown when the classloader fails to find the target class file on the classpath at runtime."
        ),
        QuizQuestion(
            technology = "Java",
            questionText = "What is the primary architectural purpose of a Java ClassLoader?",
            optionA = "To compile raw .java source files into runtime .class bytecodes.",
            optionB = "To dynamically load Java classes into the Java Virtual Machine during runtime execution.",
            optionC = "To manage active OS threads inside the native JVM stack.",
            optionD = "To perform automatic Garbage Collection garbage traces on the heap.",
            correctOptionIndex = 1,
            explanation = "ClassLoaders are responsible for locating and loading class libraries dynamically into the JVM run context."
        ),
        QuizQuestion(
            technology = "Java",
            questionText = "Under Java's memory model, where are local variables within a thread method call stored?",
            optionA = "On the shared Heap memory space.",
            optionB = "Inside the thread's private Stack memory.",
            optionC = "On the system volatile GPU buffer.",
            optionD = "In the global garbage-collected Metaspace.",
            correctOptionIndex = 1,
            explanation = "Method-level local variables and execution parameters are allocated in the private Stack of the executing thread."
        )
    )

    private val springBootQuestions = listOf(
        QuizQuestion(
            technology = "Spring Boot",
            questionText = "An API endpoint fails with LazyInitializationException when retrieving nested records. The entity relationship is FetchType.LAZY. What is the cleanest production fix?",
            optionA = "Change the FetchType to EAGER globally.",
            optionB = "Use @EntityGraph(attributePaths = [\"nestedEntityName\"]) in the Repository query to fetch it selectively in one database join.",
            optionC = "Wrap the database service call in a synchronized block in the RestController.",
            optionD = "Manually call System.gc() to force Hibernate to populate proxies.",
            correctOptionIndex = 1,
            explanation = "Using @EntityGraph instructs Hibernate to construct a single SQL SELECT query with left outer joins, populating required dependencies without global EAGER performance issues."
        ),
        QuizQuestion(
            technology = "Spring Boot",
            questionText = "Under peak load, your service experiences connection pool starvation. HikariCP throws 'Connection is not available' timeouts. How should you resolve this?",
            optionA = "Increase maximum-pool-size to 1000 and ignore database connection limits.",
            optionB = "Apply @Transactional(readOnly = true) to non-writing services, tune connectionTimeout, and keep queries/HTTP requests outside transaction boundaries.",
            optionC = "Disable HikariCP and fall back to native Tomcat pool.",
            optionD = "Switch database dialect to Memory-only mode during peak traffic.",
            correctOptionIndex = 1,
            explanation = "Holding database connections while making long HTTP client requests causes pool starvation. Applying transactional scopes tightly around database operations keeps Hikari connections available."
        ),
        QuizQuestion(
            technology = "Spring Boot",
            questionText = "Which annotation is utilized to intercept and handle custom security, logging, or input validation exceptions globally across Spring Controllers?",
            optionA = "@ControllerAdvice",
            optionB = "@RestController",
            optionC = "@ExceptionHandler",
            optionD = "@Component",
            correctOptionIndex = 0,
            explanation = "@ControllerAdvice acts as a global interceptor for controllers. Along with @ExceptionHandler, it maps specific exceptions to custom client response models."
        ),
        QuizQuestion(
            technology = "Spring Boot",
            questionText = "Your Spring Boot microservice needs to consume external proprietary services asynchronously. Which client is best configured for resilient, non-blocking HTTP requests?",
            optionA = "RestTemplate",
            optionB = "WebClient",
            optionC = "HttpClient",
            optionD = "URLConnection",
            correctOptionIndex = 1,
            explanation = "WebClient is the primary non-blocking, reactive client in modern Spring Framework, replacing RestTemplate for high-concurrency communications."
        ),
        QuizQuestion(
            technology = "Spring Boot",
            questionText = "What is the default bean scope in Spring, and what are its concurrency implications?",
            optionA = "Prototype; a new instance is created for every thread, ensuring full thread-safe isolation.",
            optionB = "Singleton; a single shared instance is managed across the entire application context, requiring beans to be stateless and thread-safe.",
            optionC = "Request; instances are recreated on every system timer tick.",
            optionD = "Thread; instances are bound to virtual sockets exclusively.",
            correctOptionIndex = 1,
            explanation = "Spring beans default to Singleton scope. A single bean is shared among all request threads, meaning you must avoid mutable instance variables to prevent race conditions."
        ),
        QuizQuestion(
            technology = "Spring Boot",
            questionText = "You configure @Async on a service method, but executions remain synchronous on the caller thread. Why?",
            optionA = "The caller method is in the same class as the @Async method, bypassing Spring's proxy interceptor.",
            optionB = "The JVM does not support asynchronous operations.",
            optionC = "You did not annotate the method with @Transactional.",
            optionD = "The method return type is CompletableFuture.",
            correctOptionIndex = 0,
            explanation = "Spring uses Dynamic Proxies for AOP. Calling an annotated method from within the same class skips the proxy layer, rendering the annotation ineffective. Place the @Async method in a separate bean."
        ),
        QuizQuestion(
            technology = "Spring Boot",
            questionText = "How does Spring Boot resolve active profiles at runtime, such as application-prod.properties?",
            optionA = "By reading the spring.profiles.active command-line argument, system property, or environment variable.",
            optionB = "By auto-detecting the server's CPU clock cycle settings.",
            optionC = "By requiring users to manually compile different binaries for every environment.",
            optionD = "Spring Boot only supports a single active profile configuration.",
            correctOptionIndex = 0,
            explanation = "Using arguments like --spring.profiles.active=prod tells Spring Boot's ConfigurableEnvironment to load profile-specific property configuration files dynamically."
        ),
        QuizQuestion(
            technology = "Spring Boot",
            questionText = "What is the primary benefit of utilizing Spring Boot starters (e.g., spring-boot-starter-data-jpa)?",
            optionA = "They compile source files into cloud native docker containers directly.",
            optionB = "They aggregate and manage compatible dependency versions, avoiding manual build script conflicts.",
            optionC = "They remove the need for writing actual SQL queries or controllers.",
            optionD = "They eliminate compile-time checks entirely.",
            correctOptionIndex = 1,
            explanation = "Spring Boot starters act as unified dependency descriptors, packaging common libraries and verified transitives so you do not have to manage complex version pairings manually."
        ),
        QuizQuestion(
            technology = "Spring Boot",
            questionText = "In Spring Data JPA, what does the @DynamicUpdate annotation achieve on entity classes?",
            optionA = "It automatically changes database schemas without database restarts.",
            optionB = "It optimizes SQL generation by including only modified columns in the UPDATE statement.",
            optionC = "It forces the application to refresh database entries every 5 seconds.",
            optionD = "It triggers automatic background thread execution.",
            correctOptionIndex = 1,
            explanation = "@DynamicUpdate instructs Hibernate to generate dynamic UPDATE SQL statements containing only columns that have changed, saving substantial I/O on large tables."
        ),
        QuizQuestion(
            technology = "Spring Boot",
            questionText = "Which annotation should be applied to integrate bean field validation (like @NotNull, @Size) automatically into incoming REST controller payloads?",
            optionA = "@Validated or @Valid",
            optionB = "@Check",
            optionC = "@Verify",
            optionD = "@NonNull",
            correctOptionIndex = 0,
            explanation = "Adding @Valid (from JSR-380 validation providers) or Spring's @Validated in the controller arguments triggers validator processing before binding."
        )
    )

    private val reactQuestions = listOf(
        QuizQuestion(
            technology = "React",
            questionText = "Your React dashboard re-renders a heavy chart component on every keystroke in a sidebar text field. How do you prevent this visual bottleneck?",
            optionA = "Wrap the chart component with React.memo and memoize its props using useMemo and useCallback.",
            optionB = "Implement local storage caching inside the text input to delay React state propagation.",
            optionC = "Store the text input state globally in Redux instead of local component state.",
            optionD = "Use the useTransit API to trigger a hard page reload on every second keypress.",
            correctOptionIndex = 0,
            explanation = "React.memo compares props shallowly. Memoizing complex reference types like custom data arrays and event handlers keeps the chart from re-rendering unless its specific data changes."
        ),
        QuizQuestion(
            technology = "React",
            questionText = "Which hook should you use to execute synchronous layout measurements before the screen flickers or redraws?",
            optionA = "useEffect",
            optionB = "useLayoutEffect",
            optionC = "useInsertionEffect",
            optionD = "useMemo",
            correctOptionIndex = 1,
            explanation = "useLayoutEffect fires synchronously after all DOM mutations but before the browser performs paints, making it perfect for dynamic element dimension scans."
        ),
        QuizQuestion(
            technology = "React",
            questionText = "What is the primary danger of using index values as keys inside dynamic React lists?",
            optionA = "It causes compilation errors in TypeScript.",
            optionB = "It can lead to broken UI states, rendering glitches, and performance degradation when list items are reordered, added, or deleted.",
            optionC = "It forces the entire application to refresh on state changes.",
            optionD = "It disables CSS visual transitions layout rules.",
            correctOptionIndex = 1,
            explanation = "React uses key attributes to track which items are modified, added, or removed. Index keys skew drift states during insertion or deletions, leading to input/component caching bugs."
        ),
        QuizQuestion(
            technology = "React",
            questionText = "Under standard React Fiber rendering, what represents the primary difference between useMemo and useCallback?",
            optionA = "useMemo returns a memoized value; useCallback returns a memoized callback function.",
            optionB = "useMemo is strictly client-side; useCallback runs on servers.",
            optionC = "useMemo triggers synchronous loops; useCallback is asynchronous.",
            optionD = "There is no functional difference; they are aliases.",
            correctOptionIndex = 0,
            explanation = "useMemo executes its factory function and caches the returned value, while useCallback returns the exact function reference itself to prevent unnecessary sub-component recompositions."
        ),
        QuizQuestion(
            technology = "React",
            questionText = "While utilizing the Context API, you notice all consumers re-render whenever the context object value changes. How do you optimize consumer scopes?",
            optionA = "Change the context value to a static constant string.",
            optionB = "Split the context into separate providers for state and actions, or memoize consumer parts using useMemo.",
            optionC = "Context cannot be optimized; you must migrate to Redux immediately.",
            optionD = "Disable React virtual DOM diffing algorithm.",
            correctOptionIndex = 1,
            explanation = "To avoid unnecessary renders, split your provider values so elements only subscribe to the context slices they actually interact with."
        ),
        QuizQuestion(
            technology = "React",
            questionText = "What occurs if you call state updater functions inside the main render scope of a React functional component?",
            optionA = "React throws an infinite loop error (Too many re-renders).",
            optionB = "The state update is silently ignored.",
            optionC = "The browser memory is instantly released.",
            optionD = "The component converts to an XML layout.",
            correctOptionIndex = 0,
            explanation = "Modifying state triggers a re-render. Initiating updates directly inside the rendering lifecycle causes infinite recursive rendering cycle cascade."
        ),
        QuizQuestion(
            technology = "React",
            questionText = "How do React 18 Concurrent features (like useTransition) help improve visual interfaces?",
            optionA = "They enable multi-threaded Javascript engines directly inside Chrome.",
            optionB = "They allow marking slow, CPU-intensive updates as transitions, keeping the main thread responsive for user typing.",
            optionC = "They speed up remote server HTTP download speeds.",
            optionD = "They auto-complete variable declarations.",
            correctOptionIndex = 1,
            explanation = "useTransition allows developers to defer non-blocking renders (e.g. search filter results) so that critical inputs (e.g. typing layout) can execute immediately."
        ),
        QuizQuestion(
            technology = "React",
            questionText = "Which function or mechanism lets React load sub-components dynamically, splitting large application bundles?",
            optionA = "React.lazy combined with Suspense",
            optionB = "importDynamic()",
            optionC = "requireComponent()",
            optionD = "useLoadable()",
            correctOptionIndex = 0,
            explanation = "React.lazy lets you render a dynamic import as a regular component, allowing Suspense fallback placeholders while loading assets."
        ),
        QuizQuestion(
            technology = "React",
            questionText = "Why must hooks always be called at the very top level of React functional components?",
            optionA = "Because React relies on the persistent call order of hooks during successive renders to associate state values correctly.",
            optionB = "Because of Node.js engine limitations.",
            optionC = "To ensure hooks execute on background core threads.",
            optionD = "To force components to compile on server side.",
            correctOptionIndex = 0,
            explanation = "React maintains an internal array of state cells. Changing callback, condition, or loop criteria inside hooks disrupts the offset sequence, corrupting state."
        ),
        QuizQuestion(
            technology = "React",
            questionText = "What is the primary role of the virtual DOM in React's reconciliation process?",
            optionA = "To serve as a high-density graphics canvas for standard web designs.",
            optionB = "To compute minimal modifications before applying updates to the real DOM, optimizing browser reflow overhead.",
            optionC = "To store global cookies and security tracking profiles.",
            optionD = "To replace standard HTML parsing libraries.",
            correctOptionIndex = 1,
            explanation = "Reconciliation checks differences between the old and new Virtual DOM nodes, applying updates in single layout batches to minimize expensive repaint loops."
        )
    )

    private val awsQuestions = listOf(
        QuizQuestion(
            technology = "AWS",
            questionText = "Your files takes roughly 20-25 minutes per file to process. Which compute model handles this cost-effectively?",
            optionA = "An AWS Lambda function triggered directly by S3 ObjectCreated events.",
            optionB = "An S3 Event Notification sent to SQS, consumed by an Auto Scaling Group of ECS Tasks on Fargate.",
            optionC = "Deploying a massive 24/7 dedicated m6g.4xlarge EC2 instance with CRON cronjobs checking S3.",
            optionD = "Re-architecting files to compile directly inside AWS CloudFront Edge Lambda.",
            correctOptionIndex = 1,
            explanation = "AWS Lambda has a 15-minute maximum timeout. For tasks exceeding 15 minutes, AWS ECS Fargate tasks are recommended since they have no execution duration caps."
        ),
        QuizQuestion(
            technology = "AWS",
            questionText = "A web application's DynamoDB database faces hot partition throttling issues. What is the scalable solution?",
            optionA = "Enable DynamoDB Streams to automatically duplicate the tables.",
            optionB = "Implement DynamoDB Accelerator (DAX) as an in-memory cache and append calculated random suffix keys to distribute entries.",
            optionC = "Change the billing mode from On-Demand to high Provisioned capacity of 100,000 WCU.",
            optionD = "Switch database models back to RDS PostgreSQL.",
            correctOptionIndex = 1,
            explanation = "DynamoDB Accelerator (DAX) caches read requests for highly repeated keys to prevent database thermal throttling. Adding synthetic hash suffixes also spreads keys across partitions."
        ),
        QuizQuestion(
            technology = "AWS",
            questionText = "You configure an Amazon EC2 instance within a private subnet. The instance needs to download security patches from public sites. How do you allow outwards connection safely?",
            optionA = "Assign a public IP directly to the instance and open all inbound ports.",
            optionB = "Deploy a NAT Gateway within a public subnet and configure private route tables to forward traffic to the NAT Gateway.",
            optionC = "Attach an Internet Gateway directly to the private subnet route tables.",
            optionD = "Configure an IPSec Virtual Private Network back to the server rooms.",
            correctOptionIndex = 1,
            explanation = "NAT Gateways translate private requests and route them outwards while hiding internal nodes. They must exist in a public subnet with a route to an Internet Gateway."
        ),
        QuizQuestion(
            technology = "AWS",
            questionText = "What is the fastest way to distribute high-definition web assets globally to eliminate latency bottlenecks?",
            optionA = "Deploy AWS CloudFront CDN distribution with caching rules.",
            optionB = "Store files in multiple S3 directories globally under custom namespaces.",
            optionC = "Raise the compute power of EC2 servers.",
            optionD = "Encrypt endpoints using high-strength SSL certifications.",
            correctOptionIndex = 0,
            explanation = "AWS CloudFront is a CDN that caches static assets at Edge Locations near the end-user, bypassing long network hops back to origin servers."
        ),
        QuizQuestion(
            technology = "AWS",
            questionText = "To enforce the Principle of Least Privilege across AWS, how should application permissions be granted to EC2 nodes?",
            optionA = "Generate and hardcode permanent IAM access API keys inside source files.",
            optionB = "Create an IAM Role with strict permissions policies, and attach it as an Instance Profile on the target EC2.",
            optionC = "Configure all IAM credentials under Root access definitions.",
            optionD = "Disable all IAM firewall regulations.",
            correctOptionIndex = 1,
            explanation = "Attaching an IAM Role as an Instance Profile provides temporary rotating credentials to the EC2 metadata service securely, removing hardcoded keys."
        ),
        QuizQuestion(
            technology = "AWS",
            questionText = "Your high-throughput system needs a distributed messaging broker supporting FIFO execution. What is the appropriate selection?",
            optionA = "Amazon SNS Standard Topic",
            optionB = "Amazon SQS FIFO Queue",
            optionC = "Amazon Kinesis Data Streams with no shard limits",
            optionD = "Amazon RDS PostgreSQL Event log tables",
            correctOptionIndex = 1,
            explanation = "Amazon SQS FIFO queues preserve the exact message order (First-In-First-Out) and guarantee exactly-once processing."
        ),
        QuizQuestion(
            technology = "AWS",
            questionText = "What is the primary difference between security groups and network ACLs (NACLs) in VPC architectures?",
            optionA = "Security Groups are stateful and operate at the instance level; NACLs are stateless and operate at the subnet level.",
            optionB = "Security Groups are stateless; NACLs are stateful.",
            optionC = "Security Groups govern user accounts; NACLs govern router links.",
            optionD = "There is no difference; they are synonymous.",
            correctOptionIndex = 0,
            explanation = "Security groups track response traffic (stateful), while NACLs evaluate inbound/outbound rules explicitly and apply to subnets (stateless)."
        ),
        QuizQuestion(
            technology = "AWS",
            questionText = "In AWS Aurora, how do replica nodes handle failover if the primary write node crashes?",
            optionA = "Aurora automatically promotes one of the read replicas to be the primary writer with near-zero data loss.",
            optionB = "The database cluster shuts down indefinitely until human technicians manually recreate tables.",
            optionC = "A brand-new database is initialized from a weekly backup.",
            optionD = "The cluster transfers all traffic directly to CloudFront.",
            correctOptionIndex = 0,
            explanation = "Aurora automates failovers by promoting a read replica to the primary writer instance, adjusting DNS entries swiftly."
        ),
        QuizQuestion(
            technology = "AWS",
            questionText = "Your business needs to archive 100TB of operational logs for 7 years for compliance. Logs are rarely accessed. What is the most cost-effective storage class?",
            optionA = "Amazon S3 Standard",
            optionB = "Amazon S3 Glacier Deep Archive",
            optionC = "Amazon S3 One Zone-IA",
            optionD = "Amazon EBS General Purpose SSD",
            correctOptionIndex = 1,
            explanation = "S3 Glacier Deep Archive is designed for archival storage with retrievals starting from 12 hours, costing a fraction of standard storage."
        ),
        QuizQuestion(
            technology = "AWS",
            questionText = "Which AWS tool enables developers to model, provision, and deploy cloud resources continuously using code templates (such as YAML/JSON)?",
            optionA = "AWS Elastic Beanstalk",
            optionB = "AWS CloudFormation",
            optionC = "AWS CodeCommit",
            optionD = "AWS Config",
            correctOptionIndex = 1,
            explanation = "AWS CloudFormation is an Infrastructure as Code (IaC) service that automates deployment of cloud resources with complete tracking."
        )
    )

    private val sapSdQuestions = listOf(
        QuizQuestion(
            technology = "SAP SD",
            questionText = "A sales order is blocked because of credit limits. How does SAP SD verify a customer's credit status during transaction processing?",
            optionA = "Through the credit control area, checks on credit limit fields, and dynamic credit limit checks defined in FI-AR integrations.",
            optionB = "By querying regional bank servers directly via REST API.",
            optionC = "By checking local company server hardware configurations.",
            optionD = "SAP SD has no built-in credit control checks.",
            correctOptionIndex = 0,
            explanation = "SAP SD integrates credit check limits utilizing Credit Control Areas (defined in FI-AR configurations) to hold orders if thresholds are breached."
        ),
        QuizQuestion(
            technology = "SAP SD",
            questionText = "Which organizational element represents the primary linkage between SAP SD (Sales and Distribution) and SAP MM (Materials Management)?",
            optionA = "The shipping point and receiving plant details.",
            optionB = "The cost center allocation map.",
            optionC = "The GL Account hierarchy.",
            optionD = "The asset register book.",
            correctOptionIndex = 0,
            explanation = "Plant settings and storage locations are the physical hubs where materials are stored, linking MM inventories to SD delivery points."
        ),
        QuizQuestion(
            technology = "SAP SD",
            questionText = "In SAP SD customizing, what controls the behavior and field status of sales documents during active order entries?",
            optionA = "The Sales Document Type definition.",
            optionB = "The Material Group code.",
            optionC = "The Account Determination table.",
            optionD = "The Customer Master record path.",
            correctOptionIndex = 0,
            explanation = "Sales Document Types (configured in transaction VOV8) govern number ranges, credit checks, shipping, and item default rules."
        ),
        QuizQuestion(
            technology = "SAP SD",
            questionText = "Explain the core difference between a shipping point and a delivery plant element.",
            optionA = "The plant is the location where material is stored; the shipping point is the specific group responsible for dispatching deliveries.",
            optionB = "The plant is financial; the shipping point is purely programmatic.",
            optionC = "The shipping point processes payments; the plant processes invoices.",
            optionD = "They are the same resource under different naming conventions.",
            correctOptionIndex = 0,
            explanation = "A shipping point is the highest organizational level in shipping. A plant stores material and determines inventory, but dispatch must route through a shipping point."
        ),
        QuizQuestion(
            technology = "SAP SD",
            questionText = "How is pricing determined in SAP SD sales orders dynamically?",
            optionA = "Using the Condition Technique (Condition types, Access sequences, Pricing procedures).",
            optionB = "By manual entry only during billing.",
            optionC = "By averaging competitors' prices dynamically via the internet.",
            optionD = "From the primary ledger table definitions.",
            correctOptionIndex = 0,
            explanation = "SAP SD determines pricing utilizing the Condition Technique. It scans Access Sequences to find active Condition Records matching order criteria."
        ),
        QuizQuestion(
            technology = "SAP SD",
            questionText = "What is the primary function of the Outbound Delivery document in the SAP SD order-to-cash lifecycle?",
            optionA = "To register the sales forecast in planning tables.",
            optionB = "To initiate shipping processes, including picking, packing, and posting goods issue.",
            optionC = "To register financial tax distributions on cash balances.",
            optionD = "To create the raw customer master profile.",
            correctOptionIndex = 1,
            explanation = "An Outbound Delivery document controls goods issue tasks. It enables warehouse picking, packing details, and shipping verification."
        ),
        QuizQuestion(
            technology = "SAP SD",
            questionText = "In Account Determination, how does the system automatically decide which G/L invoice account to post standard revenues?",
            optionA = "Using condition technique scanning key fields like Chart of Accounts, Sales Organization, and Account Assignment Groups.",
            optionB = "By assigning G/L accounts manually on every sales order.",
            optionC = "By selecting random accounts dynamically.",
            optionD = "Through external credit rating records.",
            correctOptionIndex = 0,
            explanation = "Transaction VKOA defines G/L accounts based on conditions such as Cust. Group, Mat. Group, and Chart of Accounts during billing."
        ),
        QuizQuestion(
            technology = "SAP SD",
            questionText = "Which document type is created to issue a credit to a customer for a discrepancy or returned goods in SAP SD?",
            optionA = "Credit Memo Request",
            optionB = "Standard Order",
            optionC = "Consignment Pick-up",
            optionD = "Inquiry",
            correctOptionIndex = 0,
            explanation = "A Credit Memo Request is created to generate a credit memo balance correcting overbilling or damaged product returns."
        ),
        QuizQuestion(
            technology = "SAP SD",
            questionText = "What are the three core structural elements of a standard Sales Area in SAP SD organizational configurations?",
            optionA = "Sales Organization, Distribution Channel, and Division",
            optionB = "Company Code, Plant, and Storage Location",
            optionC = "Sales Office, Sales Group, and Customer Class",
            optionD = "Purchasing Org, Plant, and Vendor Team",
            correctOptionIndex = 0,
            explanation = "The Sales Area is a combination of Sales Org (selling unit), Distribution Channel (market route), and Division (product grouping)."
        ),
        QuizQuestion(
            technology = "SAP SD",
            questionText = "What represents the consequence of Posting a Goods Issue (PGI) in the SAP delivery flows?",
            optionA = "It reduces inventory stock, updates material ledgers, and shifts cost records to cost of goods sold.",
            optionB = "It cancels the entire invoice sequence.",
            optionC = "It recreates customer master values.",
            optionD = "It changes the tax code of the delivering plant.",
            correctOptionIndex = 0,
            explanation = "PGI updates warehouse quantities, records the cost of goods sold in financial accounting, and marks the delivery as completed."
        )
    )

    private val workdayQuestions = listOf(
        QuizQuestion(
            technology = "Workday",
            questionText = "A custom report in Workday fails to display retired worker records. Which configuration controls worker visibility criteria?",
            optionA = "Report Data Source (Active vs All Workers) and related security group permissions.",
            optionB = "The web browser cookies cache configuration.",
            optionC = "The server CPU hyperthreading policies.",
            optionD = "Workday report filters cannot process historic data definitions.",
            correctOptionIndex = 0,
            explanation = "Workday reports rely on Data Sources. Standard 'Active Workers' excludes terminated employees. Switching to 'All Workers' fixes visibility."
        ),
        QuizQuestion(
            technology = "Workday",
            questionText = "What represents a fundamental difference between supervisory organizations and cost center organizations in Workday HCM?",
            optionA = "Supervisory orgs represent the reporting hierarchy (who reports to whom); Cost centers track financial and budget allocations.",
            optionB = "Supervisory orgs are temporary; Cost centers are static.",
            optionC = "Supervisory orgs determine server access; Cost centers determine system integrations.",
            optionD = "They are identical elements with different naming conventions.",
            correctOptionIndex = 0,
            explanation = "Supervisory Orgs are the foundation of Workday HCM, structuring supervisor-employee relations. Cost centers group expenses for business accounting."
        ),
        QuizQuestion(
            technology = "Workday",
            questionText = "How are business processes (e.g., Hire, Change Job) customized and governed inside Workday?",
            optionA = "By writing custom Java code routines on AWS.",
            optionB = "Using Workday's Business Process Framework, defining step actions, approvals, and dynamic routing conditions.",
            optionC = "Through direct modification of underlying DB tables via SQL.",
            optionD = "Workday business processes cannot be customized.",
            correctOptionIndex = 1,
            explanation = "Workday's Business Process Framework allows non-programmatic definition of steps, workflow notifications, approvals, and sub-processes."
        ),
        QuizQuestion(
            technology = "Workday",
            questionText = "Which Workday tool allows developers to build complex, multi-system outbound file integrations utilizing XML/XSLT transformations?",
            optionA = "Workday Studio",
            optionB = "Core Connector",
            optionC = "Enterprise Interface Builder (EIB)",
            optionD = "Custom Reports",
            correctOptionIndex = 0,
            explanation = "Workday Studio is a powerful, graphical development environment designed for constructing complex, highly-customized XML integrations."
        ),
        QuizQuestion(
            technology = "Workday",
            questionText = "In Workday Security, what is the role of an Intersection Security Group?",
            optionA = "To grant access only when membership criteria from multiple security groups are simultaneously satisfied.",
            optionB = "To bypass all security regulations.",
            optionC = "To manage external integration keys.",
            optionD = "To audit login attempts from unregistered devices.",
            correctOptionIndex = 0,
            explanation = "Intersection Security Groups combine multiple groups (e.g. Manager and HR Specialist) using an 'AND' condition to restrict access."
        ),
        QuizQuestion(
            technology = "Workday",
            questionText = "What are Calculated Fields in Workday Reporting, and how do they differ from standard fields?",
            optionA = "Calculated Fields perform programmatic derivations (extracts, math, logic) on existing records during run-time.",
            optionB = "They require manual database updates.",
            optionC = "They are temporary and disappear after logging out.",
            optionD = "They only calculate system clock timings.",
            correctOptionIndex = 0,
            explanation = "Calculated fields let report authors derive custom fields from existing data without writing backend database code."
        ),
        QuizQuestion(
            technology = "Workday",
            questionText = "Which integration type is best suited for simple, standard data exports with minimal source mutations in Workday?",
            optionA = "Enterprise Interface Builder (EIB)",
            optionB = "Workday Studio Project",
            optionC = "SOAP Web Service",
            optionD = "Custom API Handler",
            correctOptionIndex = 0,
            explanation = "Enterprise Interface Builder (EIB) provides an easy, configurable tool for uploading or downloading large volumes of data."
        ),
        QuizQuestion(
            technology = "Workday",
            questionText = "What occurs during the Workday semi-annual Release updates?",
            optionA = "Workday automatically deploys system updates across all customer tenants with no opt-out.",
            optionB = "Customers must purchase a newer software version.",
            optionC = "Servers must remain offline for several days.",
            optionD = "Custom codes must be completely rewritten from scratch.",
            correctOptionIndex = 0,
            explanation = "Workday uses a single-version multi-tenant architecture, deploying updates to all tenants seamlessly twice a year."
        ),
        QuizQuestion(
            technology = "Workday",
            questionText = "In Talent Management, what does a standard Calibration process achieve?",
            optionA = "It standardizes performance reviews and ratings across different managers to ensure fairness and alignment.",
            optionB = "It tests system calculations for accuracy.",
            optionC = "It calibrates database indexes.",
            optionD = "It matches custom certifications.",
            correctOptionIndex = 0,
            explanation = "Calibration processes allow HR teams and business leaders to review worker evaluations collectively, avoiding manager bias."
        ),
        QuizQuestion(
            technology = "Workday",
            questionText = "Which component serves as the core organizational container for tracking financial activities in Workday Financials?",
            optionA = "Company",
            optionB = "Position",
            optionC = "Staffing Model",
            optionD = "Benefits Group",
            correctOptionIndex = 0,
            explanation = "The Company organization represents a distinct legal entity in Workday Financials, serving as the core of financial reporting."
        )
    )

    private val salesforceQuestions = listOf(
        QuizQuestion(
            technology = "Salesforce",
            questionText = "A database transaction hits the governor limit of 'Too many SOQL queries: 101'. The issue happens when updating Accounts. What is the corrective action?",
            optionA = "Wrap the SOQL query in a standard try-catch block inside the loop.",
            optionB = "Refactor the trigger to query relationships outside the loop (bulkify queries) using collection sets.",
            optionC = "Call Database.rollback() inside the loop to reset SOQL limits dynamically.",
            optionD = "Migrate trigger events directly to Process Builder.",
            correctOptionIndex = 1,
            explanation = "Governor limits restrict Apex to 100 SOQL queries per transaction. Bulkifying triggers by querying once before loop execution completely avoids this bottleneck."
        ),
        QuizQuestion(
            technology = "Salesforce",
            questionText = "You configure custom validation rules on Contacts, but an external API integration continues inserting invalid records. Why?",
            optionA = "The API integration user profile has standard 'Bypass All Validation Rules' metadata checked, or the validation fields were not mapped.",
            optionB = "Validation rules do not evaluate API entries.",
            optionC = "The server was cache consolidated.",
            optionD = "Validation rules are disabled during peak hours.",
            correctOptionIndex = 0,
            explanation = "Validation rules apply to all data entries unless bypassed by specific permission checkboxes in custom metadata or user flows."
        ),
        QuizQuestion(
            technology = "Salesforce",
            questionText = "What represents the fundamental differences between Master-Detail and Lookup relationships in Salesforce?",
            optionA = "Master-detail is tightly coupled; detail records are deleted when the master is deleted, and it inherits parent sharing rules. Lookup behaves independently.",
            optionB = "Lookup records are deleted when parent is deleted; Master-detail permits multiple master nodes.",
            optionC = "They are identical relationship parameters.",
            optionD = "Master-detail only supports standard objects.",
            correctOptionIndex = 0,
            explanation = "Master-Detail links records intimately. If the parent is destroyed, all child details are cascade deleted, and child permissions depend on the parent."
        ),
        QuizQuestion(
            technology = "Salesforce",
            questionText = "In Apex, what is the role of the 'with sharing' class declaration?",
            optionA = "It enforces the current user's object-level permissions exclusively.",
            optionB = "It enforces the record-level sharing rules defined for the current user.",
            optionC = "It shares system resources across running database connections.",
            optionD = "It encrypts all local transaction outputs.",
            correctOptionIndex = 1,
            explanation = "Adding 'with sharing' ensures record accessibility rules (OWDs, Role Hierarchy, Share rules) are evaluated during Apex execution."
        ),
        QuizQuestion(
            technology = "Salesforce",
            questionText = "Which flow tool is most recommended to automate complex background database updates and asynchronous notifications without writing code?",
            optionA = "Lightning Flow Builder",
            optionB = "Process Builder",
            optionC = "Workflow Rules",
            optionD = "Apex Trigger",
            correctOptionIndex = 0,
            explanation = "Lightning Flow Builder has replaced Workflow Rules and Process Builder as the declarative automation engine in Salesforce."
        ),
        QuizQuestion(
            technology = "Salesforce",
            questionText = "How do you handle heavy asynchronous data processes (like recalculating 1 million records) within governor caps?",
            optionA = "Batch Apex (implementing Database.Batchable interface)",
            optionB = "Synchronous Trigger classes",
            optionC = "SOQL Query loop iterations",
            optionD = "Lightning Web Component controller methods",
            correctOptionIndex = 0,
            explanation = "Batch Apex breaks large data sets into smaller chunks, running in separate asynchronous transactions with renewed limits."
        ),
        QuizQuestion(
            technology = "Salesforce",
            questionText = "What role does the Apex Flex Queue play in scheduling asynchronous jobs?",
            optionA = "It queues up to 100 Batch jobs, allowing admins to reorder them before execution.",
            optionB = "It executes client queries inside browser caching layers.",
            optionC = "It bypasses CPU timeout limits entirely.",
            optionD = "It translates SOQL into SQL statements.",
            correctOptionIndex = 0,
            explanation = "The Apex Flex Queue allows you to submit up to 100 batch jobs with a status of Holding, letting you manage their execution sequence."
        ),
        QuizQuestion(
            technology = "Salesforce",
            questionText = "In LWC (Lightning Web Components), what is the function of the @wire decorator?",
            optionA = "To read and bind Salesforce schema data or Apex methods reactive state with minimal boilerplate code.",
            optionB = "To write directly to the database without Apex.",
            optionC = "To connect structural components physically to local files.",
            optionD = "To execute high-speed CSS animations.",
            correctOptionIndex = 0,
            explanation = "The @wire decorator enables reactive stream connections to read data from Salesforce services or Apex methods easily."
        ),
        QuizQuestion(
            technology = "Salesforce",
            questionText = "Which security feature controls field-level read/write permissions for specific user profiles in Salesforce?",
            optionA = "Field-Level Security (FLS)",
            optionB = "Organization-Wide Defaults (OWD)",
            optionC = "Sharing Rules",
            optionD = "Role Hierarchy",
            correctOptionIndex = 0,
            explanation = "Field-Level Security (FLS) restricts or enables field visibility and modification capabilities on a per-profile or permission-set basis."
        ),
        QuizQuestion(
            technology = "Salesforce",
            questionText = "What is the primary benefit of utilizing Salesforce Unlocked Packages for custom deployments?",
            optionA = "They eliminate the requirement for test coverage class definitions.",
            optionB = "They organize custom code and metadata into modular containers, streamlining DevOps release pipelines.",
            optionC = "They bypass all system security rules.",
            optionD = "They compile direct binary packages.",
            correctOptionIndex = 1,
            explanation = "Unlocked packages are designed for enterprise app management, allowing modular package builds, updates, and tracking."
        )
    )

    private val appianQuestions = listOf(
        QuizQuestion(
            technology = "Appian",
            questionText = "A process model encounters a memory error because of large recurring loop variables. What is the Appian-recommended practice to resolve process memory bottlenecks?",
            optionA = "Enable 'Clean up finished processes' settings and minimize the duration process instances remain active in memory.",
            optionB = "Convert all process variables to static text configuration files.",
            optionC = "Disable process model alerts globally.",
            optionD = "Appian processes cannot handle high volumes.",
            correctOptionIndex = 0,
            explanation = "Process models should delete or archive completed instances within a short timeframe (e.g. 24 hours) to reclaim system memory."
        ),
        QuizQuestion(
            technology = "Appian",
            questionText = "What represents the function of a Custom Data Type (CDT) in Appian?",
            optionA = "To serve as a logical schema definition mapped to relational database tables to transmit typed variables between processes and interfaces.",
            optionB = "To serve as a local web browser configuration file.",
            optionC = "To manage server hardware nodes.",
            optionD = "To compile raw Java models.",
            correctOptionIndex = 0,
            explanation = "CDTs define complex structures of business data, mapped to database tables (using Hibernate annotations) for easy process integrations."
        ),
        QuizQuestion(
            technology = "Appian",
            questionText = "How does Appian handle real-time integration with external enterprise SOAP/REST endpoints?",
            optionA = "Through Appian Integrations and Connected Systems objects, configuring request attributes dynamically.",
            optionB = "By requiring custom Java plugins for every single external endpoint.",
            optionC = "Appian does not support real-time external connections.",
            optionD = "By saving external files locally and reading them via FTP daily.",
            correctOptionIndex = 0,
            explanation = "Appian Integrations and Connected Systems allow developers to create low-code connections to REST or SOAP endpoints easily."
        ),
        QuizQuestion(
            technology = "Appian",
            questionText = "Which Appian feature allows dynamic, low-code interface layouts (SAIL) to adjust visibility and parameters reactively?",
            optionA = "SAIL dynamic local variables (a!localVariables) and conditional visibility triggers.",
            optionB = "Executing background database sweeps on every click.",
            optionC = "Direct modification of web server HTML files.",
            optionD = "Compiling interface layouts into custom binaries.",
            correctOptionIndex = 0,
            explanation = "Appian SAIL uses dynamic local variables to re-evaluate layouts in response to user modifications instantly on-screen."
        ),
        QuizQuestion(
            technology = "Appian",
            questionText = "What is the primary architectural benefit of utilizing Datastores in Appian integrations?",
            optionA = "They cache entire databases inside browser memories.",
            optionB = "They establish a secure JPA abstraction mapping between Appian CDTs and database tables for convenient inserts, queries, and updates.",
            optionC = "They replace relational databases completely.",
            optionD = "They host external process models.",
            correctOptionIndex = 1,
            explanation = "Datastores act as the connection bridge, translating Appian's CDTs into native SQL transactions automatically."
        ),
        QuizQuestion(
            technology = "Appian",
            questionText = "Explain the difference between a constant and an expression rule in Appian.",
            optionA = "A constant holds a single static value/reference; an expression rule executes reusable SAIL code logic dynamically.",
            optionB = "Constants are public; expression rules are private.",
            optionC = "Constants run in database levels; expression rules run in process layers.",
            optionD = "There is no functional distinction.",
            correctOptionIndex = 0,
            explanation = "Constants store static values or object references across environments. Expression rules evaluate dynamic low-code inputs dynamically."
        ),
        QuizQuestion(
            technology = "Appian",
            questionText = "Which mechanism is best to configure record-level access restrictions declaratively inside Appian Records?",
            optionA = "Appian Record Level Security (RLS) rules",
            optionB = "Database trigger constraints",
            optionC = "Hiding process models from user folders",
            optionD = "Disabling active CSS templates",
            correctOptionIndex = 0,
            explanation = "Record-Level Security lets developers restrict access to records dynamically based on user profiles or record variables."
        ),
        QuizQuestion(
            technology = "Appian",
            questionText = "What occurs when a process model task is configured with 'Escalation' rules in Appian?",
            optionA = "The process terminates instantly with a high error code.",
            optionB = "The task triggers an automated action (e.g. reassigning, notifying, or prioritizing) if not completed within a given timeframe.",
            optionC = "The server restarts dynamically.",
            optionD = "The task is permanently archived.",
            correctOptionIndex = 1,
            explanation = "Escalation paths in Appian define automatic failover steps to ensure tasks do not halt active business workflows indefinitely."
        ),
        QuizQuestion(
            technology = "Appian",
            questionText = "What represents the primary purpose of a 'Sub-Process' node inside Appian Process Planning?",
            optionA = "To run secondary tasks in separate, modular process models for reusability and scalability.",
            optionB = "To duplicate process databases.",
            optionC = "To manage user credentials.",
            optionD = "To execute dynamic visual rendering models.",
            correctOptionIndex = 0,
            explanation = "Sub-processes divide large workflows into manageable, reusable modules, tracking them with clean parameters."
        ),
        QuizQuestion(
            technology = "Appian",
            questionText = "Which Appian tool allows business administrators to view, search, and navigate operational data cohesively across systems?",
            optionA = "Appian Records",
            optionB = "Appian Process Model Studio",
            optionC = "Datastore Log",
            optionD = "Admin Console",
            correctOptionIndex = 0,
            explanation = "Appian Records aggregates business information from various sources (Databases, Salesforce, CSVs) into single interactive profiles."
        )
    )

    private val devopsQuestions = listOf(
        QuizQuestion(
            technology = "DevOps",
            questionText = "Your blue-green deployment fails because the Kubernetes cluster runs out of memory. What is the immediate recovery approach?",
            optionA = "Use kubectl scale to set replica count of the old green deployment to 0, or rollback limit bounds.",
            optionB = "Delete the kube-system namespace to clear host resources manually.",
            optionC = "Turn off CPU hyper-threading on the virtual clusters directly.",
            optionD = "Manually download the docker images inside the worker nodes.",
            correctOptionIndex = 0,
            explanation = "OOMKilled pods indicate memory bounds violation. Scaling down the passive green deployments releases node memory, allowing the active deployment pods to schedule correctly."
        ),
        QuizQuestion(
            technology = "DevOps",
            questionText = "While testing a CI/CD pipeline, a pipeline job fails at the Docker build step. The logs show 'No space left on device'. How do you resolve this?",
            optionA = "Configure a cron job to run 'docker system prune -af --volumes' to clean up dangling build caches and dangling images.",
            optionB = "Decrease the application repository size.",
            optionC = "Upgrade the node RAM from 8GB to 32GB.",
            optionD = "Re-compile all docker images into zip files.",
            correctOptionIndex = 0,
            explanation = "Docker caches intermediate layers. Over time, builders collect orphan volumes and unused image caches. Pruning releases massive disk blocks."
        ),
        QuizQuestion(
            technology = "DevOps",
            questionText = "What represents the fundamental goal of implementing Continuous Integration (CI)?",
            optionA = "To compile and integrate code changes from multiple contributors into a shared depository frequently, verifying builds via automation.",
            optionB = "To deploy code changes to production servers automatically on every save.",
            optionC = "To replace manual software development groups.",
            optionD = "To back up code directories into cloud storage rooms daily.",
            correctOptionIndex = 0,
            explanation = "Continuous Integration centers around automative builds and tests, isolating integration bugs early before releases."
        ),
        QuizQuestion(
            technology = "DevOps",
            questionText = "In Docker, what is the key design difference between a Container and an Image?",
            optionA = "An Image is a read-only template containing instructions; a Container is a runnable instance spawned from the Image.",
            optionB = "An Image runs dynamically; a Container is static.",
            optionC = "Images are local; Containers are strictly cloud-based.",
            optionD = "There is no difference.",
            correctOptionIndex = 0,
            explanation = "An Image defines the system dependencies and file snapshots. Containers add a read-write layer on top of the Image to execute applications."
        ),
        QuizQuestion(
            technology = "DevOps",
            questionText = "What does the concept of 'GitOps' describe in relation to Infrastructure as Code (IaC)?",
            optionA = "Using Git repositories as the Single Source of Truth for infrastructure definitions, executing automated deployments via pull requests.",
            optionB = "Storing server passwords in open Git commits.",
            optionC = "Using Git to control server hardware temperatures.",
            optionD = "Compiling configurations inside Git hooks.",
            correctOptionIndex = 0,
            explanation = "GitOps applies git practices to infrastructure management, tracking changes transparently and synchronizing state using reconciliation loops."
        ),
        QuizQuestion(
            technology = "DevOps",
            questionText = "While deploying a Kubernetes service, what does a status of 'CrashLoopBackOff' pinpoint?",
            optionA = "The pod has crashed, and Kubernetes is waiting before retrying to restart the container.",
            optionB = "The cluster has run out of internet addresses.",
            optionC = "Your source code has syntax compilation errors.",
            optionD = "The service has completed its execution successfully.",
            correctOptionIndex = 0,
            explanation = "CrashLoopBackOff is a state indicating that the container starts up, encounters an error (like database connection failures), crashes, and repeats."
        ),
        QuizQuestion(
            technology = "DevOps",
            questionText = "What represents the primary benefit of utilizing Prometheus and Grafana together?",
            optionA = "Prometheus is a time-series database scraping operational metrics; Grafana visualizes those metrics on interactive dashboards.",
            optionB = "They auto-deploy server code changes.",
            optionC = "They manage database clustering algorithms.",
            optionD = "They format corporate code files.",
            correctOptionIndex = 0,
            explanation = "Prometheus scrapes and queries metrics data. Grafana connects as a data source to generate high-fidelity, visual monitoring panels."
        ),
        QuizQuestion(
            technology = "DevOps",
            questionText = "Which tool is primarily designed for configuration management and automated server state orchestration across thousands of nodes using YAML playbooks?",
            optionA = "Ansible",
            optionB = "Docker",
            optionC = "Jenkins",
            optionD = "Git",
            correctOptionIndex = 0,
            explanation = "Ansible performs agentless configuration management over SSH, orchestrating remote server states based on playbooks."
        ),
        QuizQuestion(
            technology = "DevOps",
            questionText = "In CI/CD, what is the role of a 'Canary Deployment' rollout strategy?",
            optionA = "To direct a small, controlled percentage of traffic to the new release to verify stability prior to full-scale rollout.",
            optionB = "To deploy changes globally with no rollback paths.",
            optionC = "To test deployment speed on virtual networks.",
            optionD = "To perform static code security scans.",
            correctOptionIndex = 0,
            explanation = "Canary rollouts expose updates to a tiny subgroup of users, monitoring exception logs before migrating the remaining crowd."
        ),
        QuizQuestion(
            technology = "DevOps",
            questionText = "What is the primary role of an Nginx Reverse Proxy in modern cloud microservice deployments?",
            optionA = "To act as a centralized gateway routing incoming client requests, balancing loads, and terminating SSL layers securely.",
            optionB = "To store relational database objects in memory.",
            optionC = "To execute background batch jobs.",
            optionD = "To host continuous integration runners.",
            correctOptionIndex = 0,
            explanation = "Nginx sits in front of backend servers, distributing incoming traffic, hiding internal nodes, and managing SSL decryptions."
        )
    )
}
