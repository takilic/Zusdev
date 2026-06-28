package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.IPTVDatabase
import com.example.data.IPTVRepository
import com.example.ui.IPTVMainScreen
import com.example.ui.IPTVViewModel
import com.example.ui.IPTVViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize Room Database, Repo, and ViewModel Factory
    val database = IPTVDatabase.getDatabase(applicationContext)
    val repository = IPTVRepository(database.iptvDao())
    val factory = IPTVViewModelFactory(application, repository)
    val viewModel = ViewModelProvider(this, factory)[IPTVViewModel::class.java]

    setContent {
      MyApplicationTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = com.example.ui.theme.DarkBg
        ) {
          IPTVMainScreen(viewModel = viewModel)
        }
      }
    }
  }
}
