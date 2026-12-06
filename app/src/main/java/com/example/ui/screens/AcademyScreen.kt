package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.NextGenCatalog
import com.example.data.local.CourseProgressEntity
import com.example.model.AppLanguage
import com.example.model.BiText
import com.example.model.CourseItem
import com.example.model.CourseLevel
import com.example.ui.AcademySelection
import com.example.ui.components.CodeBlockCard
import com.example.ui.components.FuturisticCard
import com.example.ui.components.NeonBadge
import com.example.ui.theme.BorderGlow
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple

@Composable
fun AcademyScreen(
    language: AppLanguage,
    subTab: Int,
    onSubTabChange: (Int) -> Unit,
    selection: AcademySelection,
    progressMap: Map<String, CourseProgressEntity>,
    onOpenCourse: (CourseItem) -> Unit,
    onStartQuiz: (CourseItem) -> Unit,
    onCloseDetail: () -> Unit,
    onToggleLesson: (String, String) -> Unit,
    onSubmitQuiz: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (selection.course != null) {
        BackHandler { onCloseDetail() }
        if (selection.quizMode) {
            CourseQuizView(
                course = selection.course,
                language = language,
                onBack = onCloseDetail,
                onSubmit = { score ->
                    onSubmitQuiz(selection.course.id, score)
                    onCloseDetail()
                },
                modifier = modifier
            )
        } else {
            CourseDetailView(
                course = selection.course,
                progress = progressMap[selection.course.id],
                language = language,
                onBack = onCloseDetail,
                onToggleLesson = { lessonId -> onToggleLesson(selection.course.id, lessonId) },
                onStartQuiz = { onStartQuiz(selection.course) },
                modifier = modifier
            )
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
        ) {
            listOf(
                BiText("Learning Center", "లెర్నింగ్ సెంటర్"),
                BiText("Developer Zone", "డెవలపర్ జోన్")
            ).forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = subTab == idx,
                    onClick = { onSubTabChange(idx) },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = ElectricBlue.copy(alpha = 0.25f),
                        activeContentColor = NeonCyan,
                        inactiveContainerColor = ElevatedNavy,
                        inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag(if (idx == 0) "subtab_learning_center" else "subtab_developer_zone")
                ) {
                    Text(label.get(language), style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (subTab == 0) {
            LearningCenterList(
                language = language,
                progressMap = progressMap,
                onOpenCourse = onOpenCourse,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 760.dp)
            )
        } else {
            DeveloperZoneContent(
                language = language,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 760.dp)
            )
        }
    }
}

