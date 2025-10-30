# MovieApp

Android application for browsing popular movies using TMDB API.

## What You Need to Replace

Replace the TMDB API key in `app/build.gradle.kts`:
```kotlin
buildConfigField("String", "TMDB_API_KEY", "\"YOUR_API_KEY_HERE\"")
```

Get your free API key at https://www.themoviedb.org/settings/api

## Features

- Browse popular movies from TMDB
- View detailed movie information
- Add movies to favorites (offline storage)
- Bottom navigation with Movies and Favorites tabs
- Dark theme UI
- Infinite scroll pagination

## Technologies

**Architecture:** MVVM, Repository Pattern, Clean Architecture principles

**UI:** Jetpack Compose, Material 3, Navigation Compose, Coil for image loading

**Data:** Retrofit, Room Database, Kotlin Coroutines, Flow

**Build:** Gradle with Kotlin DSL, KSP for annotation processing

## Requirements

- Android Studio Hedgehog or later
- Android SDK 26+
- JDK 11
- Gradle 8.13
- Kotlin 2.0.21
