package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ChatMessageEntity
import com.example.data.local.JournalEntity
import com.example.data.local.MayaSettings
import com.example.data.local.MemoryEntity
import com.example.data.local.TaskEntity
import com.example.ui.components.HudGlassCard
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.HudStatusPill
import com.example.ui.components.PlaceholderAiNoticeBanner
import com.example.ui.theme.MayaBgVoid
import com.example.ui.theme.MayaCyan
import com.example.ui.theme.MayaNeonGreen
import com.example.ui.theme.MayaOrange
import com.example.ui.theme.MayaPink
import com.example.ui.theme.MayaRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanionScreen(
    settings: MayaSettings,
    chats: List<ChatMessageEntity>,
    journals: List<JournalEntity>,
    tasks: List<TaskEntity>,
    memories: List<MemoryEntity>,
    decryptText: (String) -> String,
    onSendChat: (String) -> Unit,
    onOpenVoiceCall: () -> Unit,
    onSpeakText: (String) -> Unit,
    onSaveJournal: (String, String) -> Unit,
    onAddTask: (String, String, String) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onAddMemory: (String, String, String) -> Unit,
    onDeleteMemory: (Long) -> Unit,
    onShareMilestoneCard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Chat", "Diary", "Tasks", "Memory")

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MayaBgVoid.copy(alpha = 0.85f),
            contentColor = MayaCyan
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("companion_tab_${title.lowercase()}")
                )
            }
        }

        when (selectedTab) {
            0 -> ChatTab(
                chats = chats,
                decryptText = decryptText,
                onSendChat = onSendChat,
                onOpenVoiceCall = onOpenVoiceCall,
                onSpeakText = onSpeakText
            )
            1 -> JournalTab(
                journals = journals,
                decryptText = decryptText,
                onSaveJournal = onSaveJournal
            )
            2 -> TasksTab(
                tasks = tasks,
                onAddTask = onAddTask,
                onToggleTask = onToggleTask,
                onDeleteTask = onDeleteTask
            )
            3 -> MemoriesTab(
                settings = settings,
                memories = memories,
                decryptText = decryptText,
                onAddMemory = onAddMemory,
                onDeleteMemory = onDeleteMemory,
                onShareMilestoneCard = onShareMilestoneCard
            )
        }
    }
}

@Composable
private fun ChatTab(
    chats: List<ChatMessageEntity>,
    decryptText: (String) -> String,
    onSendChat: (String) -> Unit,
    onOpenVoiceCall: () -> Unit,
    onSpeakText: (String) -> Unit
) {
    var messageInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                PlaceholderAiNoticeBanner()
            }
            items(chats, key = { it.id }) { msg ->
                val isMaya = msg.sender == "MAYA"
                val accent = if (isMaya) MayaPink else MayaCyan
                HudGlassCard(accentColor = accent, contentPadding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isMaya) "MAYA (${msg.nicknameUsed})" else "YOU",
                                style = MaterialTheme.typography.labelLarge,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                            if (msg.isPlaceholderResponse) {
                                HudStatusPill(label = "SAMPLE AI", accentColor = MayaOrange, pulsing = false)
                            }
                        }
                        if (isMaya) {
                            IconButton(
                                onClick = { onSpeakText(decryptText(msg.encryptedText)) }
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Speak Maya message",
                                    tint = MayaNeonGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = decryptText(msg.encryptedText),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        HudGlassCard(
            accentColor = MayaCyan,
            cornerRadius = 14.dp,
            contentPadding = 10.dp,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 92.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onOpenVoiceCall,
                    modifier = Modifier.testTag("chat_voice_btn")
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Voice mode", tint = MayaNeonGreen)
                }
                OutlinedTextField(
                    value = messageInput,
                    onValueChange = { messageInput = it },
                    placeholder = { Text("Talk to Maya in Bangla, Hindi, or English...") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input")
                )
                IconButton(
                    onClick = {
                        onSendChat(messageInput)
                        messageInput = ""
                    },
                    modifier = Modifier.testTag("chat_send_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = MayaCyan)
                }
            }
        }
    }
}

