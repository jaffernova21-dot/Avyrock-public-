package com.example.data.repository

import com.example.data.local.HabitDao
import com.example.data.local.HydrationDao
import com.example.data.local.SavingsDao
import com.example.data.model.Habit
import com.example.data.model.HydrationLog
import com.example.data.model.SavingsLog
import com.example.data.network.Content
import com.example.data.network.GenerateContentRequest
import com.example.data.network.NetworkClient
import com.example.data.network.Part
import com.example.data.network.QuoteResponse
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class AppRepository(
    private val habitDao: HabitDao,
    private val hydrationDao: HydrationDao,
    private val savingsDao: SavingsDao,
    private val apiKey: String
) {

    // Habits
    val allHabits: Flow<List<Habit>> = habitDao.getAllHabits()
    suspend fun insertHabit(habit: Habit) = habitDao.insertHabit(habit)
    suspend fun updateHabit(habit: Habit) = habitDao.updateHabit(habit)
    suspend fun deleteHabit(id: Int) = habitDao.deleteHabitById(id)

    // Hydration
    val allHydrationLogs: Flow<List<HydrationLog>> = hydrationDao.getAllLogs()
    
    fun getTodayHydration(): Flow<Int?> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val endOfDay = calendar.timeInMillis
        return hydrationDao.getHydrationForDay(startOfDay, endOfDay)
    }

    suspend fun addHydration(amountMl: Int) {
        hydrationDao.insertLog(HydrationLog(amountMl = amountMl))
    }
    
    suspend fun resetHydration() {
        hydrationDao.clearLogs()
    }

    // Savings
    val allSavingsLogs: Flow<List<SavingsLog>> = savingsDao.getAllLogs()
    suspend fun addSavings(amount: Double, isDeposit: Boolean, category: String) {
        savingsDao.insertLog(SavingsLog(amount = amount, isDeposit = isDeposit, category = category))
    }

    // Network
    suspend fun getRandomQuote(): QuoteResponse? {
        return try {
            NetworkClient.quotesService.getRandomQuote()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun generateCoachAdvice(prompt: String): String {
        return try {
            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                systemInstruction = Content(parts = listOf(Part(text = "You are AVYROCK, a friendly, encouraging AI wellness coach. Provide practical, concise advice based on the user's data.")))
            )
            val response = NetworkClient.geminiService.generateContent(apiKey, request)
            response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "No advice available right now."
        } catch (e: Exception) {
            "Error reaching AI Coach: ${e.message}"
        }
    }
}
