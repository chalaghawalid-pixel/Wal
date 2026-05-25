package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.database.AppDatabase
import com.example.data.database.PlayerRepository
import com.example.ui.game.GameScreen
import com.example.ui.game.GameViewModel
import com.example.ui.game.GameViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // 1. Initialize local persistent Room engine
    val database = AppDatabase.getDatabase(applicationContext)
    val dao = database.playerDao()
    val repository = PlayerRepository(dao)

    // 2. Fetch driving state ViewModel with Repository factory injection
    val gameViewModel = ViewModelProvider(
      this,
      GameViewModelFactory(repository)
    )[GameViewModel::class.java]

    setContent {
      MyApplicationTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
          GameScreen(viewModel = gameViewModel)
        }
      }
    }
  }
}
