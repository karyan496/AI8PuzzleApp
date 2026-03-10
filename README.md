# 🧩 AI 8-Puzzle

An Android sliding puzzle game with a built-in AI assistant powered by a **full A\* search algorithm**. Slide the numbered tiles into the correct order — or let the AI compute the optimal solution and guide you there step by step.

![Android](https://img.shields.io/badge/Platform-Android-green?logo=android)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple?logo=kotlin)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-blue?logo=jetpack-compose)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-orange)

---

## 📱 Features

- **Three difficulty levels** — Easy (~10 moves), Medium (~50 moves), Hard (~150 moves)
- **AI Assist mode** — runs full A\* search to compute the globally optimal solution, then highlights the next best move at every step
- **Swipe gestures** — swipe any tile or the blank space to move
- **Live stats** — move counter and timer update as you play
- **Solved overlay** — shows your final move count and time when you complete the puzzle
- **Deviation recovery** — if you go off the optimal path, the AI instantly recomputes a new optimal plan from your current position

---

## 🤖 How the AI Works

The AI runs a **complete A\* search** from the current board state every time AI Assist is activated or the player deviates from the plan.

```
f(n) = g(n) + h(n)
```

| Term | Meaning |
|------|---------|
| `g(n)` | Number of moves made so far |
| `h(n)` | Manhattan distance — sum of how far each tile is from its goal position |
| `f(n)` | Total estimated cost — lower is better |

**How it works step by step:**

1. When you tap **AI: ON**, the solver runs on a background thread using a priority queue and a visited-state map
2. It explores the full search space and finds the **globally optimal** move sequence
3. The first move in that sequence is highlighted **green** on the board
4. Other valid moves are shown in **orange** with their f/g/h scores for comparison
5. As you follow the plan, the AI advances one step at a time — no recomputation needed
6. If you make a move that deviates from the plan, the AI automatically recomputes from your new position and shows "🤖 AI thinking..." while it recalculates

This guarantees the AI always shows the **fewest possible moves** to the solution, not just a locally good guess.

**Goal state:**
```
1  2  3
4  5  6
7  8  [ ]
```

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose |
| Architecture | MVVM |
| Build | Gradle (Groovy DSL) |
| Min SDK | 24 (Android 7.0) |
| Target SDK | 35 (Android 15) |

---

## 📂 Project Structure

```
app/src/main/java/com/example/ai8puzzle/
├── MainActivity.kt
├── model/
│   ├── Move.kt              # Enum: UP, DOWN, LEFT, RIGHT
│   └── HintResult.kt        # Data class holding move + g/h/f scores
├── engine/
│   ├── PuzzleState.kt       # Immutable board state
│   ├── MoveGenerator.kt     # Valid move generation
│   ├── Heuristic.kt         # Manhattan distance calculation
│   ├── AStarSolver.kt       # Full A* solver — returns optimal move sequence
│   ├── AStarEvaluator.kt    # Per-move f/g/h scoring for UI display
│   └── PuzzleEngine.kt      # Public API for all engine operations
├── utils/
│   ├── PuzzleGenerator.kt   # Solvable board generation by difficulty
│   ├── SolvabilityChecker.kt# Inversion count check
│   └── TimerManager.kt      # Coroutine-based game timer
├── viewmodel/
│   └── GameViewModel.kt     # Game state + business logic (MVVM)
└── ui/
    ├── screens/
    │   ├── WelcomeScreen.kt # Difficulty selection screen
    │   └── GameScreen.kt    # Main game screen
    ├── components/
    │   ├── PuzzleGrid.kt    # 3×3 grid with single gesture detector
    │   ├── PuzzleTile.kt    # Individual tile rendering
    │   └── ControlPanel.kt  # Shuffle / AI Assist / Reset buttons
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

---

## 🚀 Getting Started

### Prerequisites

- Android Studio Hedgehog or later
- JDK 11+
- Android device or emulator running API 24+

### Build & Run

1. Clone the repository:
   ```bash
   git clone https://github.com/YOUR_USERNAME/AI8PuzzleApp.git
   ```
2. Open the project in **Android Studio**
3. Let Gradle sync finish
4. Press **▶ Run** to build and launch on your device or emulator

---

## 🎮 How to Play

1. Select a difficulty on the welcome screen and tap **Start Game**
2. Swipe any numbered tile toward the blank space to move it
3. You can also swipe the blank space itself in the direction you want it to move
4. Toggle **AI: ON** to activate the assistant
   - 🟢 **Green tile** = optimal next move (from the A\* plan)
   - 🟠 **Orange tile** = other valid moves (shown with their scores)
   - `🤖 AI thinking...` = solver is computing in the background
5. Arrange the tiles to match the goal state to win

---

## 📦 Dependencies

```groovy
implementation platform('androidx.compose:compose-bom:2024.12.01')
implementation 'androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7'
implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1'
```

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).