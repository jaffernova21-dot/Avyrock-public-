package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.repository.AppRepository
import com.example.ui.navigation.AppNavigation
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodels.MainViewModel
import com.example.viewmodels.MainViewModelFactory

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    val db = Room.databaseBuilder(
        applicationContext,
        AppDatabase::class.java, "avyrock-db"
    ).build()
    
    val repository = AppRepository(
        habitDao = db.habitDao(),
        hydrationDao = db.hydrationDao(),
        savingsDao = db.savingsDao(),
        apiKey = BuildConfig.GEMINI_API_KEY
    )
    
    val viewModel: MainViewModel by viewModels { MainViewModelFactory(repository) }

    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            AppNavigation(viewModel)
        }
      }
    }
  }
}

