# HabitFlow 🚀 - Offline-First Task & Habit Tracker

HabitFlow is a modern, portfolio-ready Android application built with **Jetpack Compose**, **Material 3**, **Room Database with KSP**, and **Kotlin Coroutines / Flow**. It empowers users to manage daily recurring habits and one-time tasks seamlessly in an offline-first environment with zero network overhead.

---

## 📱 Features

- **Tasks & Habits Management**: Distinguishes between one-time Tasks and daily recurring Habits with full CRUD capabilities.
- **Habit Streak Tracking**: Automatically calculates current active streaks, longest streaks, and handles missed day resets gracefully.
- **Interactive Dashboard & Weekly Analytics**: Displays completion rate (%), total items, completed today, current best active streak, and a custom **Compose Canvas** 7-day progress bar chart.
- **Filtering & Real-time Search**: Instant search by title/description and multi-dimensional filter chips (All / Active / Completed & All / Tasks / Habits).
- **Undoable Deletion**: Built-in Snackbar with action undo for safety against accidental deletions.
- **Offline-First Persistence**: Room Flow reactivity ensures instant UI updates and complete offline data persistence.
- **Robust Input Validation**: Real-time form validation with clear field-level error messages.
- **Material 3 Light & Dark Theme**: Supports system adaptive light and dark color schemes.

---

## 🛠 Tech Stack & Architecture

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material 3
- **Local Database**: Room Database (with Kotlin Symbol Processing - **KSP**)
- **Architecture**: MVVM (Model-View-ViewModel) + Repository Pattern + Unidirectional Data Flow (UDF)
- **State Management**: `StateFlow` & single immutable `UiState` per screen
- **Navigation**: Navigation Compose (`androidx.navigation:navigation-compose`)
- **Dependency Injection**: AppContainer / Constructor DI
- **Min SDK**: 26 (Android 8.0+)
- **Target / Compile SDK**: 37

---

## 🏗 Architecture Diagram

```mermaid
graph TD
    subgraph UI Layer
        A[HomeScreen / AddEditScreen / DashboardScreen] -->|User Events| B[ViewModels]
        B -->|Exposes StateFlow UiState| A
    end

    subgraph Domain Layer
        B -->|Uses| C[HabitStreakCalculator / FormValidator]
        B -->|Queries / Mutates| D[HabitRepository]
    end

    subgraph Data Layer
        D -->|HabitRepositoryImpl| E[HabitTaskDao]
        E -->|Room Flow / Coroutines| F[(Room Database)]
    end
```

---

## 📁 Project Structure

```
com.example.habitflow
├── HabitApplication.kt
├── MainActivity.kt
├── data
│   ├── dao
│   │   └── HabitTaskDao.kt
│   ├── database
│   │   └── HabitDatabase.kt
│   ├── entity
│   │   └── HabitTaskEntity.kt
│   ├── repository
│   │   ├── HabitRepository.kt
│   │   └── HabitRepositoryImpl.kt
│   └── typeconverter
│       └── Converters.kt
├── di
│   ├── AppContainer.kt
│   └── ViewModelFactory.kt
├── domain
│   ├── model
│   │   ├── FilterStatus.kt
│   │   ├── FilterType.kt
│   │   ├── HabitStreak.kt
│   │   ├── HabitTask.kt
│   │   └── ItemType.kt
│   └── util
│       ├── FormValidator.kt
│       └── HabitStreakCalculator.kt
└── ui
    ├── components
    │   ├── FilterChipsRow.kt
    │   ├── HabitTaskItem.kt
    │   ├── SearchBar.kt
    │   ├── StatsCard.kt
    │   └── WeeklyProgressChart.kt
    ├── navigation
    │   ├── NavGraph.kt
    │   └── Screen.kt
    ├── screens
    │   ├── addedit
    │   │   ├── AddEditScreen.kt
    │   │   ├── AddEditUiState.kt
    │   │   └── AddEditViewModel.kt
    │   ├── dashboard
    │   │   ├── DashboardScreen.kt
    │   │   ├── DashboardUiState.kt
    │   │   └── DashboardViewModel.kt
    │   └── home
    │       ├── HomeScreen.kt
    │       ├── HomeUiState.kt
    │       └── HomeViewModel.kt
    └── theme
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

---

## 🧪 Testing

The project includes automated unit and instrumented tests:

- **Unit Tests (`app/src/test/java/com/example/habitflow`)**:
  - `HabitStreakCalculatorTest`: Verifies current streak counting, longest streak calculations, streak resets on missed days, and 7-day analytics.
  - `HomeViewModelTest`: Tests UI state emissions, real-time search, filter chips logic, and delete-undo functionality using `kotlinx-coroutines-test`.
- **Instrumented DAO Test (`app/src/androidTest/java/com/example/habitflow`)**:
  - `HabitTaskDaoTest`: Verifies Room database CRUD operations, Flow reactivity, and entity mapping in an in-memory SQLite database.

### Running Tests

```bash
# Run Unit Tests
./gradlew testDebugUnitTest

# Run Instrumented Room DAO Tests
./gradlew connectedAndroidTest
```

---

## 🚀 Setup & Build Instructions

1. **Clone the repository**:
   ```bash
   git clone https://github.com/your-username/HabitFlow.git
   cd HabitFlow
   ```
2. **Open in Android Studio**:
   - Open Android Studio (Ladybug / Jellyfish or newer).
   - Allow Gradle Sync to complete automatically.
3. **Run the App**:
   - Select the `app` configuration and press **Run (Shift + F10)** on an emulator or connected device running Android 8.0+ (API Level 26+).

---

## 📸 Screenshots

| Home Screen | Add/Edit Screen | Dashboard & Analytics |
|:---:|:---:|:---:|
| *(Screenshot Placeholder)* | *(Screenshot Placeholder)* | *(Screenshot Placeholder)* |

---

## 🔮 Future Improvements

- [ ] Daily Push Notification reminders for uncompleted habits.
- [ ] Export / Import backup data to JSON.
- [ ] Category tags & color coding for habits.
- [ ] Home Screen Widgets using Jetpack Glance.
