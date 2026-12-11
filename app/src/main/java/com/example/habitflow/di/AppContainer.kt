package com.example.habitflow.di

import android.content.Context
import com.example.habitflow.data.database.HabitDatabase
import com.example.habitflow.data.repository.HabitRepository
import com.example.habitflow.data.repository.HabitRepositoryImpl

/**
 * Dependency Injection container interface for app-scoped singletons.
 */
interface AppContainer {
    val habitRepository: HabitRepository
}

/**
 * Default implementation of [AppContainer] providing Room database and repository instances.
 */
class DefaultAppContainer(private val context: Context) : AppContainer {

    override val habitRepository: HabitRepository by lazy {
        HabitRepositoryImpl(
            dao = HabitDatabase.getDatabase(context).habitTaskDao()
        )
    }
}
