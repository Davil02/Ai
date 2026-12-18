package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.security.CryptoVault
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(
    entities = [
        MemoryEntity::class,
        ChatMessageEntity::class,
        JournalEntity::class,
        HabitEntity::class,
        TaskEntity::class,
        HealthMetricEntity::class,
        MedicineEntity::class,
        EarningEntryEntity::class,
        ThreatLogEntity::class,
        RoutineBlockEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MayaDatabase : RoomDatabase() {
    abstract fun memoryDao(): MemoryDao
    abstract fun chatDao(): ChatDao
    abstract fun journalDao(): JournalDao
    abstract fun habitDao(): HabitDao
    abstract fun taskDao(): TaskDao
    abstract fun healthDao(): HealthDao
    abstract fun earningDao(): EarningDao
    abstract fun threatDao(): ThreatDao
    abstract fun routineDao(): RoutineDao

    suspend fun wipeAllData() = withContext(Dispatchers.IO) {
        memoryDao().clearAll()
        chatDao().clearAll()
        journalDao().clearAll()
        habitDao().clearAll()
        taskDao().clearAll()
        healthDao().clearMetrics()
        healthDao().clearMedicines()
        earningDao().clearAll()
        threatDao().clearAll()
        routineDao().clearAll()
        CryptoVault.shredKeystoreKey()
    }

    companion object {
        @Volatile
        private var INSTANCE: MayaDatabase? = null

        fun getInstance(context: Context): MayaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MayaDatabase::class.java,
                    "maya_ai_vault.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
