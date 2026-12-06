package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.NextGenCatalog
import com.example.data.local.CourseProgressEntity
import com.example.data.local.StudentProfileEntity
import com.example.model.AppLanguage
import com.example.model.BiText
import com.example.model.CourseItem
import com.example.ui.components.FuturisticCard
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.NeonBadge
import com.example.ui.components.NeonGradientBrush
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple

@Composable
fun DashboardScreen(
    language: AppLanguage,
    activeProfile: StudentProfileEntity?,
    allProfiles: List<StudentProfileEntity>,
    progressMap: Map<String, CourseProgressEntity>,
    onToggleLanguage: () -> Unit,
    onRegisterStudent: (String, String, String) -> Unit,
    onSwitchProfile: (Int) -> Unit,
    onStartCourseQuiz: (CourseItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var showRegisterDialog by rememberSaveable { mutableStateOf(false) }
    var selectedCertCourse by rememberSaveable { mutableStateOf<String?>(null) }

    val totalLessons = NextGenCatalog.courses.sumOf { it.lessons.size }
    val completedLessons = NextGenCatalog.courses.sumOf { course ->
        progressMap[course.id]?.completedLessonIds?.split(",")?.count { it.isNotBlank() } ?: 0
    }
    val earnedCertificates = NextGenCatalog.courses.filter { course ->
        progressMap[course.id]?.certificateEarned == true
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Profile Header & Auth / Registration Card
        item {
            FuturisticCard(
                modifier = Modifier.widthIn(max = 760.dp),
                borderColor = NeonCyan.copy(alpha = 0.7f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(NeonGradientBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (activeProfile?.fullName?.firstOrNull() ?: 'N').uppercase(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = DeepObsidian
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeProfile?.fullName ?: "NextGen Student",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = activeProfile?.email ?: "student@nextgenai.dev",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            NeonBadge(text = activeProfile?.role ?: "Student", accent = NeonPurple)
                            NeonBadge(text = "${activeProfile?.xpPoints ?: 0} XP", accent = NeonCyan)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { showRegisterDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepObsidian),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("student_register_login_button")
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = BiText("Register / Sign In", "నమోదు / లాగిన్").get(language),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    LanguageToggleChip(language = language, onToggle = onToggleLanguage)
                }

                if (allProfiles.size > 1) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = BiText("Switch Local Account", "ఖాతా మార్చండి").get(language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(allProfiles, key = { it.id }) { prof ->
                            FilterChip(
                                selected = prof.isActive,
                                onClick = { onSwitchProfile(prof.id) },
                                label = { Text(prof.fullName) }
                            )
                        }
                    }
                }
            }
        }

        // Learning Progress Metrics
        item {
            FuturisticCard(modifier = Modifier.widthIn(max = 760.dp)) {
                SectionHeader(
                    title = BiText("Learning Progress", "అభ్యసన పురోగతి").get(language),
                    subtitle = BiText("Saved locally on this device", "పరికరంలో సురక్షితంగా సేవ్ చేయబడింది").get(language)
                )
                Spacer(Modifier.height(12.dp))
                val overallRatio = if (totalLessons == 0) 0f else completedLessons.toFloat() / totalLessons.toFloat()
                LinearProgressIndicator(
                    progress = { overallRatio },
                    color = CyberEmerald,
                    trackColor = DeepObsidian,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricPill(
                        label = BiText("Lessons", "పాఠాలు").get(language),
                        value = "$completedLessons / $totalLessons",
                        accent = NeonCyan
                    )
                    MetricPill(
                        label = BiText("Certificates", "సర్టిఫికెట్లు").get(language),
                        value = "${earnedCertificates.size}",
                        accent = CyberEmerald
                    )
                    MetricPill(
                        label = BiText("Streak", "స్ట్రీక్").get(language),
                        value = "${activeProfile?.streakDays ?: 1}d",
                        accent = NeonPurple
                    )
                }
            }
        }

        // Quiz & Tests Launcher
        item {
            Column(
                modifier = Modifier.widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = BiText("Quizzes & Skill Tests", "క్విజ్‌లు & పరీక్షలు").get(language),
                    subtitle = BiText("Score 70%+ to earn a certificate", "సర్టిఫికెట్ కోసం 70%+ సాధించండి").get(language)
                )
                NextGenCatalog.courses.forEach { course ->
                    val score = progressMap[course.id]?.quizScore ?: -1
                    FuturisticCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = course.title.get(language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (score >= 0) "${BiText("Best Score", "అత్యధిక స్కోర్").get(language)}: $score%"
                                    else BiText("Not attempted yet", "ఇంకా ప్రయత్నించలేదు").get(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (score >= 70) CyberEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = { onStartCourseQuiz(course) },
                                border = BorderStroke(1.dp, NeonPurple),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("dashboard_quiz_btn_${course.id}")
                            ) {
                                Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp), tint = NeonPurple)
                                Spacer(Modifier.size(6.dp))
                                Text(BiText("Take Quiz", "క్విజ్").get(language), color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Earned Certificates Gallery
        item {
            Column(
                modifier = Modifier.widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = BiText("Certificates", "సర్టిఫికెట్లు").get(language),
                    subtitle = BiText("Verified NextGen AI credentials", "నెక్స్ట్‌జెన్ AI అర్హత పత్రాలు").get(language)
                )
                if (earnedCertificates.isEmpty()) {
                    FuturisticCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(32.dp))
                            Text(
                                text = BiText(
                                    "Complete any course quiz with 70%+ to unlock your NextGen AI Certificate.",
                                    "మీ NextGen AI సర్టిఫికెట్ పొందడానికి ఏదైనా కోర్సు క్విజ్‌లో 70%+ సాధించండి."
                                ).get(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    earnedCertificates.forEach { course ->
                        val certCode = progressMap[course.id]?.certificateCode ?: "NGAI-CERT"
                        FuturisticCard(
                            borderColor = CyberEmerald,
                            onClick = { selectedCertCourse = course.id }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    NeonBadge(
                                        text = BiText("VERIFIED CERTIFICATE", "ధృవీకరించబడిన సర్టిఫికెట్").get(language),
                                        accent = CyberEmerald,
                                        icon = Icons.Default.Verified
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = course.title.get(language),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "ID: $certCode · ${activeProfile?.fullName ?: "Student"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NeonCyan
                                    )
                                }
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = CyberEmerald, modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRegisterDialog) {
        StudentRegistrationDialog(
            language = language,
            onDismiss = { showRegisterDialog = false },
            onSubmit = { name, email, role ->
                onRegisterStudent(name, email, role)
                showRegisterDialog = false
            }
        )
    }

    if (selectedCertCourse != null) {
        val course = NextGenCatalog.courses.firstOrNull { it.id == selectedCertCourse }
        val prog = progressMap[selectedCertCourse]
        if (course != null && prog != null) {
            AlertDialog(
                onDismissRequest = { selectedCertCourse = null },
                containerColor = ElevatedNavy,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = CyberEmerald)
                        Text(BiText("NextGen AI Certificate", "NextGen AI సర్టిఫికెట్").get(language))
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = BiText("Awarded To:", "ప్రదానం చేయబడినది:").get(language),
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )
                        Text(
                            text = activeProfile?.fullName ?: "Student",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${BiText("Course", "కోర్సు").get(language)}: ${course.title.get(language)}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "${BiText("Score", "స్కోర్").get(language)}: ${prog.quizScore}% · ID: ${prog.certificateCode}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberEmerald
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { selectedCertCourse = null },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepObsidian)
                    ) {
                        Text(BiText("Close", "మూసివేయండి").get(language))
                    }
                }
            )
        }
    }
}

@Composable
private fun MetricPill(
    label: String,
    value: String,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = accent)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StudentRegistrationDialog(
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf("Student") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedNavy,
        title = {
            Text(BiText("Student Registration & Sign In", "విద్యార్థి నమోదు & లాగిన్").get(language))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(BiText("Full Name", "పూర్తి పేరు").get(language)) },
                    singleLine = true,
                    modifier = Modifier.testTag("register_name_input")
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(BiText("Email Address", "ఇమెయిల్").get(language)) },
                    singleLine = true,
                    modifier = Modifier.testTag("register_email_input")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Student", "Developer", "Creator", "Business")) { r ->
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(r) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(name, email, role) },
                enabled = name.trim().length >= 2 && email.contains("@"),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepObsidian),
                modifier = Modifier.testTag("submit_register_button")
            ) {
                Text(BiText("Continue", "కొనసాగండి").get(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(BiText("Cancel", "రద్దు").get(language))
            }
        }
    )
}
