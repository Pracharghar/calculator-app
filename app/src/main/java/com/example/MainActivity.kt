package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calculator.CalculatorViewModel
import com.example.ui.CalculatorScreen
import com.example.ui.SplashScreen
import com.example.ui.theme.CalculatorTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: CalculatorViewModel = viewModel()
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      val systemDark = isSystemInDarkTheme()
      val isDark = state.darkThemeOverride ?: systemDark
      var showSplash by rememberSaveable { mutableStateOf(true) }
      val useLightBarIcons = showSplash || isDark

      LaunchedEffect(useLightBarIcons) {
        enableEdgeToEdge(
          statusBarStyle = if (useLightBarIcons) {
            SystemBarStyle.dark(Color.TRANSPARENT)
          } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
          },
          navigationBarStyle = if (useLightBarIcons) {
            SystemBarStyle.dark(Color.TRANSPARENT)
          } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
          },
        )
      }

      CalculatorTheme(darkTheme = isDark) {
        AnimatedContent(
          targetState = showSplash,
          transitionSpec = {
            (fadeIn(tween(durationMillis = 500, easing = FastOutSlowInEasing)) +
              scaleIn(
                initialScale = 0.98f,
                animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
              ))
              .togetherWith(fadeOut(tween(durationMillis = 400, easing = FastOutSlowInEasing)))
          },
          label = "splashToCalculator",
        ) { isSplashVisible ->
          if (isSplashVisible) {
            SplashScreen(
              onSplashFinished = { showSplash = false },
            )
          } else {
            CalculatorScreen(
              viewModel = viewModel,
              isDarkTheme = isDark,
            )
          }
        }
      }
    }
  }
}
