package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.NextGenCatalog
import com.example.data.local.CourseProgressEntity
import com.example.data.local.StudentProfileEntity
import com.example.model.AiToolType
import com.example.model.AppLanguage
import com.example.model.BiText
import com.example.model.CourseItem
import com.example.model.NextGenTab
import com.example.ui.components.FuturisticCard
import com.example.ui.components.NeonBadge
import com.example.ui.components.NeonGradientBrush
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple

private data class HubModuleShortcut(
    val title: BiText,
    val subtitle: BiText,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun HubScreen(
    language: AppLanguage,
    profile: StudentProfileEntity?,
    progressMap: Map<String, CourseProgressEntity>,
    onOpenAssistant: () -> Unit,
    onOpenTools: (AiToolType?) -> Unit,
    onOpenLearn: (CourseItem?) -> Unit,
    onOpenDevZone: () -> Unit,
    onOpenLab: () -> Unit,
    onOpenDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val completedCerts = progressMap.values.count { it.certificateEarned }
    val shortcuts = listOf(
        HubModuleShortcut(
            title = BiText("AI Assistant", "AI అసిస్టెంట్"),
            subtitle = BiText("Telugu + English Chat", "తెలుగు & ఇంగ్లీష్ చాట్"),
            icon = Icons.Default.Psychology,
            accent = NeonCyan,
            testTag = "hub_card_assistant",
            onClick = onOpenAssistant
        ),
        HubModuleShortcut(
            title = BiText("AI Tools Hub", "AI టూల్స్ హబ్"),
            subtitle = BiText("5 Creator & Code Tools", "టెక్స్ట్, కోడ్, స్టడీ టూల్స్"),
            icon = Icons.Default.Build,
            accent = NeonPurple,
            testTag = "hub_card_tools",
            onClick = { onOpenTools(null) }
        ),
        HubModuleShortcut(
            title = BiText("Learning Center", "లెర్నింగ్ సెంటర్"),
            subtitle = BiText("AI, Python & Deep Learning", "AI, పైథాన్ & డీప్ లెర్నింగ్"),
            icon = Icons.Default.School,
            accent = ElectricBlue,
            testTag = "hub_card_learn",
            onClick = { onOpenLearn(null) }
        ),
        HubModuleShortcut(
            title = BiText("Innovation Lab", "ఇన్నోవేషన్ ల్యాబ్"),
            subtitle = BiText("Experiments & Research", "ప్రాజెక్ట్ ఐడియాలు & పరిశోధన"),
            icon = Icons.Default.Science,
            accent = CyberEmerald,
            testTag = "hub_card_lab",
            onClick = onOpenLab
        ),
        HubModuleShortcut(
            title = BiText("Developer Zone", "డెవలపర్ జోన్"),
            subtitle = BiText("APIs, Models & Blueprints", "API గైడ్స్ & మోడల్ వివరాలు"),
            icon = Icons.Default.Code,
            accent = NeonCyan,
            testTag = "hub_card_devzone",
            onClick = onOpenDevZone
        ),
        HubModuleShortcut(
            title = BiText("Student Dashboard", "విద్యార్థి డాష్‌బోర్డ్"),
            subtitle = BiText("Quizzes, XP & Certificates", "క్విజ్‌లు & సర్టిఫికెట్లు"),
            icon = Icons.Default.Person,
            accent = NeonPurple,
            testTag = "hub_card_dashboard",
            onClick = onOpenDashboard
        )
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(DeepObsidian)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_neural_core_1796529167879),
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(236.dp),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    DeepObsidian.copy(alpha = 0.25f),
                                    DeepObsidian.copy(alpha = 0.85f),
                                    DeepObsidian
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NeonBadge(
                        text = BiText("FUTURE TECHNOLOGY HUB", "భవిష్యత్తు సాంకేతిక కేంద్రం").get(language),
                        accent = NeonCyan,
                        icon = Icons.Default.AutoAwesome
                    )
                    Text(
                        text = if (language == AppLanguage.TE) {
                            stringResource(R.string.app_tagline_te)
                        } else {
                            stringResource(R.string.app_tagline)
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Button(
                            onClick = onOpenAssistant,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepObsidian),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("hero_ask_ai_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(
                                text = BiText("Ask AI Assistant", "AI ని అడగండి").get(language),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        OutlinedButton(
                            onClick = { onOpenLearn(null) },
                            border = BorderStroke(1.dp, NeonPurple),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("hero_explore_courses_button")
                        ) {
                            Text(
                                text = BiText("Start Learning", "నేర్చుకోవడం ప్రారంభించండి").get(language),
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Student Quick Status Strip
        item {
            FuturisticCard(
                modifier = Modifier.widthIn(max = 760.dp),
                onClick = onOpenDashboard
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BiText(
                                "Welcome back, ${profile?.fullName ?: "Innovator"}",
                                "స్వాగతం, ${profile?.fullName ?: "విద్యార్థి"}"
                            ).get(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${profile?.role ?: "Student"} · ${profile?.xpPoints ?: 0} XP · $completedCerts ${BiText("Certificates", "సర్టిఫికెట్లు").get(language)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonCyan
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(NeonGradientBrush)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "${profile?.streakDays ?: 1}d 🔥",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepObsidian
                        )
                    }
                }
            }
        }

        // 6-Module Command Grid (2 columns)
        item {
            Column(
                modifier = Modifier.widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = BiText("NextGen Platform Modules", "నెక్స్ట్‌జెన్ AI విభాగాలు").get(language),
                    subtitle = BiText("Learn, build, experiment & innovate", "నేర్చుకోండి, నిర్మించండి & ఆవిష్కరించండి").get(language)
                )
                shortcuts.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { item ->
                            FuturisticCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag(item.testTag),
                                borderColor = item.accent.copy(alpha = 0.65f),
                                onClick = item.onClick
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = item.accent.copy(alpha = 0.16f),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = null,
                                            tint = item.accent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = item.title.get(language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.subtitle.get(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Featured Courses Horizontal Carousel
        item {
            Column(
                modifier = Modifier.widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = BiText("Featured AI Tracks", "ప్రముఖ AI కోర్సులు").get(language),
                    actionText = BiText("View All", "అన్నీ చూడండి").get(language),
                    onActionClick = { onOpenLearn(null) }
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(NextGenCatalog.courses) { course ->
                        val prog = progressMap[course.id]
                        val doneCount = prog?.completedLessonIds?.split(",")?.count { it.isNotBlank() } ?: 0
                        FuturisticCard(
                            modifier = Modifier
                                .widthIn(min = 250.dp, max = 270.dp)
                                .testTag("hub_featured_course_${course.id}"),
                            onClick = { onOpenLearn(course) }
                        ) {
                            NeonBadge(
                                text = course.level.label.get(language),
                                accent = if (course.level.name == "BEGINNER") CyberEmerald else NeonPurple
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = course.title.get(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = course.description.get(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$doneCount/${course.lessons.size} ${BiText("lessons", "పాఠాలు").get(language)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonCyan
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
