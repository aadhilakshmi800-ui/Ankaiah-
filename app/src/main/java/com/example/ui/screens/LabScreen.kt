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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.local.ExperimentEntity
import com.example.model.AppLanguage
import com.example.model.BiText
import com.example.ui.components.FuturisticCard
import com.example.ui.components.NeonBadge
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple

@Composable
fun LabScreen(
    language: AppLanguage,
    experiments: List<ExperimentEntity>,
    onToggleBookmark: (ExperimentEntity) -> Unit,
    onCycleStatus: (ExperimentEntity) -> Unit,
    onAddExperiment: (String, String, String, String, String) -> Unit,
    onDeleteExperiment: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf("All", "Project Idea", "Experiment", "Research", "Resource")
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }

    val filtered = remember(experiments, selectedCategory) {
        if (selectedCategory == "All") experiments
        else experiments.filter { it.category == selectedCategory }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(DeepObsidian)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_lab_quantum_chip_1796529168036),
                        contentDescription = stringResource(R.string.cd_lab_art),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(165.dp),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, DeepObsidian.copy(alpha = 0.88f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        NeonBadge(
                            text = BiText("AI INNOVATION LAB", "AI ఇన్నోవేషన్ ల్యాబ్").get(language),
                            accent = CyberEmerald,
                            icon = Icons.Default.Science
                        )
                        Text(
                            text = BiText(
                                "AI Ideas, Experiments & Research",
                                "AI ప్రాజెక్ట్ ఐడియాలు, ప్రయోగాలు & పరిశోధన"
                            ).get(language),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            item {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { exp ->
                val statusColor = when (exp.status) {
                    "Completed" -> CyberEmerald
                    "Prototyping" -> NeonPurple
                    else -> NeonCyan
                }
                FuturisticCard(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .testTag("experiment_card_${exp.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            NeonBadge(text = exp.category, accent = NeonCyan)
                            NeonBadge(text = exp.difficulty, accent = NeonPurple)
                        }
                        Row {
                            if (exp.isUserCreated) {
                                IconButton(onClick = { onDeleteExperiment(exp.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete custom experiment",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onToggleBookmark(exp) },
                                modifier = Modifier.testTag("bookmark_button_${exp.id}")
                            ) {
                                Icon(
                                    imageVector = if (exp.bookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = "Bookmark experiment",
                                    tint = if (exp.bookmarked) NeonCyan else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (language == AppLanguage.TE) exp.titleTe else exp.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (language == AppLanguage.TE) exp.summaryTe else exp.summaryEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = exp.techStack,
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )
                        Surface(
                            onClick = { onCycleStatus(exp) },
                            shape = RoundedCornerShape(50),
                            color = statusColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, statusColor),
                            modifier = Modifier.testTag("status_cycle_${exp.id}")
                        ) {
                            Text(
                                text = exp.status,
                                style = MaterialTheme.typography.labelMedium,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = NeonCyan,
            contentColor = DeepObsidian,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("add_experiment_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add AI Idea")
        }
    }

    if (showCreateDialog) {
        NewExperimentDialog(
            language = language,
            onDismiss = { showCreateDialog = false },
            onSave = { title, summary, cat, diff, stack ->
                onAddExperiment(title, summary, cat, diff, stack)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun NewExperimentDialog(
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var summary by rememberSaveable { mutableStateOf("") }
    var techStack by rememberSaveable { mutableStateOf("Python · Gemini") }
    var category by rememberSaveable { mutableStateOf("Project Idea") }
    var difficulty by rememberSaveable { mutableStateOf("Intermediate") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedNavy,
        title = {
            Text(BiText("New Innovation Idea", "కొత్త ఆవిష్కరణ ఆలోచన").get(language))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(BiText("Project Title", "ప్రాజెక్ట్ శీర్షిక").get(language)) },
                    singleLine = true,
                    modifier = Modifier.testTag("new_exp_title")
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text(BiText("What does it solve?", "ఇది ఏ సమస్యను పరిష్కరిస్తుంది?").get(language)) },
                    minLines = 2,
                    modifier = Modifier.testTag("new_exp_summary")
                )
                OutlinedTextField(
                    value = techStack,
                    onValueChange = { techStack = it },
                    label = { Text(BiText("Tech Stack", "టెక్ స్టాక్").get(language)) },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Project Idea", "Experiment").forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Beginner", "Intermediate", "Advanced").forEach { diff ->
                        FilterChip(
                            selected = difficulty == diff,
                            onClick = { difficulty = diff },
                            label = { Text(diff) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, summary, category, difficulty, techStack) },
                enabled = title.trim().length >= 3 && summary.trim().length >= 5,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepObsidian),
                modifier = Modifier.testTag("save_new_exp_button")
            ) {
                Text(BiText("Save (+50 XP)", "సేవ్ చేయండి").get(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(BiText("Cancel", "రద్దు").get(language))
            }
        }
    )
}