@Composable
private fun JournalTab(
    journals: List<JournalEntity>,
    decryptText: (String) -> String,
    onSaveJournal: (String, String) -> Unit
) {
    var entryText by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf("Calm") }
    val moods = listOf("Happy", "Calm", "Stressed", "Sad")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HudGlassCard(accentColor = MayaPink) {
                HudSectionHeader(
                    title = "Encrypted Personal Diary",
                    subtitle = "Maya reads locally and replies empathetically in Bangla/Hindi",
                    accentColor = MayaPink
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    moods.forEach { mood ->
                        FilterChip(
                            selected = selectedMood == mood,
                            onClick = { selectedMood = mood },
                            label = { Text(mood) }
                        )
                    }
                }
                OutlinedTextField(
                    value = entryText,
                    onValueChange = { entryText = it },
                    label = { Text("Write your thoughts...") },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("journal_input")
                )
                Button(
                    onClick = {
                        onSaveJournal(entryText, selectedMood)
                        entryText = ""
                    },
                    enabled = entryText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = MayaPink, contentColor = MayaBgVoid),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("journal_save_btn")
                ) {
                    Text("Encrypt & Share with Maya")
                }
            }
        }

        items(journals, key = { it.id }) { j ->
            HudGlassCard(accentColor = MayaCyan) {
                HudStatusPill(label = "MOOD: ${j.detectedMood}", accentColor = MayaPink, pulsing = false)
                Text(
                    text = decryptText(j.encryptedEntry),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "MAYA: ${decryptText(j.encryptedMayaReply)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MayaCyan
                )
            }
        }
    }
}

@Composable
private fun TasksTab(
    tasks: List<TaskEntity>,
    onAddTask: (String, String, String) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var due by remember { mutableStateOf("Today") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HudGlassCard(accentColor = MayaOrange) {
                HudSectionHeader(title = "Tasks & Reminders", accentColor = MayaOrange)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task or reminder title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = due,
                        onValueChange = { due = it },
                        label = { Text("Schedule") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onAddTask(title, due, "Personal")
                            title = ""
                        },
                        enabled = title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = MayaOrange, contentColor = MayaBgVoid)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add")
                    }
                }
            }
        }

        items(tasks, key = { it.id }) { task ->
            HudGlassCard(accentColor = if (task.isCompleted) MayaNeonGreen else MayaCyan, contentPadding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = task.isCompleted,
                        onCheckedChange = { onToggleTask(task) }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${task.category} • ${task.dueLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDeleteTask(task.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete task", tint = MayaRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoriesTab(
    settings: MayaSettings,
    memories: List<MemoryEntity>,
    decryptText: (String) -> String,
    onAddMemory: (String, String, String) -> Unit,
    onDeleteMemory: (Long) -> Unit,
    onShareMilestoneCard: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("SPECIAL_DAY") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Shareable Milestone Card
        item {
            HudGlassCard(accentColor = MayaPink) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${settings.daysWithMaya} DAYS WITH MAYA AI",
                            style = MaterialTheme.typography.titleLarge,
                            color = MayaPink,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Friendship Level ${settings.friendshipLevel} • ${settings.dailyStreak}-Day Streak • Created by DAVIL-AKASH",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            onShareMilestoneCard(
                                "${settings.daysWithMaya} Days with MAYA AI | Bond Lv ${settings.friendshipLevel} | Streak ${settings.dailyStreak}d — Created by DAVIL-AKASH"
                            )
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Copy shareable status card", tint = MayaCyan)
                    }
                }
            }
        }

        item {
            HudGlassCard(accentColor = MayaCyan) {
                HudSectionHeader(
                    title = "Add Encrypted Memory / Special Day",
                    accentColor = MayaCyan
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("SPECIAL_DAY", "FACT", "PREFERENCE").forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.replace("_", " ")) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (e.g. Birthday, Goal)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Encrypted Memory Details") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onAddMemory(category, title, content)
                        title = ""
                        content = ""
                    },
                    enabled = title.isNotBlank() && content.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = MayaCyan, contentColor = MayaBgVoid),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save to AES-256 Vault")
                }
            }
        }

        items(memories, key = { it.id }) { mem ->
            HudGlassCard(accentColor = MayaNeonGreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = MayaPink, modifier = Modifier.size(16.dp))
                        Text(mem.title, style = MaterialTheme.typography.titleMedium, color = MayaCyan)
                    }
                    IconButton(onClick = { onDeleteMemory(mem.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete memory", tint = MayaRed)
                    }
                }
                Text(
                    text = decryptText(mem.encryptedContent),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
