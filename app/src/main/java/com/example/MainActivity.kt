package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.TravelScreen
import com.example.ui.TravelViewModel
import com.example.ui.theme.TravelAppTheme

class MainActivity : ComponentActivity() {
  private val travelViewModel: TravelViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      TravelAppTheme {
        TravelScreen(viewModel = travelViewModel)
      }
    }
  }
}

