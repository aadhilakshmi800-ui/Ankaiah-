package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.NextGenDatabase
import com.example.data.repository.HubRepository
import com.example.data.repository.PlaceholderAiRepository
import com.example.model.AppLanguage
import com.example.model.NextGenTab
import com.example.ui.NextGenViewModel
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.NeonGradientBrush
import com.example.ui.screens.AcademyScreen
import com.example.ui.screens.AiStudioScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.LabScreen
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NextGenAITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = NextGenDatabase.getInstance(applicationContext)
        val repository = HubRepository(
            studentProfileDao = db.studentProfileDao(),
            courseProgressDao = db.courseProgressDao(),
            experimentDao = db.experimentDao(),
            aiInteractionDao = db.aiInteractionDao(),
            aiRepository = PlaceholderAiRepository()
        )

        setContent {
            NextGenAITheme {
                val vm: NextGenViewModel = viewModel(
                    factory = NextGenViewModel.provideFactory(repository)
                )
                NextGenAppRoot(viewModel = vm)
            }
        }
    }
}

@Composable
fun NextGenAppRoot(viewModel: NextGenViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val aiStudioSubTab by viewModel.aiStudioSubTab.collectAsStateWithLifecycle()
    val academySubTab by viewModel.academySubTab.collectAsStateWithLifecycle()
    val selectedTool by viewModel.selectedTool.collectAsStateWithLifecycle()
    val aiToolRunState by viewModel.aiToolRunState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val chatSending by viewModel.chatSending.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val recentToolOutputs by viewModel.recentToolOutputs.collectAsStateWithLifecycle()
    val academySelection by viewModel.academySelection.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val allProfiles by viewModel.allProfiles.collectAsStateWithLifecycle()
    val progressMap by viewModel.courseProgressMap.collectAsStateWithLifecycle()
    val experiments by viewModel.experiments.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBannerMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            snackbarHostState.showSnackbar(statusBanner!!)
            viewModel.dismissBanner()
        }
    }

    if (selectedTab != NextGenTab.HUB && academySelection.course == null) {
        BackHandler { viewModel.selectTab(NextGenTab.HUB) }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepObsidian, MidnightNavy, DeepObsidian)
                )
            )
    ) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                NextGenTopBar(
                    language = language,
                    onToggleLanguage = viewModel::toggleLanguage
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MidnightNavy.copy(alpha = 0.96f),
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        NextGenTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label.get(language)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label.get(language),
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NeonCyan,
                                    selectedTextColor = NeonCyan,
                                    indicatorColor = NeonCyan.copy(alpha = 0.16f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MidnightNavy,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.size(12.dp))
                        NextGenTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label.get(language)
                                    )
                                },
                                label = { Text(tab.label.get(language)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NeonCyan,
                                    selectedTextColor = NeonCyan,
                                    indicatorColor = NeonCyan.copy(alpha = 0.16f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (selectedTab) {
                        NextGenTab.HUB -> HubScreen(
                            language = language,
                            profile = activeProfile,
                            progressMap = progressMap,
                            onOpenAssistant = viewModel::openAiAssistant,
                            onOpenTools = viewModel::openAiToolsHub,
                            onOpenLearn = viewModel::openLearningCenter,
                            onOpenDevZone = viewModel::openDeveloperZone,
                            onOpenLab = { viewModel.selectTab(NextGenTab.LAB) },
                            onOpenDashboard = { viewModel.selectTab(NextGenTab.DASHBOARD) }
                        )

                        NextGenTab.AI_STUDIO -> AiStudioScreen(
                            language = language,
                            subTab = aiStudioSubTab,
                            onSubTabChange = viewModel::setAiStudioSubTab,
                            chatMessages = chatMessages,
                            chatSending = chatSending,
                            chatError = chatError,
                            onSendChat = viewModel::sendChat,
                            onClearChat = viewModel::clearChat,
                            selectedTool = selectedTool,
                            onSelectTool = viewModel::selectTool,
                            aiToolRunState = aiToolRunState,
                            recentToolOutputs = recentToolOutputs,
                            onRunTool = viewModel::runSelectedTool
                        )

                        NextGenTab.ACADEMY -> AcademyScreen(
                            language = language,
                            subTab = academySubTab,
                            onSubTabChange = viewModel::setAcademySubTab,
                            selection = academySelection,
                            progressMap = progressMap,
                            onOpenCourse = viewModel::openCourse,
                            onStartQuiz = viewModel::startCourseQuiz,
                            onCloseDetail = viewModel::closeCourseDetail,
                            onToggleLesson = viewModel::toggleLesson,
                            onSubmitQuiz = viewModel::submitQuiz
                        )

                        NextGenTab.LAB -> LabScreen(
                            language = language,
                            experiments = experiments,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onCycleStatus = viewModel::cycleExperimentStatus,
                            onAddExperiment = viewModel::addExperiment,
                            onDeleteExperiment = viewModel::deleteExperiment
                        )

                        NextGenTab.DASHBOARD -> DashboardScreen(
                            language = language,
                            activeProfile = activeProfile,
                            allProfiles = allProfiles,
                            progressMap = progressMap,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onRegisterStudent = viewModel::registerStudent,
                            onSwitchProfile = viewModel::switchStudentProfile,
                            onStartCourseQuiz = { course ->
                                viewModel.openLearningCenter(course)
                                viewModel.startCourseQuiz(course)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NextGenTopBar(
    language: AppLanguage,
    onToggleLanguage: () -> Unit
) {
    Surface(
        color = DeepObsidian.copy(alpha = 0.92f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(NeonGradientBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = DeepObsidian,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "NextGen AI",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (language == AppLanguage.TE) "ఫ్యూచర్ టెక్నాలజీ హబ్" else "Future Technology Hub",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonPurple
                    )
                }
            }

            LanguageToggleChip(
                language = language,
                onToggle = onToggleLanguage
            )
        }
    }
}

private fun tabIcon(tab: NextGenTab, selected: Boolean) = when (tab) {
    NextGenTab.HUB -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    NextGenTab.AI_STUDIO -> if (selected) Icons.Filled.Psychology else Icons.Outlined.Psychology
    NextGenTab.ACADEMY -> if (selected) Icons.Filled.School else Icons.Outlined.School
    NextGenTab.LAB -> if (selected) Icons.Filled.Science else Icons.Outlined.Science
    NextGenTab.DASHBOARD -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
}
