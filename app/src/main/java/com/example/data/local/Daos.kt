package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Habit
import com.example.data.model.HydrationLog
import com.example.data.model.SavingsLog
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits")
    fun getAllHabits(): Flow<List<Habit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit)

    @Update
    suspend fun updateHabit(habit: Habit)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabitById(id: Int)
}

@Dao
interface HydrationDao {
    @Query("SELECT * FROM hydration_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<HydrationLog>>
    
    @Query("SELECT SUM(amountMl) FROM hydration_logs WHERE timestamp >= :startOfDay AND timestamp <= :endOfDay")
    fun getHydrationForDay(startOfDay: Long, endOfDay: Long): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: HydrationLog)
    
    @Query("DELETE FROM hydration_logs")
    suspend fun clearLogs()
}

@Dao
interface SavingsDao {
    @Query("SELECT * FROM savings_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<SavingsLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SavingsLog)
}
