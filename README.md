
# Android Kotlin Task Manager

A native Android task management application built with Kotlin. The app helps users organize daily tasks, set priorities, manage due dates, and track their progress.

## Features

- Create, edit, and delete tasks
- Mark tasks as completed or pending
- Set task priorities: Low, Medium, and High
- Assign due dates to tasks
- Filter tasks by All, Pending, and Completed
- Search tasks by title and description
- Sort tasks by newest, oldest, due date, and priority
- View task statistics
- Delete all tasks with confirmation
- Store tasks locally using Room Database

## Tech Stack

- **Language:** Kotlin
- **UI:** XML Layouts, Material Components
- **Architecture:** MVVM
- **Database:** Room
- **Dependency Injection:** Hilt
- **Asynchronous Programming:** Kotlin Coroutines and Flow
- **Lifecycle:** AndroidX ViewModel and Lifecycle
- **Build System:** Gradle with Kotlin DSL
- **Database Schema:** Room Schema Export with KSP

## Architecture

The project follows a layered architecture:

```text
app/
└── src/main/java/co/techive/taskmanager/
    ├── data/
    │   ├── local/
    │   │   ├── dao/
    │   │   ├── database/
    │   │   └── entity/
    │   ├── model/
    │   └── repository/
    ├── di/
    ├── domain/
    │   ├── model/
    │   ├── repository/
    │   └── usecase/
    └── ui/
        └── tasks/
            └── viewmodel/
```

### Layer Responsibilities

- **Data:** Handles local database operations and data mapping.
- **Domain:** Contains business models, repository contracts, and use cases.
- **UI:** Handles screens, user interactions, and ViewModel state.
- **DI:** Provides dependencies using Hilt.

## Testing

Unit tests cover:

- Task entity and domain model mapping
- Invalid task priority handling
- Task filtering
- Task searching
- Task sorting

Run unit tests using:

```bash
./gradlew test
```

Build the debug APK using:

```bash
./gradlew assembleDebug
```

## Requirements

- Android Studio
- JDK 17 or newer
- Android SDK 37
- Minimum Android version: Android 8.0 (API 26)

## Getting Started

1. Clone the repository:

```bash
git clone https://github.com/sarim66/android-kotlin-task-manager.git
```

2. Open the project in Android Studio.
3. Allow Gradle to sync.
4. Run the application on an emulator or Android device.

## Developer

**Muhammad Sarim I.**

Android Developer | Kotlin | Java | Flutter | Laravel

GitHub: [sarim66](https://github.com/sarim66)

---

This project is developed as a practical demonstration of native Android development using Kotlin, MVVM, Room, Hilt, and clean separation of responsibilities.
