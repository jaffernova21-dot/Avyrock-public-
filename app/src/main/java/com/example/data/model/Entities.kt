package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val iconName: String,
    val dailyTarget: Int,
    val progress: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0
)

@Entity(tableName = "hydration_logs")
data class HydrationLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amountMl: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "savings_logs")
data class SavingsLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    val isDeposit: Boolean,
    val category: String,
    val timestamp: Long = System.currentTimeMillis()
)
