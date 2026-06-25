package com.example.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Habit
import com.example.data.network.QuoteResponse
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val repository: AppRepository) : ViewModel() {

    val habits: StateFlow<List<Habit>> = repository.allHabits.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val todayHydration: StateFlow<Int?> = repository.getTodayHydration().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val savingsLogs = repository.allSavingsLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _quote = MutableStateFlow<QuoteResponse?>(null)
    val quote = _quote.asStateFlow()

    private val _coachAdvice = MutableStateFlow<String>("")
    val coachAdvice = _coachAdvice.asStateFlow()
    
    private val _isCoachLoading = MutableStateFlow(false)
    val isCoachLoading = _isCoachLoading.asStateFlow()

    init {
        fetchQuote()
    }

    fun fetchQuote() {
        viewModelScope.launch {
            _quote.value = repository.getRandomQuote()
        }
    }

    fun addHabit(title: String, target: Int) {
        viewModelScope.launch {
            repository.insertHabit(Habit(title = title, iconName = "star", dailyTarget = target))
        }
    }

    fun deleteHabit(id: Int) {
        viewModelScope.launch {
            repository.deleteHabit(id)
        }
    }
    
    fun incrementHabit(habit: Habit) {
        viewModelScope.launch {
            val newProgress = habit.progress + 1
            repository.updateHabit(habit.copy(progress = newProgress))
        }
    }
    
    fun decrementHabit(habit: Habit) {
        viewModelScope.launch {
            if (habit.progress > 0) {
                repository.updateHabit(habit.copy(progress = habit.progress - 1))
            }
        }
    }

    fun addHydration(amount: Int) {
        viewModelScope.launch {
            repository.addHydration(amount)
        }
    }
    
    fun resetHydration() {
        viewModelScope.launch {
            repository.resetHydration()
        }
    }

    fun addSavings(amount: Double, isDeposit: Boolean, category: String) {
        viewModelScope.launch {
            repository.addSavings(amount, isDeposit, category)
        }
    }

    fun generateCoachAdvice(weight: Int, workoutMin: Int, temp: Int, sleepHours: Int) {
        viewModelScope.launch {
            _isCoachLoading.value = true
            val currentHydration = todayHydration.value ?: 0
            val prompt = """
                User Profile:
                Weight: ${"$"}{weight}kg
                Workout today: ${"$"}{workoutMin} minutes
                Temperature: ${"$"}{temp}°C
                Sleep: ${"$"}{sleepHours} hours
                Current Hydration: ${"$"}{currentHydration}ml
                
                Please give me personalized hydration and wellness advice for today.
            """.trimIndent()
            
            _coachAdvice.value = repository.generateCoachAdvice(prompt)
            _isCoachLoading.value = false
        }
    }
}

class MainViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
