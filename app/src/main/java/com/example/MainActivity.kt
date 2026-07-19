package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.BmsViewModel
import com.example.ui.MainAppContainer
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: BmsViewModel = viewModel()
      val systemInDark = isSystemInDarkTheme()
      val forcedDarkTheme by viewModel.forcedDarkTheme.collectAsState()
      val isDark = forcedDarkTheme ?: systemInDark

      MyApplicationTheme(darkTheme = isDark, dynamicColor = false) {
        Surface(
          modifier = Modifier.fillMaxSize()
        ) {
          MainAppContainer(viewModel = viewModel)
        }
      }
    }
  }
}
