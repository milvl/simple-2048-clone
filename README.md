# Simple Android 2048 Game Clone

> Author: Milan Vlachovký

## Contents

- [1. Introduction](#1-introduction)
- [2. Game Description](#2-game-description)
- [3. System Architecture](#3-system-architecture)
- [4. Setup Guide](#4-setup-guide)
- [5. Project Structure](#5-project-structure)
- [6. User Interface Views](#6-user-interface-views)
- [7. Testing](#7-testing)
- [8. Algorithmic and Implementation Details](#8-algorithmic-and-implementation-details)
- [9. Conclusion](#9-conclusion)

## 1. Introduction

The goal of this project was to create a simple clone of the game “2048”. The game was developed as a university project, written in Kotlin, and intended to run on the Android platform. It is designed for comfortable control in line with today's standards for mobile games. The approach is minimalist, as the original "2048" is also very simple and minimalist. The game also includes a leaderboard of top players, making it suitable for group competition. It is intended for all age groups and for anyone who enjoys logic games. The project is named "Simple2048Clone".

## 2. Game Description

The objective is to slide numbered tiles on a 4x4 square grid so that tiles with the same numbers merge, forming a single tile with double the number. The player can move tiles in four directions: up, down, left, and right. With each move, a new tile with a value of 2 or 4 is added at a random empty position on the grid.

### Main Game Rules

- Merging tiles:
  - When two identical numbers touch, they merge into one tile whose value is the sum of both numbers.
  - > Compared to the standard variant of "2048", this game allows merging more than two tiles at once (e.g., a row 2, 2, 2, 2 -> 8 in a single move).
- Generating new tiles:
  - After each valid move, a new tile with a value of 2 or 4 appears at a random empty spot on the board.<br><br><br>
- Game over:
  - The game ends when no move is possible, meaning no two adjacent tiles have the same number and there are no empty cells on the board.
- Victory:
  - The player wins when a tile with the value chosen before the game starts appears on the board. The default value is 2048.
  - The fewer moves the player needs to reach the target value (i.e., the lower the score), the better their placement in the leaderboard.

### Controls

The game is controlled with gestures on a touchscreen. The player can slide tiles in four directions: up, down, left, and right. The game is optimized for mobile touch devices. Other interactions are handled using on-screen buttons, dialog windows, and basic Android navigation elements.

## 3. System Architecture

The Simple2048Clone application follows the MVVM (Model–View–ViewModel) architecture, which is ideal for Android development because it separates UI logic from business logic and facilitates testing. Most of the app was designed using [Jetpack Compose](https://developer.android.com/develop/ui/compose), a modern tool for declarative UI on Android. In the spirit of Jetpack Compose, the app aims to be as simple and readable as possible. Therefore, the app uses only a single Activity; all views are created with Compose objects and displayed based on application state. For an app of this small scope, this approach is sufficient. As a result, the app preserves the last view and game state even after screen rotation or minimizing the app. When the app is closed, the game state is not saved and the app always starts at the main menu. All user settings and scores are stored in a local Room Database component of Android Jetpack, ensuring data persists even after the app is closed.

### Main Architecture Components

#### Model

This layer defines the data structures and classes that represent the game logic and state. It includes classes for the logical representation of the board, tiles, and game state, as well as the logic for manipulating tiles and checking the game rules.

#### View

The app's user interface, created using [Android Jetpack Compose](https://developer.android.com/develop/ui/compose) and [Material3](https://m3.material.io/develop/android/jetpack-compose). The UI displays the main menu, settings, leaderboards, the game grid, scores, and other visual elements.

#### ViewModel

The layer bridging Model and View. The ViewModel contains all business logic needed for the UI and ensures the UI state remains consistent across configuration changes, such as screen rotations. It also processes user input and updates the Model.

### Technologies and Libraries

- [Kotlin](https://kotlinlang.org/)
  - Used for the entire application due to its modern syntax and Android support.
- [Android Jetpack Compose](https://developer.android.com/develop/ui/compose)
  - For building and managing the user interface.
- [Room Database](https://developer.android.com/jetpack/androidx/releases/room)
  - For storing information about scores and game settings.
- [Flow State](https://developer.android.com/codelabs/basic-android-kotlin-compose-viewmodel-and-state)
  - State management of various game elements for reactive UI updates in response to data changes.

### Communication Between Components

- Data Binding
  - Data binding is used between View and ViewModel to synchronize data.
- Event Handling
  - User inputs from the View are sent to the ViewModel, which processes them and updates the Model.
- Observers
  - The View observes LiveData objects in the ViewModel, enabling reactions to data changes without manual UI refreshes.

This architecture provides a robust foundation, simplifies state management, and improves testability of individual components.

### Requirements

#### Hardware Requirements

- Device
  - A smartphone or tablet with a touchscreen.
- Vibration motor
  - The device should have a vibration motor to support haptic feedback during gameplay.

#### Software Requirements

- Operating system
  - Android OS version 8.0 (Oreo) or newer.
- Minimum SDK version
  - Android SDK 26.
- Target SDK version
  - Android SDK 34.
- Kotlin support
  - Kotlin JVM target 1.8.<br><br><br>

#### Libraries

- [Jetpack Compose](https://developer.android.com/develop/ui/compose)
  - For declarative UI; requires Kotlin compiler extension version 1.5.1.
- [Room Database](https://developer.android.com/jetpack/androidx/releases/room)
  - For data storage, version 2.6.1, including support for Kotlin Coroutines.
- [AndroidX Library](https://developer.android.com/jetpack/androidx/releases/lifecycle)
  - Use of AndroidX libraries for modern, stable UI components and lifecycle management.
- [Material Design 3](https://m3.material.io/develop/android/jetpack-compose)
  - Material Design components for a modern look and functionality.

#### Android Permissions

- Permissions
  - The app requires the vibration permission (android.permission.VIBRATE).

## 4. Setup Guide

Simply transfer the executable file `simple2048clone.apk` to the device and install it using the standard Android process for apps from unknown sources (you will likely need to enable developer mode and allow installation from external sources or similar). The app is ready to use and requires no additional configuration.

## 5. Project Structure

The project is organized into several packages:
> The root folder is currently considered `/app/src/main/java/cz/zcu/mvlach/simple2048clone`.

- *ui*
  - Contains all UI components and views.
  - In the spirit of Jetpack Compose, styles and colors used across the app are defined here.
- *state*
  - Definitions and management of application state for individual views and logical parts of the app.
- *viewmodel*
  - The ViewModel definition for the entire game.
- *game/logic*
  - Game logic and data class definitions for the game.
  - Modules in this package represent all game logic and tile manipulation. They can also be used outside the app to test the game logic via command-line interaction.
- *db*
  - Classes for working with the database, including DAOs (Data Access Objects) and entities.
- *util*
  - Helper classes and functions (managers for playing sounds and vibrations).
- *constants*
  - Application constants (configuration, ...)<br><br>

> The root folder is currently considered `/app/src/main/`

Application resources are stored in the *res* directory. It contains images, icons, sound effects, and other assets (e.g., XML files for string definitions).

All code is documented with comments in English, written in accordance with the [KDoc](https://kotlinlang.org/docs/kotlin-doc.html) standard for Kotlin.

## 6. User Interface Views

All UI views are created using Jetpack Compose and Material Design 3. The app is optimized for mobile touch devices and supports both portrait and landscape orientations. The views are simple, minimalist, and intuitive, ensuring comfortable control and easy navigation. All critical actions are accompanied by dialog windows informing the user of important events and allowing confirmation or cancellation. Users can switch between views using on-screen buttons or Android navigation elements. The app can be minimized from the main menu.

### Main Menu

The main menu is the first UI screen users see after launching the app. It includes:

- New Game
  - Starts a new game.
- Settings
  - Allows users to adjust game settings such as sound, vibrations, and target score.
- Leaderboards
  - Displays the leaderboard of top players for the selected target score (default is 2048).
  - Scores are sorted in ascending order.

<img src="img/main_menu_phone.png" alt="Main menu" width="300"/>

<img src="img/main_menu_phone_landscape.png" alt="Main menu in landscape" height="300"/><br><br><br><br>

### Game Screen

The game screen is the main area where the game is played. It displays:

- 4x4 game grid
  - Where all game tiles are placed.
- Score
  - The player's current score displayed at the top of the screen.
- Best score
  - The lowest score achieved in previous games displayed alongside the current score.

Interactions on this screen include sliding tiles via touch gestures, exiting the game using the back navigation button, and resetting the game using an on-screen button. These actions are accompanied by dialogs. Gameplay is accompanied by sound effects and vibrations. The screen scales according to device screen size and orientation.

<img src="img/game_session.png" alt="Game screen in portrait" width="300"/> 

<img src="img/game_session_landscape.png" alt="Game screen in landscape" height="300"/>

<img src="img/game_session_leave_prompt.png" alt="Dialog window for exiting the game" width="300"/>

Scaling for tablet devices:

<img src="img/game_session_tablet_landscape.png" alt="Game screen on a tablet" height="300"/><br><br>

### Win Screen

The win screen appears when the player reaches the target score. It includes:

- Score
- Input for entering the player's name
- Button to confirm the score

<img src="img/game_win.png" alt="Win screen" width="300"/>

### Settings Screen

On the settings screen, users can:

- Turn sounds On/Off
  - A switch to enable or disable sound effects.
- Select difficulty
  - Allows users to select the target score for winning (default is 2048).
- Reset scores
  - A button to delete all recorded scores from the database.

<img src="img/settings_phone.png" alt="Settings screen" width="300"/>

<img src="img/settings_prompt.png" alt="Dialog window for resetting scores" width="300"/>

## Leaderboards Screen

Displays a list of scores achieved in the game. Each record includes the player's name and score. This screen supports motivating players to improve their performance. The list can be scrolled as needed.

<img src="img/leaderboards.png" alt="Leaderboards screen" width="300"/>

The view gracefully handles an empty leaderboard.

<img src="img/leaderboards_empty.png" alt="Leaderboards screen with no records" width="300"/>

## 7. Testing

The application was tested using manual tests only. Testing focused on verifying game functionality and correct behavior of the game logic. Within the project, testing was conducted on 2 virtual devices:

- Pixel 3a smartphone
  - Android 14
  - API 34
- Pixel Tablet
  - Android 9
  - API 28

The app was also tested on a physical Sony Xperia 5 II device.

On all devices, the app ran and the game was played multiple times. It was verified that the game responds to user inputs, that the game logic works correctly, and that the app correctly displays all UI views. It was also verified that the app responds correctly to orientation changes and that the game state is preserved after orientation changes and interruptions (e.g., phone calls, minimizing the app). When the app is closed, the game state is lost and the app always starts with the main menu. All scores and user settings are stored in a local Room Database and persist even after the app is closed.

## 8. Algorithmic and Implementation Details

The app's entry point is the `MainActivity.kt` class, which contains the main logic for launching the app and navigating between views based on state. Depending on the app state, the execution branch “dives” into the corresponding views where further logic happens. In this module, all necessary resources (database, sound and vibration managers, etc.) are initialized first, and then the app's main view is launched. Data interaction is handled by `GameViewModel`.

### Core Game Logic

The game logic is implemented in the `game/logic` package. It includes the `Game2048Session.kt` module where all game logic is implemented. The game is represented by a two-dimensional array of integers (where the number 0 represents an empty cell). The algorithm for moving and merging tiles works by traversing the array in the appropriate direction and progressively shifting and merging tiles. To detect the end of the game, movement is simulated in all directions, and if the array does not change, the game state is set to game over.

### State Management

State management is handled using Flow State, the `remember` keywords, and the database. States are represented by classes and objects that contain all information about the app state. States are reactive and respond to data changes. The ViewModel contains all business logic and state management for the UI. When updating states, data needed to be adjusted at the highest possible level (usually by creating modified copies and assigning them to references) to ensure reactive state changes that affect the UI.

### Data Storage

Data is stored in a local Room Database. For saving scores and user settings, the `AppDatabase.kt` class was created, which uses entity and DAO definitions located in the same package. Data is stored in real time and persists even after the app is closed. On app launch, data is loaded from the database and displayed in the UI.

### Sound Effects and Vibrations

Sound effects and vibrations are implemented using the `SoundManager.kt` and `VibrationManager.kt` classes. Sound effects are triggered for various game actions such as moving a tile, merging tiles, and winning. Vibrations are triggered for the same actions. Both features are optional and can be enabled or disabled in the settings. The manager remembers this setting, so it does not need to be checked throughout the app. Information about whether sounds and vibrations are enabled is stored in the local database and persists after the app is closed.

### UI Views

All UI views are built in the standard way using Jetpack Compose. Each view consists of native Compose components, and if a view is too complex, it is split into smaller custom components that use native Compose components. Each view encapsulates its own components. All views are located in the *ui/screens* package and are split into separate files for better organization and readability.

## 9. Conclusion

The Simple2048Clone project was successfully completed with the aim of providing users with an enjoyable, challenging logic game that is simple and accessible to all age groups. Developing this application led to a deeper understanding of modern principles of Android development using Kotlin and Jetpack Compose, enabling efficient work with the UI and data. The resulting app meets all goals set by the author and provides a foundation for further extensions. Potential future improvements include implementing animations for tile movements, enhancing the UI, and adding features such as sharing scores online, etc. For a more complex application, it may be appropriate to consider using additional libraries or a framework other than Jetpack Compose, which is better suited to simpler apps. The final game delivers the standard 2048 experience, allows users to tailor difficulty (by choosing the target score), and maintains a leaderboard that fosters a competitive spirit. The app correctly responds to user inputs, saves data to the local database, and displays the required UI views correctly.
