package com.example.ai8puzzle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.example.ai8puzzle.ui.screens.GameScreen
import com.example.ai8puzzle.ui.screens.WelcomeScreen
import com.example.ai8puzzle.ui.theme.AI8PuzzleTheme
import com.example.ai8puzzle.viewmodel.Difficulty

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AI8PuzzleTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Welcome) }

    when (val screen = currentScreen) {
        is Screen.Welcome -> {
            WelcomeScreen(
                onDifficultySelected = { difficulty ->
                    currentScreen = Screen.Game(difficulty)
                }
            )
        }
        is Screen.Game -> {
            GameScreen(
                difficulty = screen.difficulty,
                onBackToMenu = {
                    currentScreen = Screen.Welcome
                }
            )
        }
    }
}

sealed class Screen {
    object Welcome : Screen()
    data class Game(val difficulty: Difficulty) : Screen()
}
