package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.data.model.Habit
import com.example.data.model.HydrationLog
import com.example.data.model.SavingsLog

@Database(
    entities = [Habit::class, HydrationLog::class, SavingsLog::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun hydrationDao(): HydrationDao
    abstract fun savingsDao(): SavingsDao
}
