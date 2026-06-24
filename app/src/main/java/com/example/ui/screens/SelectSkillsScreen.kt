package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.SpotAwardViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SelectSkillsScreen(viewModel: SpotAwardViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val tech = profile?.technology ?: "Java"

    val suggestions = remember(tech) {
        getSuggestedSkills(tech)
    }

    var customSkillInput by remember { mutableStateOf("") }
    val selectedSkills = remember { mutableStateListOf<String>() }
    var errorMessage by remember { mutableStateOf("") }

    // Init with some defaults if list is empty
    val profileSkills = profile?.skills
    LaunchedEffect(profileSkills, suggestions) {
        if (selectedSkills.isEmpty()) {
            val savedSkills = profileSkills?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
            if (!savedSkills.isNullOrEmpty()) {
                selectedSkills.clear()
                selectedSkills.addAll(savedSkills)
            } else {
                selectedSkills.clear()
                selectedSkills.addAll(suggestions.take(5))
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "CHOOSE SKILL DECK",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    val hadSkills = !profile?.skills.isNullOrBlank()
                    if (hadSkills) {
                        IconButton(onClick = { viewModel.navigateTo("profile") }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CorporateBlue
                )
            )
        },
        modifier = Modifier.testTag("select_skills_root")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightSurface)
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
            ) {
                // Topic card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, LightBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CorporateYellow.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WorkspacePremium,
                                        contentDescription = "Skills Verified",
                                        tint = CorporateBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "CUSTOMIZE SKILL DECK",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CorporateBlue
                                    )
                                    Text(
                                        text = "Track: $tech",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Build your custom-tailored skill compliance profile. SPOT Award benchmark engine generates verification challenges mapped to these exact key capabilities.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMedium,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Selected Skills List
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, LightBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ACTIVE SKILLSET PILES (${selectedSkills.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMedium
                                )
                                Text(
                                    text = "Minimum 5 skills mandatory",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedSkills.size >= 5) ColorSuccess else ColorError
                                )
                            }

                            if (selectedSkills.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No skills added yet. Select from choices below or type custom ones.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMedium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    selectedSkills.forEach { skill ->
                                        Surface(
                                            modifier = Modifier
                                                .clickable { selectedSkills.remove(skill) },
                                            shape = RoundedCornerShape(20.dp),
                                            color = CorporateBlue.copy(alpha = 0.1f),
                                            border = BorderStroke(1.dp, CorporateBlue.copy(alpha = 0.4f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = skill,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CorporateBlue,
                                                    fontSize = 11.sp
                                                )
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Remove skill",
                                                    tint = CorporateBlue,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Add Custom Skill
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, LightBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "ADD CUSTOM SPECIFIC CAPABILITY",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextMedium,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            OutlinedTextField(
                                value = customSkillInput,
                                onValueChange = { customSkillInput = it },
                                placeholder = { Text("e.g. Redis, Kubernetes, React, Python") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            if (customSkillInput.isNotBlank()) {
                                                val trimmed = customSkillInput.trim()
                                                if (!selectedSkills.contains(trimmed)) {
                                                    selectedSkills.add(trimmed)
                                                }
                                                customSkillInput = ""
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.Add, "Add custom skill", tint = CorporateBlue)
                                    }
                                },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = {
                                    if (customSkillInput.isNotBlank()) {
                                        val trimmed = customSkillInput.trim()
                                        if (!selectedSkills.contains(trimmed)) {
                                            selectedSkills.add(trimmed)
                                        }
                                        customSkillInput = ""
                                    }
                                }),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextDark,
                                    unfocusedTextColor = TextDark,
                                    focusedBorderColor = CorporateBlue,
                                    unfocusedBorderColor = LightBorder
                                )
                            )
                        }
                    }
                }

                // Suggested Skills Pile
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, LightBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "SUGGESTED FOR $tech TRACK",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextMedium,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                suggestions.forEach { suggestion ->
                                    val isSelected = selectedSkills.contains(suggestion)
                                    Surface(
                                        modifier = Modifier
                                            .clickable {
                                                if (isSelected) {
                                                    selectedSkills.remove(suggestion)
                                                } else {
                                                    selectedSkills.add(suggestion)
                                                }
                                            },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) CorporateBlue else LightSurface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) CorporateYellow else LightBorder
                                        )
                                    ) {
                                        Text(
                                            text = suggestion,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else TextDark,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom CTA section
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                border = BorderStroke(1.dp, LightBorder),
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = ColorError,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }

                    Button(
                        onClick = {
                            if (selectedSkills.size < 5) {
                                errorMessage = "Exactly or at least 5 skills are mandatory. (Currently you selected: ${selectedSkills.size}/5)"
                            } else {
                                errorMessage = ""
                                val skillsString = selectedSkills.joinToString(", ")
                                viewModel.updateProfileSkills(skillsString)
                                viewModel.navigateTo("dashboard")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("skills_proceed_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = CorporateBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Proceed to SPOT Award Deck",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

fun getSuggestedSkills(tech: String?): List<String> {
    val cleanTech = tech?.trim()?.lowercase() ?: ""
    return when {
        cleanTech.contains("java") -> listOf(
            "Java 17/21", "Spring Boot 3", "Spring Security", "PostgreSQL", 
            "Redis", "Kafka", "Docker", "Kubernetes", "AWS", "JUnit 5 + Mockito", "GitHub Actions CI/CD"
        )
        cleanTech.contains("react") || cleanTech.contains("js") -> listOf(
            "React 18", "Next.js 14", "TypeScript", "Redux Toolkit", 
            "Tailwind CSS", "GraphQL", "Jest + RTL", "Vite", "Node.js", "Docker", "CI/CD Github Actions"
        )
        cleanTech.contains("spring") -> listOf(
            "Spring Boot 3", "Spring Cloud", "Spring Security", "Microservices", 
            "PostgreSQL", "RabbitMQ", "Redis", "Docker", "Kubernetes", "JUnit 5", "Maven/Gradle"
        )
        cleanTech.contains("aws") || cleanTech.contains("cloud") -> listOf(
            "AWS Lambda", "EC2", "S3", "DynamoDB", "ECS/EKS", "AWS IAM", 
            "Terraform / Cdktf", "CloudFormation", "API Gateway", "CloudWatch", "CI/CD CodePipeline"
        )
        cleanTech.contains("sap") -> listOf(
            "SAP ECC/S4HANA", "Pricing & Billing", "Order-to-Cash (OTC)", "SAP ABAP basics", 
            "Web Dynpro", "EDI / IDoc Integration", "LSMW", "SAP Fiori", "SAP BRF+"
        )
        cleanTech.contains("workday") -> listOf(
            "Workday HCM", "Workday Integrations", "EIB", "Workday Studio", 
            "Calculated Fields", "XSLT/XML", "Report Writer", "Workday BIRT", "Prism Analytics"
        )
        cleanTech.contains("salesforce") -> listOf(
            "Apex Coding", "Lightning Web Components (LWC)", "Visualforce", "SOQL/SOSL", 
            "Salesforce Flows", "MuleSoft", "Copado CI/CD", "OmniStudio", "Marketing Cloud"
        )
        cleanTech.contains("appian") -> listOf(
            "Appian SAIL", "Appian Process Model", "Records & Reports", "Expression Rules", 
            "Web APIs", "Appian Integration", "Database Design", "Appian DevOps"
        )
        cleanTech.contains("devops") || cleanTech.contains("infra") -> listOf(
            "Docker", "Kubernetes", "Terraform", "Ansible", "Jenkins", 
            "GitLab CI/CD", "AWS/Azure/GCP", "Prometheus & Grafana", "Linux Bash Scripting", "ArgoCD", "Helm"
        )
        else -> listOf(
            "Git & GitHub", "RESTful APIs", "Docker", "Unit Testing", "CI/CD Pipelines", 
            "System Architecture", "Agile / Scrum", "Cloud Architecture"
        )
    }
}
