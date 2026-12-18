package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoryDao {
    @Query("SELECT * FROM memories ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<MemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MemoryEntity)

    @Query("DELETE FROM memories WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM memories")
    suspend fun clearAll()
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun observeAll(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ChatMessageEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun clearAll()
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journals ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<JournalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: JournalEntity)

    @Query("DELETE FROM journals")
    suspend fun clearAll()
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits ORDER BY id ASC")
    fun observeAll(): Flow<List<HabitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: HabitEntity)

    @Update
    suspend fun update(entity: HabitEntity)

    @Query("DELETE FROM habits")
    suspend fun clearAll()
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, createdAt DESC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TaskEntity)

    @Update
    suspend fun update(entity: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM tasks")
    suspend fun clearAll()
}

@Dao
interface HealthDao {
    @Query("SELECT * FROM health_metrics ORDER BY loggedAt DESC")
    fun observeMetrics(): Flow<List<HealthMetricEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetric(entity: HealthMetricEntity)

    @Query("SELECT * FROM medicines ORDER BY id ASC")
    fun observeMedicines(): Flow<List<MedicineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(entity: MedicineEntity)

    @Update
    suspend fun updateMedicine(entity: MedicineEntity)

    @Query("DELETE FROM health_metrics")
    suspend fun clearMetrics()

    @Query("DELETE FROM medicines")
    suspend fun clearMedicines()
}

@Dao
interface EarningDao {
    @Query("SELECT * FROM earning_entries ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<EarningEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: EarningEntryEntity)

    @Update
    suspend fun update(entity: EarningEntryEntity)

    @Query("DELETE FROM earning_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM earning_entries")
    suspend fun clearAll()
}

@Dao
interface ThreatDao {
    @Query("SELECT * FROM threat_logs ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<ThreatLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ThreatLogEntity)

    @Query("DELETE FROM threat_logs")
    suspend fun clearAll()
}

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routine_blocks ORDER BY startHour ASC, startMinute ASC")
    fun observeAll(): Flow<List<RoutineBlockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: RoutineBlockEntity)

    @Update
    suspend fun update(entity: RoutineBlockEntity)

    @Query("DELETE FROM routine_blocks")
    suspend fun clearAll()
}
