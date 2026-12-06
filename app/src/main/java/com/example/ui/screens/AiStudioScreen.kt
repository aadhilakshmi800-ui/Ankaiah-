package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AiInteractionEntity
import com.example.model.AiToolType
import com.example.model.AppLanguage
import com.example.model.BiText
import com.example.ui.AiRunState
import com.example.ui.components.FirebaseAiNoticeBanner
import com.example.ui.components.FuturisticCard
import com.example.ui.components.NeonBadge
import com.example.ui.theme.BorderGlow
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple

@Composable
fun AiStudioScreen(
    language: AppLanguage,
    subTab: Int,
    onSubTabChange: (Int) -> Unit,
    chatMessages: List<AiInteractionEntity>,
    chatSending: Boolean,
    chatError: String?,
    onSendChat: (String) -> Unit,
    onClearChat: () -> Unit,
    selectedTool: AiToolType,
    onSelectTool: (AiToolType) -> Unit,
    aiToolRunState: AiRunState,
    recentToolOutputs: List<AiInteractionEntity>,
    onRunTool: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
        ) {
            listOf(
                BiText("AI Assistant", "AI అసిస్టెంట్"),
                BiText("AI Tools Hub", "AI టూల్స్ హబ్")
            ).forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = subTab == idx,
                    onClick = { onSubTabChange(idx) },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = NeonCyan.copy(alpha = 0.2f),
                        activeContentColor = NeonCyan,
                        inactiveContainerColor = ElevatedNavy,
                        inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag(if (idx == 0) "subtab_ai_assistant" else "subtab_ai_tools")
                ) {
                    Text(label.get(language), style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        FirebaseAiNoticeBanner(
            language = language,
            modifier = Modifier.widthIn(max = 720.dp)
        )

        Spacer(Modifier.height(10.dp))

        if (subTab == 0) {
            AiAssistantContent(
                language = language,
                messages = chatMessages,
                sending = chatSending,
                error = chatError,
                onSend = onSendChat,
                onClear = onClearChat,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 720.dp)
            )
        } else {
            AiToolsHubContent(
                language = language,
                selectedTool = selectedTool,
                onSelectTool = onSelectTool,
                runState = aiToolRunState,
                recentOutputs = recentToolOutputs,
                onRunTool = onRunTool,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 720.dp)
            )
        }
    }
}

