package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String, // FACT, PREFERENCE, SPECIAL_DAY, SUMMARY
    val title: String,
    val encryptedContent: String,
    val importance: Int = 3,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String, // USER or MAYA
    val encryptedText: String,
    val languageCode: String = "bn", // bn or hi
    val nicknameUsed: String = "Boss",
    val moodTag: String = "WARM",
    val isPlaceholderResponse: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "journals")
data class JournalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val encryptedEntry: String,
    val encryptedMayaReply: String,
    val detectedMood: String,
    val languageCode: String = "bn",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // WATER, SLEEP, EXERCISE, STUDY
    val targetCount: Int,
    val currentCount: Int,
    val unit: String,
    val streakDays: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dueLabel: String,
    val category: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "health_metrics")
data class HealthMetricEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val metricType: String, // BP, SUGAR, WEIGHT, SLEEP, WATER
    val valueText: String,
    val statusFlag: String, // NORMAL, ELEVATED, ALERT
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "medicines")
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val scheduleLabel: String,
    val prescribedByNote: String,
    val dosesTakenToday: Int = 0,
    val lastTakenAt: Long? = null
)

@Entity(tableName = "earning_entries")
data class EarningEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amountBdt: Double,
    val entryType: String, // INCOME, EXPENSE, PENDING_INVOICE
    val channel: String, // bKash, Nagad, Cash, Bank
    val isSettled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "threat_logs")
data class ThreatLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val threatType: String, // URL, APP, TAMPER, NETWORK, PHISHING
    val severity: String, // HIGH, MEDIUM, LOW
    val summary: String,
    val actionTaken: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "routine_blocks")
data class RoutineBlockEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val blockName: String, // Wake, Breakfast, Work/Study, Exercise, Relax, Sleep
    val startHour: Int,
    val startMinute: Int,
    val suggestionBn: String,
    val suggestionHi: String,
    val isEnabled: Boolean = true
)