@Composable
private fun LearningCenterList(
    language: AppLanguage,
    progressMap: Map<String, CourseProgressEntity>,
    onOpenCourse: (CourseItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedLevel by rememberSaveable { mutableStateOf<CourseLevel?>(null) }
    val filteredCourses = remember(selectedLevel) {
        if (selectedLevel == null) NextGenCatalog.courses
        else NextGenCatalog.courses.filter { it.level == selectedLevel }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(DeepObsidian)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_academy_brain_1796529166969),
                    contentDescription = stringResource(R.string.cd_academy_art),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(DeepObsidian.copy(alpha = 0.9f), DeepObsidian.copy(alpha = 0.3f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    NeonBadge(
                        text = BiText("AI & ML ACADEMY", "AI & ML అకాడమీ").get(language),
                        accent = NeonCyan
                    )
                    Text(
                        text = BiText(
                            "Beginner to Advanced AI Tracks",
                            "ప్రారంభం నుండి అధునాతన AI కోర్సులు"
                        ).get(language),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = BiText(
                            "Python · Machine Learning · Deep Learning · GenAI",
                            "పైథాన్ · మెషిన్ లెర్నింగ్ · డీప్ లెర్నింగ్"
                        ).get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCyan
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedLevel == null,
                        onClick = { selectedLevel = null },
                        label = { Text(BiText("All Levels", "అన్ని స్థాయిలు").get(language)) }
                    )
                }
                items(CourseLevel.entries) { level ->
                    FilterChip(
                        selected = selectedLevel == level,
                        onClick = { selectedLevel = level },
                        label = { Text(level.label.get(language)) }
                    )
                }
            }
        }

        items(filteredCourses, key = { it.id }) { course ->
            val progress = progressMap[course.id]
            val doneIds = progress?.completedLessonIds?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
            val ratio = if (course.lessons.isEmpty()) 0f else doneIds.size.toFloat() / course.lessons.size.toFloat()

            FuturisticCard(
                modifier = Modifier.testTag("course_card_${course.id}"),
                onClick = { onOpenCourse(course) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeonBadge(text = course.level.label.get(language), accent = NeonPurple)
                    if (progress?.certificateEarned == true) {
                        NeonBadge(
                            text = BiText("Certified", "సర్టిఫైడ్").get(language),
                            accent = CyberEmerald,
                            icon = Icons.Default.EmojiEvents
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = course.title.get(language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = course.description.get(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { ratio },
                    color = NeonCyan,
                    trackColor = DeepObsidian,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${doneIds.size}/${course.lessons.size} ${BiText("Lessons", "పాఠాలు").get(language)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonCyan
                    )
                    if ((progress?.quizScore ?: -1) >= 0) {
                        Text(
                            text = "${BiText("Best Quiz", "క్విజ్ స్కోర్").get(language)}: ${progress?.quizScore}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberEmerald
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseDetailView(
    course: CourseItem,
    progress: CourseProgressEntity?,
    language: AppLanguage,
    onBack: () -> Unit,
    onToggleLesson: (String) -> Unit,
    onStartQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val completed = progress?.completedLessonIds?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("course_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeonCyan)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = course.title.get(language),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${course.level.label.get(language)} · ${completed.size}/${course.lessons.size} ${BiText("Completed", "పూర్తయ్యాయి").get(language)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCyan
                    )
                }
            }
        }

        items(course.lessons, key = { it.id }) { lesson ->
            val isDone = completed.contains(lesson.id)
            FuturisticCard(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .testTag("lesson_card_${lesson.id}"),
                borderColor = if (isDone) CyberEmerald else BorderGlow,
                onClick = { onToggleLesson(lesson.id) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = lesson.title.get(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = if (isDone) "Lesson completed" else "Mark lesson completed",
                        tint = if (isDone) CyberEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = lesson.summary.get(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (lesson.codeSnippet != null) {
                    Spacer(Modifier.height(10.dp))
                    CodeBlockCard(code = lesson.codeSnippet, languageTag = "PYTHON")
                }
            }
        }

        item {
            Button(
                onClick = onStartQuiz,
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple, contentColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .height(52.dp)
                    .testTag("start_course_quiz_button")
            ) {
                Icon(Icons.Default.Quiz, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(
                    text = BiText("Take Course Quiz & Unlock Certificate", "క్విజ్ రాసి సర్టిఫికెట్ పొందండి").get(language),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun CourseQuizView(
    course: CourseItem,
    language: AppLanguage,
    onBack: () -> Unit,
    onSubmit: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val answers = remember { mutableStateMapOf<String, Int>() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("quiz_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeonCyan)
                }
                Text(
                    text = "${course.title.get(language)} · ${BiText("Quiz", "క్విజ్").get(language)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        items(course.quiz, key = { it.id }) { q ->
            FuturisticCard(modifier = Modifier.widthIn(max = 760.dp)) {
                Text(
                    text = q.prompt.get(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                q.options.forEachIndexed { idx, opt ->
                    val chosen = answers[q.id] == idx
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { answers[q.id] = idx }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = chosen,
                            onClick = { answers[q.id] = idx },
                            colors = RadioButtonDefaults.colors(selectedColor = NeonCyan)
                        )
                        Text(
                            text = opt.get(language),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    val correct = course.quiz.count { q -> answers[q.id] == q.correctIndex }
                    val score = if (course.quiz.isEmpty()) 100 else (correct * 100) / course.quiz.size
                    onSubmit(score)
                },
                enabled = answers.size == course.quiz.size,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepObsidian),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .height(52.dp)
                    .testTag("submit_quiz_button")
            ) {
                Text(
                    text = BiText("Submit Quiz", "క్విజ్ సబ్మిట్ చేయండి").get(language),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun DeveloperZoneContent(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Text(
                text = BiText("AI Model Specifications", "AI మోడల్ వివరాలు").get(language),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        items(NextGenCatalog.aiModels, key = { it.name }) { spec ->
            FuturisticCard(borderColor = NeonCyan.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = spec.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NeonCyan
                    )
                    NeonBadge(text = spec.contextWindow, accent = NeonPurple)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${spec.family} · ${spec.latencyTier.get(language)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberEmerald
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = spec.bestFor.get(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Text(
                text = BiText("Coding Tutorials & API Integration", "కోడింగ్ ట్యుటోరియల్స్ & API ఇంటిగ్రేషన్").get(language),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        items(NextGenCatalog.devGuides, key = { it.id }) { guide ->
            FuturisticCard {
                NeonBadge(text = guide.tag, accent = ElectricBlue)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = guide.title.get(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = guide.summary.get(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                CodeBlockCard(code = guide.codeExample, languageTag = guide.tag)
            }
        }
    }
}