@Composable
private fun AiAssistantContent(
    language: AppLanguage,
    messages: List<AiInteractionEntity>,
    sending: Boolean,
    error: String?,
    onSend: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    var input by rememberSaveable { mutableStateOf("") }
    val quickPrompts = if (language == AppLanguage.TE) {
        listOf(
            "న్యూరల్ నెట్‌వర్క్ ఎలా పనిచేస్తుంది?",
            "పైథాన్‌లో AI ప్రారంభించడం ఎలా?",
            "మెషిన్ లెర్నింగ్ అంటే ఏమిటి?"
        )
    } else {
        listOf(
            "Explain Neural Networks simply",
            "How do Transformers use Attention?",
            "Python AI starter roadmap"
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NeonBadge(
                text = BiText("Bilingual EN · తెలుగు", "ద్విభాషా EN · తెలుగు").get(language),
                accent = NeonPurple,
                icon = Icons.Default.Psychology
            )
            if (messages.isNotEmpty()) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier.testTag("clear_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Clear chat",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quickPrompts) { prompt ->
                Surface(
                    onClick = { onSend(prompt) },
                    shape = RoundedCornerShape(50),
                    color = ElevatedNavy,
                    border = BorderStroke(1.dp, BorderGlow)
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCyan,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    FuturisticCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = NeonCyan)
                            Text(
                                text = BiText(
                                    "Ask anything about AI, Python, Deep Learning, or tech concepts in English or Telugu.",
                                    "AI, పైథాన్, డీప్ లెర్నింగ్ లేదా సాంకేతిక అంశాల గురించి తెలుగు లేదా ఇంగ్లీష్‌లో అడగండి."
                                ).get(language),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    val isUser = msg.role == "USER"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isUser) NeonCyan.copy(alpha = 0.16f) else ElevatedNavy,
                            border = BorderStroke(
                                1.dp,
                                if (isUser) NeonCyan.copy(alpha = 0.6f) else NeonPurple.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.widthIn(max = 320.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (!isUser) {
                                    Text(
                                        text = if (msg.isSamplePreview) "NextGen AI · Sample Preview" else "NextGen AI",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonPurple
                                    )
                                    Spacer(Modifier.height(4.dp))
                                }
                                Text(
                                    text = msg.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
            if (sending) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = NeonCyan)
                        Text(
                            text = BiText("Generating sample preview...", "నమూనా సమాధానం తయారవుతోంది...").get(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonCyan
                        )
                    }
                }
            }
        }

        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = {
                    Text(
                        BiText("Ask in English or Telugu...", "తెలుగు లేదా ఇంగ్లీష్‌లో అడగండి...").get(language)
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = BorderGlow,
                    focusedContainerColor = ElevatedNavy,
                    unfocusedContainerColor = ElevatedNavy
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field")
            )
            Button(
                onClick = {
                    val toSend = input
                    input = ""
                    onSend(toSend)
                },
                enabled = !sending && input.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepObsidian),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("chat_send_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
            }
        }
    }
}

@Composable
private fun AiToolsHubContent(
    language: AppLanguage,
    selectedTool: AiToolType,
    onSelectTool: (AiToolType) -> Unit,
    runState: AiRunState,
    recentOutputs: List<AiInteractionEntity>,
    onRunTool: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var toolPrompt by rememberSaveable(selectedTool) { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AiToolType.entries) { tool ->
                    val icon = when (tool) {
                        AiToolType.TEXT_GENERATOR -> Icons.Default.TextFields
                        AiToolType.CODE_ASSISTANT -> Icons.Default.Code
                        AiToolType.IMAGE_GENERATOR -> Icons.Default.Brush
                        AiToolType.STUDY_ASSISTANT -> Icons.Default.MenuBook
                        AiToolType.CONTENT_CREATOR -> Icons.Default.Create
                    }
                    FilterChip(
                        selected = tool == selectedTool,
                        onClick = { onSelectTool(tool) },
                        label = { Text(tool.title.get(language)) },
                        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonPurple.copy(alpha = 0.22f),
                            selectedLabelColor = NeonCyan
                        ),
                        modifier = Modifier.testTag("tool_chip_${tool.name.lowercase()}")
                    )
                }
            }
        }

        item {
            FuturisticCard(borderColor = NeonPurple.copy(alpha = 0.7f)) {
                Text(
                    text = selectedTool.title.get(language),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = selectedTool.subtitle.get(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = toolPrompt,
                    onValueChange = { toolPrompt = it },
                    placeholder = { Text(selectedTool.hint.get(language)) },
                    minLines = 3,
                    maxLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = BorderGlow,
                        focusedContainerColor = DeepObsidian,
                        unfocusedContainerColor = DeepObsidian
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tool_prompt_input")
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onRunTool(toolPrompt) },
                    enabled = runState !is AiRunState.Loading && toolPrompt.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("run_tool_button")
                ) {
                    if (runState is AiRunState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(8.dp))
                        Text(BiText("Generate Sample Output", "నమూనా ఫలితం పొందండి").get(language))
                    }
                }
            }
        }

        item {
            AnimatedVisibility(visible = runState is AiRunState.Result || runState is AiRunState.Error) {
                when (runState) {
                    is AiRunState.Result -> {
                        FuturisticCard(borderColor = NeonCyan) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NeonBadge(
                                    text = BiText("SAMPLE PREVIEW", "నమూనా ప్రివ్యూ").get(language),
                                    accent = NeonCyan
                                )
                                IconButton(
                                    onClick = { clipboard.setText(AnnotatedString(runState.output)) },
                                    modifier = Modifier.testTag("copy_tool_output")
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy output", tint = NeonCyan)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = runState.output,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    is AiRunState.Error -> {
                        FuturisticCard(borderColor = MaterialTheme.colorScheme.error) {
                            Text(text = runState.message, color = MaterialTheme.colorScheme.error)
                        }
                    }

                    else -> Unit
                }
            }
        }

        if (recentOutputs.isNotEmpty()) {
            item {
                Text(
                    text = BiText("Saved Tool History", "సేవ్ చేసిన టూల్ చరిత్ర").get(language),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(recentOutputs.take(5), key = { it.id }) { item ->
                FuturisticCard {
                    Text(
                        text = item.prompt,
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.content,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 4
                    )
                }
            }
        }
    }
}
